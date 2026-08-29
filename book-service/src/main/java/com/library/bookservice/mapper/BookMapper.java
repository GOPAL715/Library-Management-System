package com.library.bookservice.mapper;

import com.library.bookservice.dto.BookRequestDTO;
import com.library.bookservice.dto.BookResponseDTO;
import com.library.bookservice.entity.Book;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public Book toEntity(BookRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        return Book.builder()
                .title(dto.getTitle())
                .author(dto.getAuthor())
                .quantity(dto.getQuantity())
                .build();
    }

    public BookResponseDTO toResponseDTO(Book book) {
        if (book == null) {
            return null;
        }
        return BookResponseDTO.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .quantity(book.getQuantity())
                .build();
    }

    public void updateEntity(BookRequestDTO dto, Book book) {
        if (dto == null || book == null) {
            return;
        }
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setQuantity(dto.getQuantity());
    }
}
