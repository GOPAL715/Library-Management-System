package com.library.bookservice.service;

import com.library.bookservice.dto.BookRequestDTO;
import com.library.bookservice.dto.BookResponseDTO;
import com.library.bookservice.entity.Book;
import com.library.bookservice.exception.BusinessException;
import com.library.bookservice.exception.DuplicateEntryException;
import com.library.bookservice.mapper.BookMapper;
import com.library.bookservice.repository.BookRepository;
import com.library.bookservice.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Spy
    private BookMapper bookMapper = new BookMapper();

    @InjectMocks
    private BookServiceImpl bookService;

    private BookRequestDTO request;
    private Book book;

    @BeforeEach
    void setUp() {
        request = BookRequestDTO.builder()
                .title("Spring Microservices")
                .author("Jane Doe")
                .quantity(5)
                .build();

        book = Book.builder()
                .id(1L)
                .title("Spring Microservices")
                .author("Jane Doe")
                .quantity(5)
                .build();
    }

    @Test
    void addBook_Success() {
        when(bookRepository.existsByTitleAndAuthor(request.getTitle(), request.getAuthor())).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        BookResponseDTO response = bookService.addBook(request);

        assertNotNull(response);
        assertEquals(book.getId(), response.getId());
        assertEquals(5, response.getQuantity());

        verify(bookRepository, times(1)).existsByTitleAndAuthor(request.getTitle(), request.getAuthor());
        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    void addBook_Duplicate_ThrowsException() {
        when(bookRepository.existsByTitleAndAuthor(request.getTitle(), request.getAuthor())).thenReturn(true);

        assertThrows(DuplicateEntryException.class, () -> bookService.addBook(request));

        verify(bookRepository, times(1)).existsByTitleAndAuthor(request.getTitle(), request.getAuthor());
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void getAllBooks_WithSearch_Success() {
        Page<Book> page = new PageImpl<>(List.of(book));
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(eq("Spring"), eq("Spring"), any(Pageable.class)))
                .thenReturn(page);

        Page<BookResponseDTO> result = bookService.getAllBooks("Spring", 0, 10, "id", "desc");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Spring Microservices", result.getContent().get(0).getTitle());
    }

    @Test
    void getAllBooks_WithSearch_NotFound_ThrowsException() {
        Page<Book> emptyPage = Page.empty();
        when(bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(eq("WrongBook"), eq("WrongBook"), any(Pageable.class)))
                .thenReturn(emptyPage);

        assertThrows(ResourceNotFoundException.class, () -> bookService.getAllBooks("WrongBook", 0, 10, "id", "desc"));
    }

    @Test
    void borrowBook_Success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookResponseDTO response = bookService.borrowBook(1L);

        assertNotNull(response);
        assertEquals(4, response.getQuantity()); // 5 - 1 = 4

        verify(bookRepository, times(1)).findById(1L);
        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    void borrowBook_OutOfStock_ThrowsException() {
        book.setQuantity(0);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(BusinessException.class, () -> bookService.borrowBook(1L));

        verify(bookRepository, times(1)).findById(1L);
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void returnBook_Success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookResponseDTO response = bookService.returnBook(1L);

        assertNotNull(response);
        assertEquals(6, response.getQuantity()); // 5 + 1 = 6

        verify(bookRepository, times(1)).findById(1L);
        verify(bookRepository, times(1)).save(any(Book.class));
    }
}
