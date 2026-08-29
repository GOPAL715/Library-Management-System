package com.library.bookservice.service;

import com.library.bookservice.dto.BookRequestDTO;
import com.library.bookservice.dto.BookResponseDTO;
import org.springframework.data.domain.Page;

public interface BookService {
    BookResponseDTO addBook(BookRequestDTO request);
    BookResponseDTO updateBook(Long id, BookRequestDTO request);
    void deleteBook(Long id);
    BookResponseDTO getBookById(Long id);
    Page<BookResponseDTO> getAllBooks(String search, int page, int size, String sortBy, String direction);
    BookResponseDTO borrowBook(Long id);
    BookResponseDTO returnBook(Long id);
}
