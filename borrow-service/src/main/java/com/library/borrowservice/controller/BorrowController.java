package com.library.borrowservice.controller;

import com.library.borrowservice.dto.ApiResponse;
import com.library.borrowservice.dto.BorrowRequestDTO;
import com.library.borrowservice.dto.BorrowResponseDTO;
import com.library.borrowservice.service.BorrowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/borrows")
@RequiredArgsConstructor
@Tag(name = "Borrow API", description = "Endpoints for managing book borrowing and returning records")
public class BorrowController {

    private final BorrowService borrowService;

    @PostMapping
    @Operation(summary = "Borrow a book", description = "Validates the user and book availability, decrements the book catalog count, and registers a new active borrow record")
    public ResponseEntity<ApiResponse<BorrowResponseDTO>> borrowBook(@Valid @RequestBody BorrowRequestDTO request) {
        log.info("REST request to borrow book: User {}, Book {}", request.getUserId(), request.getBookId());
        BorrowResponseDTO record = borrowService.borrowBook(request);
        return new ResponseEntity<>(
                ApiResponse.success("Book borrowed successfully", record),
                HttpStatus.CREATED
        );
    }

    @PostMapping("/return")
    @Operation(summary = "Return a borrowed book", description = "Locates the active borrow record, marks it returned, increments the book catalog count, and saves the return date")
    public ResponseEntity<ApiResponse<BorrowResponseDTO>> returnBook(@Valid @RequestBody BorrowRequestDTO request) {
        log.info("REST request to return book: User {}, Book {}", request.getUserId(), request.getBookId());
        BorrowResponseDTO record = borrowService.returnBook(request);
        return ResponseEntity.ok(ApiResponse.success("Book returned successfully", record));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user borrow history", description = "Retrieves a paginated list of all borrow and return transactions for a specific user")
    public ResponseEntity<ApiResponse<Page<BorrowResponseDTO>>> getBorrowHistoryByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        log.info("REST request to get borrow history for user: {}", userId);
        Page<BorrowResponseDTO> history = borrowService.getBorrowHistoryByUserId(userId, page, size, sortBy, direction);
        return ResponseEntity.ok(ApiResponse.success("User borrow history retrieved successfully", history));
    }
}
