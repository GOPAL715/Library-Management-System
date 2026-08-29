package com.library.borrowservice.service;

import com.library.borrowservice.dto.BorrowRequestDTO;
import com.library.borrowservice.dto.BorrowResponseDTO;
import org.springframework.data.domain.Page;

public interface BorrowService {
    BorrowResponseDTO borrowBook(BorrowRequestDTO request);
    BorrowResponseDTO returnBook(BorrowRequestDTO request);
    Page<BorrowResponseDTO> getBorrowHistoryByUserId(Long userId, int page, int size, String sortBy, String direction);
}
