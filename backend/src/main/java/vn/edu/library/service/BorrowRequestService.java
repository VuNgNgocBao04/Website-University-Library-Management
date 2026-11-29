package vn.edu.library.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.library.domain.*;
import vn.edu.library.domain.Types.*;
import vn.edu.library.dto.*;
import vn.edu.library.repository.*;
import vn.edu.library.security.CurrentUser;

@Service
@RequiredArgsConstructor
@Transactional
public class BorrowRequestService {

  private static final Duration PICKUP_WINDOW = Duration.ofHours(24);

  private static final List<BorrowRequestStatus> ACTIVE = List.of(
    BorrowRequestStatus.PENDING,
    BorrowRequestStatus.APPROVED
  );
  private final BorrowRequestRepository requests;
  private final BookRepository books;
  private final BookItemRepository items;
  private final UserRepository users;
  private final BorrowingRuleRepository rules;
  private final BorrowDetailRepository details;
  private final BorrowService borrows;
  private final NotificationService notifications;
  private final CurrentUser current;
  private final Clock clock;

  public Views.BorrowRequestView create(Long bookId) {
    User actor = current.get();
    if (!(actor instanceof Reader) || actor.getStatus() != UserStatus.ACTIVE)
      throw BusinessException.forbidden();
    Reader reader = (Reader) users.lockById(actor.getId()).orElseThrow(BusinessException::missing);
    if (reader.getStatus() != UserStatus.ACTIVE) throw BusinessException.forbidden();
    Book book = books.findById(bookId).orElseThrow(BusinessException::missing);
    if (book.isDeleted()) throw BusinessException.bad("Đầu sách không còn được phục vụ.");
    if (requests.existsByReaderIdAndBookIdAndStatusIn(reader.getId(), bookId, ACTIVE))
      throw BusinessException.bad("Bạn đã có yêu cầu đang chờ hoặc được duyệt cho đầu sách này.");

    var rule = rules.findByReaderType(reader.getReaderType()).orElseThrow(BusinessException::missing);
    long currentLoans = details.countByBorrowReceiptReaderIdAndClosedAtIsNull(reader.getId());
    long activeRequests = requests.countByReaderIdAndStatusIn(reader.getId(), ACTIVE);
    if (currentLoans + activeRequests >= rule.getMaxBooksAllowed())
      throw BusinessException.bad("Bạn đã đạt hạn mức mượn hoặc yêu cầu mượn đang hoạt động.");

    var available = items.lockAvailableByBookId(
      bookId,
      ItemStatus.AVAILABLE,
      ItemCondition.GOOD,
      PageRequest.of(0, 1)
    );
    if (available.isEmpty()) throw BusinessException.bad("Hiện không còn cuốn sẵn có để đăng ký.");
    BookItem item = available.get(0);
    item.setStatus(ItemStatus.RESERVED);
    BorrowRequest request = new BorrowRequest();
    request.setReader(reader);
    request.setBook(book);
    request.setBookItem(item);
    request.setCreatedAt(clock.instant());
    request.setUpdatedAt(clock.instant());
    return view(requests.saveAndFlush(request));
  }

  @Transactional(readOnly = true)
  public List<Views.BorrowRequestView> list() {
    User actor = current.get();
    List<BorrowRequest> result = actor.getRole() == Role.READER
      ? requests.findByReaderIdOrderByCreatedAtDesc(actor.getId())
      : requests.findAllByOrderByCreatedAtDesc();
    return result.stream()
      .filter(request -> actor.getRole() != Role.READER || isVisibleToReader(request))
      .map(this::view)
      .toList();
  }

  private boolean isVisibleToReader(BorrowRequest request) {
    if (request.getStatus() != BorrowRequestStatus.FULFILLED) return true;
    return details.existsByBookItemIdAndClosedAtIsNull(request.getBookItem().getId());
  }

  public Views.BorrowRequestView decide(Long id, boolean approve) {
    current.librarian();
    BorrowRequest request = requests.lockById(id).orElseThrow(BusinessException::missing);
    if (request.getStatus() != BorrowRequestStatus.PENDING)
      throw BusinessException.bad("Yêu cầu này đã được xử lý.");
    Instant now = clock.instant();
    request.setStatus(approve ? BorrowRequestStatus.APPROVED : BorrowRequestStatus.REJECTED);
    request.setResolvedBy(current.get());
    request.setUpdatedAt(now);
    request.setExpiresAt(approve ? now.plus(PICKUP_WINDOW) : null);
    if (approve) notifications.borrowRequestApproved(
      request.getReader().getId(),
      request.getBook().getTitle(),
      id,
      now
    );
    if (!approve) request.getBookItem().setStatus(ItemStatus.AVAILABLE);
    return view(request);
  }

  public Views.BorrowRequestView cancel(Long id) {
    BorrowRequest request = requests.lockById(id).orElseThrow(BusinessException::missing);
    current.ownerOrStaff(request.getReader().getId());
    if (request.getStatus() != BorrowRequestStatus.PENDING && request.getStatus() != BorrowRequestStatus.APPROVED)
      throw BusinessException.bad("Yêu cầu này không thể hủy.");
    request.setStatus(BorrowRequestStatus.CANCELLED);
    request.setResolvedBy(current.get());
    request.setUpdatedAt(clock.instant());
    request.getBookItem().setStatus(ItemStatus.AVAILABLE);
    return view(request);
  }

  public Views.Receipt fulfill(Long id) {
    current.librarian();
    BorrowRequest request = requests.lockById(id).orElseThrow(BusinessException::missing);
    if (request.getStatus() != BorrowRequestStatus.APPROVED)
      throw BusinessException.bad("Chỉ giao sách cho yêu cầu đã được duyệt.");
    if (request.getExpiresAt() != null && !request.getExpiresAt().isAfter(clock.instant()))
      throw BusinessException.bad("Thời hạn nhận sách đã hết; yêu cầu sẽ được tự động giải phóng.");
    if (request.getBookItem().getStatus() != ItemStatus.RESERVED)
      throw BusinessException.bad("Cuốn sách không còn được giữ cho yêu cầu này.");
    request.getBookItem().setStatus(ItemStatus.AVAILABLE);
    items.flush();
    var receipt = borrows.createBorrowReceipt(new Requests.Borrow(
      request.getReader().getId(),
      List.of(request.getBookItem().getBarcode()),
      "Giao theo yêu cầu mượn #" + id
    ));
    request.setStatus(BorrowRequestStatus.FULFILLED);
    request.setResolvedBy(current.get());
    request.setUpdatedAt(clock.instant());
    return receipt;
  }

  @Scheduled(cron = "0 */15 * * * *")
  public void expireApprovedRequests() {
    Instant now = clock.instant();
    for (BorrowRequest request : requests.lockExpired(BorrowRequestStatus.APPROVED, now)) {
      if (request.getBookItem().getStatus() == ItemStatus.RESERVED)
        request.getBookItem().setStatus(ItemStatus.AVAILABLE);
      request.setStatus(BorrowRequestStatus.EXPIRED);
      request.setUpdatedAt(now);
    }
  }

  private Views.BorrowRequestView view(BorrowRequest request) {
    return new Views.BorrowRequestView(
      request.getId(),
      request.getReader().getId(),
      request.getReader().getFullName(),
      request.getBook().getId(),
      request.getBook().getTitle(),
      request.getBookItem().getBarcode(),
      request.getBookItem().getLocation(),
      request.getStatus(),
      request.getCreatedAt(),
      request.getExpiresAt(),
      request.getResolvedBy() == null ? null : request.getResolvedBy().getFullName()
    );
  }
}
