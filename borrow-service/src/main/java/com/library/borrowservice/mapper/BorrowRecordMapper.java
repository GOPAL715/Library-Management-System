package com.library.borrowservice.mapper;

import com.library.borrowservice.dto.BookResponseDTO;
import com.library.borrowservice.dto.BorrowResponseDTO;
import com.library.borrowservice.dto.UserResponseDTO;
import com.library.borrowservice.entity.BorrowRecord;
import org.springframework.stereotype.Component;

@Component
public class BorrowRecordMapper {

    public BorrowResponseDTO toResponseDTO(BorrowRecord record, UserResponseDTO user, BookResponseDTO book) {
        if (record == null) {
            return null;
        }

        return BorrowResponseDTO.builder()
                .id(record.getId())
                .userId(record.getUserId())
                .userName(user != null ? user.getName() : "Unknown User")
                .userEmail(user != null ? user.getEmail() : "Unknown Email")
                .bookId(record.getBookId())
                .bookTitle(book != null ? book.getTitle() : "Unknown Title")
                .bookAuthor(book != null ? book.getAuthor() : "Unknown Author")
                .borrowDate(record.getBorrowDate())
                .returnDate(record.getReturnDate())
                .status(record.getStatus())
                .build();
    }
}
