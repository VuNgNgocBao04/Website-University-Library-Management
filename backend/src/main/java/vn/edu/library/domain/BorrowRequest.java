package vn.edu.library.domain;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.Setter;
import vn.edu.library.domain.Types.BorrowRequestStatus;

@Entity
@Table(name = "borrow_requests")
@Getter
@Setter
public class BorrowRequest extends BaseEntity {

  @ManyToOne(fetch = FetchType.LAZY)
  private User reader;

  @ManyToOne(fetch = FetchType.LAZY)
  private Book book;

  @ManyToOne(fetch = FetchType.LAZY)
  private BookItem bookItem;

  @ManyToOne(fetch = FetchType.LAZY)
  private User resolvedBy;

  @Enumerated(EnumType.STRING)
  private BorrowRequestStatus status = BorrowRequestStatus.PENDING;

  private Instant createdAt = Instant.now();
  private Instant updatedAt = Instant.now();
  private Instant expiresAt;
}
