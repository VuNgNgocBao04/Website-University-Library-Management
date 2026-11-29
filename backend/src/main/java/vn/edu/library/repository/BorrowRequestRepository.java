package vn.edu.library.repository;

import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.edu.library.domain.BorrowRequest;
import vn.edu.library.domain.Types.BorrowRequestStatus;

public interface BorrowRequestRepository extends JpaRepository<BorrowRequest, Long> {
  List<BorrowRequest> findByReaderIdOrderByCreatedAtDesc(Long readerId);
  List<BorrowRequest> findAllByOrderByCreatedAtDesc();
  long countByReaderIdAndStatusIn(Long readerId, Collection<BorrowRequestStatus> statuses);
  boolean existsByReaderIdAndBookIdAndStatusIn(Long readerId, Long bookId, Collection<BorrowRequestStatus> statuses);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select r from BorrowRequest r where r.id = :id")
  Optional<BorrowRequest> lockById(@Param("id") Long id);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select r from BorrowRequest r where r.status = :status and r.expiresAt <= :now order by r.expiresAt")
  List<BorrowRequest> lockExpired(
    @Param("status") BorrowRequestStatus status,
    @Param("now") java.time.Instant now
  );
}
