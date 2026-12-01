package vn.edu.library.controller;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.edu.library.domain.Types.*;
import vn.edu.library.dto.*;
import vn.edu.library.service.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CirculationController {

  private final BorrowService borrows;
  private final BorrowRequestService borrowRequests;
  private final BorrowingRuleService rules;
  private final ViolationService violations;
  private final LiveUpdateService updates;

  @PostMapping("/borrow-requests")
  @PreAuthorize("hasRole('READER')")
  public Views.BorrowRequestView requestBorrow(@Valid @RequestBody Requests.BookRequest a) {
    var result = borrowRequests.create(a.bookId());
    updates.publish();
    return result;
  }

  @GetMapping("/borrow-requests")
  public List<Views.BorrowRequestView> borrowRequests() {
    return borrowRequests.list();
  }

  @PostMapping("/borrow-requests/{id}/approve")
  @PreAuthorize("hasRole('LIBRARIAN')")
  public Views.BorrowRequestView approveBorrowRequest(@PathVariable Long id) {
    var result = borrowRequests.decide(id, true);
    updates.publish();
    return result;
  }

  @PostMapping("/borrow-requests/{id}/reject")
  @PreAuthorize("hasRole('LIBRARIAN')")
  public Views.BorrowRequestView rejectBorrowRequest(@PathVariable Long id) {
    var result = borrowRequests.decide(id, false);
    updates.publish();
    return result;
  }

  @PostMapping("/borrow-requests/{id}/cancel")
  public Views.BorrowRequestView cancelBorrowRequest(@PathVariable Long id) {
    var result = borrowRequests.cancel(id);
    updates.publish();
    return result;
  }

  @PostMapping("/borrow-requests/{id}/fulfill")
  @PreAuthorize("hasRole('LIBRARIAN')")
  public Views.Receipt fulfillBorrowRequest(@PathVariable Long id) {
    var result = borrowRequests.fulfill(id);
    updates.publish();
    return result;
  }

  @GetMapping("/rules")
  public List<Views.RuleView> rules() {
    return rules.list();
  }

  @PutMapping("/rules/{type}")
  @PreAuthorize("hasRole('ADMIN')")
  public Views.RuleView rule(
    @PathVariable ReaderType type,
    @Valid @RequestBody Requests.RuleInput a
  ) {
    return rules.update(type, a);
  }

  @GetMapping("/loans/eligibility/{readerId}")
  @PreAuthorize("hasRole('LIBRARIAN')")
  public BorrowService.Eligibility eligibility(@PathVariable Long readerId) {
    return borrows.checkEligibility(readerId);
  }

  @PostMapping("/loans")
  @PreAuthorize("hasRole('LIBRARIAN')")
  public Views.Receipt create(@Valid @RequestBody Requests.Borrow a) {
    var result = borrows.createBorrowReceipt(a);
    updates.publish();
    return result;
  }

  @GetMapping("/loans")
  public Views.PageResult<Views.Receipt> loans(
    @RequestParam(required = false) Long readerId,
    @RequestParam(required = false) String readerCode,
    @RequestParam(required = false) ReceiptStatus status,
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size
  ) {
    return borrows.searchBorrowReceipts(readerId, readerCode, status, page, size);
  }

  @GetMapping("/loans/{id}")
  public Views.Receipt loan(@PathVariable Long id) {
    return borrows.getBorrowReceipt(id);
  }

  @GetMapping("/loans/mine/current")
  public List<Views.Detail> current() {
    return borrows.getMyCurrentLoans();
  }

  @GetMapping("/loans/mine/history")
  public Views.PageResult<Views.Receipt> history(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size
  ) {
    return borrows.getMyBorrowHistory(page, size);
  }

  @GetMapping("/loans/overdue")
  @PreAuthorize("hasAnyRole('ADMIN','LIBRARIAN')")
  public List<Views.Receipt> overdue() {
    return borrows.getOverdueDetails();
  }

  @PostMapping("/loan-details/{id}/return")
  @PreAuthorize("hasRole('LIBRARIAN')")
  public Views.Receipt returned(@PathVariable Long id, @Valid @RequestBody Requests.Return a) {
    var result = borrows.returnBook(id, a);
    updates.publish();
    return result;
  }

  @GetMapping("/violations")
  public Views.PageResult<Views.Violation> violations(
    @RequestParam(required = false) Long readerId,
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "20") int size
  ) {
    return violations.searchViolations(readerId, page, size);
  }

  @GetMapping("/violations/readers")
  public List<Views.ReaderViolationSummary> violationReaders(
    @RequestParam(required = false) String readerCode
  ) {
    return violations.readerSummaries(readerCode);
  }

  @GetMapping("/violations/debt/{readerId}")
  public Map<String, BigDecimal> debt(@PathVariable Long readerId) {
    return Map.of("outstandingAmount", violations.calculateOutstandingAmount(readerId));
  }

  @PostMapping("/violations")
  @PreAuthorize("hasRole('LIBRARIAN')")
  public Views.Violation createViolation(@Valid @RequestBody Requests.ViolationInput a) {
    var result = violations.createViolation(a);
    updates.publish();
    return result;
  }

  @PostMapping("/violations/{id}/payments")
  @PreAuthorize("hasRole('LIBRARIAN')")
  public Views.PaymentView payment(@PathVariable Long id, @Valid @RequestBody Requests.Payment a) {
    var result = violations.recordPayment(id, a);
    updates.publish();
    return result;
  }

  @GetMapping("/violations/{id}/payments")
  public List<Views.PaymentView> payments(@PathVariable Long id) {
    return violations.paymentHistory(id);
  }

  @PostMapping("/violations/{id}/resolve")
  @PreAuthorize("hasRole('LIBRARIAN')")
  public void resolve(@PathVariable Long id) {
    violations.resolveViolation(id);
    updates.publish();
  }

  @PostMapping("/violations/{id}/close-lost-loan")
  @PreAuthorize("hasRole('LIBRARIAN')")
  public void closeLost(@PathVariable Long id, @Valid @RequestBody Requests.Reason a) {
    violations.closeLostLoan(id, a);
    updates.publish();
  }
}
