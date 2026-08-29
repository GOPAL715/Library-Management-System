package com.library.bookservice.service;

import com.library.bookservice.dto.BookRequestDTO;
import com.library.bookservice.dto.BookResponseDTO;
import com.library.bookservice.entity.Book;
import com.library.bookservice.exception.BusinessException;
import com.library.bookservice.exception.DuplicateEntryException;
import com.library.bookservice.exception.ResourceNotFoundException;
import com.library.bookservice.mapper.BookMapper;
import com.library.bookservice.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    @Override
    @Transactional
    public BookResponseDTO addBook(BookRequestDTO request) {
        log.info("Adding new book: {} by {}", request.getTitle(), request.getAuthor());
        if (bookRepository.existsByTitleAndAuthor(request.getTitle(), request.getAuthor())) {
            log.error("Book addition failed. Book already exists: {} by {}", request.getTitle(), request.getAuthor());
            throw new DuplicateEntryException("Book already exists: " + request.getTitle() + " by " + request.getAuthor());
        }

        Book book = bookMapper.toEntity(request);
        Book savedBook = bookRepository.save(book);
        log.info("Book added successfully with ID: {}", savedBook.getId());
        return bookMapper.toResponseDTO(savedBook);
    }

    @Override
    @Transactional
    public BookResponseDTO updateBook(Long id, BookRequestDTO request) {
        log.info("Updating book with ID: {}", id);
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        // Check if another book exists with the same title and author
        if (!book.getTitle().equalsIgnoreCase(request.getTitle()) || !book.getAuthor().equalsIgnoreCase(request.getAuthor())) {
            if (bookRepository.existsByTitleAndAuthor(request.getTitle(), request.getAuthor())) {
                log.error("Update failed. Another book already exists with same details: {} by {}", request.getTitle(), request.getAuthor());
                throw new DuplicateEntryException("Another book already exists with title: " + request.getTitle() + " and author: " + request.getAuthor());
            }
        }

        bookMapper.updateEntity(request, book);
        Book updatedBook = bookRepository.save(book);
        log.info("Book with ID: {} updated successfully", id);
        return bookMapper.toResponseDTO(updatedBook);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        log.info("Deleting book with ID: {}", id);
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        bookRepository.delete(book);
        log.info("Book with ID: {} deleted successfully", id);
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponseDTO getBookById(Long id) {
        log.info("Fetching book with ID: {}", id);
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        return bookMapper.toResponseDTO(book);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookResponseDTO> getAllBooks(String search, int page, int size, String sortBy, String direction) {
        log.info("Fetching all books. page={}, size={}, sortBy={}, direction={}, search={}", page, size, sortBy, direction, search);
        Sort sort = direction.equalsIgnoreCase(Sort.Direction.ASC.name()) ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Book> booksPage;
        if (search != null && !search.trim().isEmpty()) {
            booksPage = bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(search, search, pageable);
            if (booksPage.isEmpty()) {
                log.warn("No books found matching search criteria: {}", search);
                throw new ResourceNotFoundException("No books found matching search criteria: " + search);
            }
        } else {
            booksPage = bookRepository.findAll(pageable);
        }

        return booksPage.map(bookMapper::toResponseDTO);
    }

    @Override
    @Transactional
    public BookResponseDTO borrowBook(Long id) {
        log.info("Borrowing book with ID: {}", id);
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        if (book.getQuantity() <= 0) {
            log.warn("Book with ID {} is out of stock", id);
            throw new BusinessException("Book is out of stock: " + book.getTitle());
        }

        book.setQuantity(book.getQuantity() - 1);
        Book updatedBook = bookRepository.save(book);
        log.info("Book with ID {} borrowed. Remaining quantity: {}", id, updatedBook.getQuantity());
        return bookMapper.toResponseDTO(updatedBook);
    }

    @Override
    @Transactional
    public BookResponseDTO returnBook(Long id) {
        log.info("Returning book with ID: {}", id);
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        book.setQuantity(book.getQuantity() + 1);
        Book updatedBook = bookRepository.save(book);
        log.info("Book with ID {} returned. New quantity: {}", id, updatedBook.getQuantity());
        return bookMapper.toResponseDTO(updatedBook);
    }
}
