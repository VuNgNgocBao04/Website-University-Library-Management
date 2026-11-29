package vn.edu.library.repository;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import vn.edu.library.domain.*;

public interface BookItemRepository
  extends JpaRepository<BookItem, Long>, JpaSpecificationExecutor<BookItem>
{
  Optional<BookItem> findByBarcode(String barcode);
  List<BookItem> findByBookId(Long bookId);
  long countByBookIdAndStatusAndCondition(
    Long bookId,
    Types.ItemStatus status,
    Types.ItemCondition condition
  );

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select i from BookItem i where i.barcode = :barcode")
  Optional<BookItem> lockByBarcode(@Param("barcode") String barcode);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select i from BookItem i where i.book.id = :bookId and i.status = :status and i.condition = :condition order by i.id")
  List<BookItem> lockAvailableByBookId(
    @Param("bookId") Long bookId,
    @Param("status") Types.ItemStatus status,
    @Param("condition") Types.ItemCondition condition,
    org.springframework.data.domain.Pageable pageable
  );
}
