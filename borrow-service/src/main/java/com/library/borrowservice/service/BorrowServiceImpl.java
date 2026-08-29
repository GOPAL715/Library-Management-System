package com.library.borrowservice.service;

import com.library.borrowservice.client.BookClient;
import com.library.borrowservice.client.UserClient;
import com.library.borrowservice.dto.*;
import com.library.borrowservice.entity.BorrowRecord;
import com.library.borrowservice.exception.BusinessException;
import com.library.borrowservice.exception.ResourceNotFoundException;
import com.library.borrowservice.mapper.BorrowRecordMapper;
import com.library.borrowservice.repository.BorrowRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientResponseException;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class BorrowServiceImpl implements BorrowService {

    private final BorrowRecordRepository borrowRecordRepository;
    private final BorrowRecordMapper borrowRecordMapper;
    private final UserClient userClient;
    private final BookClient bookClient;

    @Override
    @Transactional
    public BorrowResponseDTO borrowBook(BorrowRequestDTO request) {
        log.info("Process borrow request: User ID {} for Book ID {}", request.getUserId(), request.getBookId());

        // 1. Check if user already has an active borrow of this same book
        if (borrowRecordRepository.existsByUserIdAndBookIdAndStatus(request.getUserId(), request.getBookId(), "BORROWED")) {
            log.error("Borrow failed. User {} already has an active borrow of Book {}", request.getUserId(), request.getBookId());
            throw new BusinessException("User has already borrowed this book and has not returned it yet");
        }

        // 2. Verify User exists
        UserResponseDTO user = fetchUser(request.getUserId());

        // 3. Verify Book exists and check stock availability
        BookResponseDTO book = fetchBook(request.getBookId());
        if (book.getQuantity() <= 0) {
            log.error("Borrow failed. Book {} is out of stock", request.getBookId());
            throw new BusinessException("Book is currently out of stock: " + book.getTitle());
        }

        // 4. Update book inventory in Book Service
        BookResponseDTO updatedBook = executeBorrow(request.getBookId());

        // 5. Create active borrow record
        BorrowRecord record = BorrowRecord.builder()
                .userId(request.getUserId())
                .bookId(request.getBookId())
                .borrowDate(LocalDate.now())
                .status("BORROWED")
                .build();

        BorrowRecord savedRecord = borrowRecordRepository.save(record);
        log.info("Borrow transaction saved successfully with ID: {}", savedRecord.getId());

        return borrowRecordMapper.toResponseDTO(savedRecord, user, updatedBook);
    }

    @Override
    @Transactional
    public BorrowResponseDTO returnBook(BorrowRequestDTO request) {
        log.info("Process return request: User ID {} for Book ID {}", request.getUserId(), request.getBookId());

        // 1. Find the active borrow record
        BorrowRecord record = borrowRecordRepository.findByUserIdAndBookIdAndStatus(request.getUserId(), request.getBookId(), "BORROWED")
                .orElseThrow(() -> new ResourceNotFoundException("No active borrow record found for User ID " + request.getUserId() + " and Book ID " + request.getBookId()));

        // 2. Fetch User and Book data
        UserResponseDTO user = fetchUser(request.getUserId());
        BookResponseDTO book = fetchBook(request.getBookId());

        // 3. Update book inventory in Book Service
        BookResponseDTO updatedBook = executeReturn(request.getBookId());

        // 4. Update return details in local record
        record.setReturnDate(LocalDate.now());
        record.setStatus("RETURNED");
        BorrowRecord savedRecord = borrowRecordRepository.save(record);
        log.info("Borrow transaction updated as RETURNED. Record ID: {}", savedRecord.getId());

        return borrowRecordMapper.toResponseDTO(savedRecord, user, updatedBook);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BorrowResponseDTO> getBorrowHistoryByUserId(Long userId, int page, int size, String sortBy, String direction) {
        log.info("Fetching borrow history for User ID: {}. page={}, size={}, sortBy={}, direction={}", userId, page, size, sortBy, direction);

        // Verify User exists
        UserResponseDTO user = fetchUser(userId);

        Sort sort = direction.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<BorrowRecord> recordsPage = borrowRecordRepository.findByUserId(userId, pageable);

        return recordsPage.map(record -> {
            BookResponseDTO book = null;
            try {
                book = fetchBook(record.getBookId());
            } catch (Exception ex) {
                log.warn("Could not fetch book details for Book ID {} during history retrieval: {}", record.getBookId(), ex.getMessage());
            }
            return borrowRecordMapper.toResponseDTO(record, user, book);
        });
    }

    // Helper methods for robust downstream microservice communications

    private UserResponseDTO fetchUser(Long userId) {
        try {
            ApiResponse<UserResponseDTO> response = userClient.getUserById(userId);
            if (response != null && response.isSuccess() && response.getData() != null) {
                return response.getData();
            }
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new ResourceNotFoundException("User not found with ID: " + userId);
            }
            throw ex;
        }
    }

    private BookResponseDTO fetchBook(Long bookId) {
        try {
            ApiResponse<BookResponseDTO> response = bookClient.getBookById(bookId);
            if (response != null && response.isSuccess() && response.getData() != null) {
                return response.getData();
            }
            throw new ResourceNotFoundException("Book not found with ID: " + bookId);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new ResourceNotFoundException("Book not found with ID: " + bookId);
            }
            throw ex;
        }
    }

    private BookResponseDTO executeBorrow(Long bookId) {
        try {
            ApiResponse<BookResponseDTO> response = bookClient.borrowBook(bookId);
            if (response != null && response.isSuccess() && response.getData() != null) {
                return response.getData();
            }
            throw new BusinessException("Failed to borrow book; request unsuccessful");
        } catch (RestClientResponseException ex) {
            throw new BusinessException("Book borrowing failed: " + ex.getMessage());
        }
    }

    private BookResponseDTO executeReturn(Long bookId) {
        try {
            ApiResponse<BookResponseDTO> response = bookClient.returnBook(bookId);
            if (response != null && response.isSuccess() && response.getData() != null) {
                return response.getData();
            }
            throw new BusinessException("Failed to return book; request unsuccessful");
        } catch (RestClientResponseException ex) {
            throw new BusinessException("Book returning failed: " + ex.getMessage());
        }
    }
}
