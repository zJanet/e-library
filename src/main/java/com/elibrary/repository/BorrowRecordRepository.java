package com.elibrary.repository;

import com.elibrary.domain.BorrowRecord;
import com.elibrary.domain.BorrowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    boolean existsByUserIdAndPublicationIdAndStatus(String userId, Long publicationId, BorrowStatus status);

    Optional<BorrowRecord> findByUserIdAndPublicationIdAndStatus(String userId, Long publicationId, BorrowStatus status);

    List<BorrowRecord> findAllByUserIdAndStatusOrderByBorrowedAtDesc(String userId, BorrowStatus status);
}
