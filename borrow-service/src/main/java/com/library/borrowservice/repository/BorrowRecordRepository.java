package com.library.borrowservice.repository;

import com.library.borrowservice.entity.BorrowRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    Page<BorrowRecord> findByUserId(Long userId, Pageable pageable);
    Optional<BorrowRecord> findByUserIdAndBookIdAndStatus(Long userId, Long bookId, String status);
    boolean existsByUserIdAndBookIdAndStatus(Long userId, Long bookId, String status);
}
