package com.library.bookservice.controller;

import com.library.bookservice.dto.ApiResponse;
import com.library.bookservice.dto.BookRequestDTO;
import com.library.bookservice.dto.BookResponseDTO;
import com.library.bookservice.service.BookService;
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
@RequestMapping("/books")
@RequiredArgsConstructor
@Tag(name = "Book API", description = "Endpoints for managing library book catalog and stock")
public class BookController {

    private final BookService bookService;

    @PostMapping
    @Operation(summary = "Add a new book", description = "Adds a book to the catalog with initial quantity")
    public ResponseEntity<ApiResponse<BookResponseDTO>> addBook(@Valid @RequestBody BookRequestDTO request) {
        log.info("REST request to add book: {}", request.getTitle());
        BookResponseDTO book = bookService.addBook(request);
        return new ResponseEntity<>(
                ApiResponse.success("Book added successfully", book),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update book details", description = "Updates title, author, or quantity of an existing book")
    public ResponseEntity<ApiResponse<BookResponseDTO>> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookRequestDTO request) {
        log.info("REST request to update book with ID: {}", id);
        BookResponseDTO book = bookService.updateBook(id, request);
        return ResponseEntity.ok(ApiResponse.success("Book updated successfully", book));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete book", description = "Removes a book from the catalog by ID")
    public ResponseEntity<ApiResponse<Void>> deleteBook(@PathVariable Long id) {
        log.info("REST request to delete book with ID: {}", id);
        bookService.deleteBook(id);
        return ResponseEntity.ok(ApiResponse.success("Book deleted successfully", null));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get book by ID", description = "Retrieves details of a specific book by ID")
    public ResponseEntity<ApiResponse<BookResponseDTO>> getBookById(@PathVariable Long id) {
        log.info("REST request to fetch book with ID: {}", id);
        BookResponseDTO book = bookService.getBookById(id);
        return ResponseEntity.ok(ApiResponse.success("Book retrieved successfully", book));
    }

    @GetMapping
    @Operation(summary = "List and search books", description = "Retrieves a paginated list of books with sorting and search filter support (matches title or author)")
    public ResponseEntity<ApiResponse<Page<BookResponseDTO>>> getAllBooks(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        log.info("REST request to list books. page={}, size={}, search={}", page, size, search);
        Page<BookResponseDTO> books = bookService.getAllBooks(search, page, size, sortBy, direction);
        return ResponseEntity.ok(ApiResponse.success("Books list retrieved successfully", books));
    }

    @PutMapping("/{id}/borrow")
    @Operation(summary = "Decrement book quantity (internal)", description = "Decrements a book's available stock by 1 when borrowed")
    public ResponseEntity<ApiResponse<BookResponseDTO>> borrowBook(@PathVariable Long id) {
        log.info("REST request to decrement book stock (borrow) for ID: {}", id);
        BookResponseDTO book = bookService.borrowBook(id);
        return ResponseEntity.ok(ApiResponse.success("Book borrowed successfully", book));
    }

    @PutMapping("/{id}/return")
    @Operation(summary = "Increment book quantity (internal)", description = "Increments a book's available stock by 1 when returned")
    public ResponseEntity<ApiResponse<BookResponseDTO>> returnBook(@PathVariable Long id) {
        log.info("REST request to increment book stock (return) for ID: {}", id);
        BookResponseDTO book = bookService.returnBook(id);
        return ResponseEntity.ok(ApiResponse.success("Book returned successfully", book));
    }
}
