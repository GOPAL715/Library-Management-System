package com.library.borrowservice.service;

import com.library.borrowservice.client.BookClient;
import com.library.borrowservice.client.UserClient;
import com.library.borrowservice.dto.*;
import com.library.borrowservice.entity.BorrowRecord;
import com.library.borrowservice.exception.BusinessException;
import com.library.borrowservice.mapper.BorrowRecordMapper;
import com.library.borrowservice.repository.BorrowRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowServiceImplTest {

    @Mock
    private BorrowRecordRepository borrowRecordRepository;

    @Mock
    private UserClient userClient;

    @Mock
    private BookClient bookClient;

    @Spy
    private BorrowRecordMapper borrowRecordMapper = new BorrowRecordMapper();

    @InjectMocks
    private BorrowServiceImpl borrowService;

    private BorrowRequestDTO request;
    private UserResponseDTO userDto;
    private BookResponseDTO bookDto;
    private BorrowRecord record;

    @BeforeEach
    void setUp() {
        request = BorrowRequestDTO.builder()
                .userId(1L)
                .bookId(2L)
                .build();

        userDto = UserResponseDTO.builder()
                .id(1L)
                .name("Alice")
                .email("alice@example.com")
                .build();

        bookDto = BookResponseDTO.builder()
                .id(2L)
                .title("Java Architecture")
                .author("Author A")
                .quantity(3)
                .build();

        record = BorrowRecord.builder()
                .id(10L)
                .userId(1L)
                .bookId(2L)
                .borrowDate(LocalDate.now())
                .status("BORROWED")
                .build();
    }

    @Test
    void borrowBook_Success() {
        // Mock checking duplicate borrow
        when(borrowRecordRepository.existsByUserIdAndBookIdAndStatus(1L, 2L, "BORROWED")).thenReturn(false);

        // Mock User service call
        when(userClient.getUserById(1L)).thenReturn(ApiResponse.success("success", userDto));

        // Mock Book service calls
        when(bookClient.getBookById(2L)).thenReturn(ApiResponse.success("success", bookDto));
        
        BookResponseDTO updatedBook = BookResponseDTO.builder()
                .id(2L)
                .title("Java Architecture")
                .author("Author A")
                .quantity(2)
                .build();
        when(bookClient.borrowBook(2L)).thenReturn(ApiResponse.success("success", updatedBook));

        // Mock save
        when(borrowRecordRepository.save(any(BorrowRecord.class))).thenReturn(record);

        BorrowResponseDTO response = borrowService.borrowBook(request);

        assertNotNull(response);
        assertEquals(record.getId(), response.getId());
        assertEquals("Alice", response.getUserName());
        assertEquals("Java Architecture", response.getBookTitle());
        assertEquals(2, response.getBookId());
        assertEquals("BORROWED", response.getStatus());

        verify(borrowRecordRepository, times(1)).existsByUserIdAndBookIdAndStatus(1L, 2L, "BORROWED");
        verify(userClient, times(1)).getUserById(1L);
        verify(bookClient, times(1)).getBookById(2L);
        verify(bookClient, times(1)).borrowBook(2L);
        verify(borrowRecordRepository, times(1)).save(any(BorrowRecord.class));
    }

    @Test
    void borrowBook_AlreadyBorrowed_ThrowsException() {
        when(borrowRecordRepository.existsByUserIdAndBookIdAndStatus(1L, 2L, "BORROWED")).thenReturn(true);

        assertThrows(BusinessException.class, () -> borrowService.borrowBook(request));

        verify(borrowRecordRepository, times(1)).existsByUserIdAndBookIdAndStatus(1L, 2L, "BORROWED");
        verify(userClient, never()).getUserById(anyLong());
        verify(bookClient, never()).getBookById(anyLong());
        verify(bookClient, never()).borrowBook(anyLong());
    }

    @Test
    void borrowBook_OutOfStock_ThrowsException() {
        bookDto.setQuantity(0);

        when(borrowRecordRepository.existsByUserIdAndBookIdAndStatus(1L, 2L, "BORROWED")).thenReturn(false);
        when(userClient.getUserById(1L)).thenReturn(ApiResponse.success("success", userDto));
        when(bookClient.getBookById(2L)).thenReturn(ApiResponse.success("success", bookDto));

        assertThrows(BusinessException.class, () -> borrowService.borrowBook(request));

        verify(borrowRecordRepository, times(1)).existsByUserIdAndBookIdAndStatus(1L, 2L, "BORROWED");
        verify(userClient, times(1)).getUserById(1L);
        verify(bookClient, times(1)).getBookById(2L);
        verify(bookClient, never()).borrowBook(anyLong());
    }

    @Test
    void returnBook_Success() {
        when(borrowRecordRepository.findByUserIdAndBookIdAndStatus(1L, 2L, "BORROWED")).thenReturn(Optional.of(record));
        when(userClient.getUserById(1L)).thenReturn(ApiResponse.success("success", userDto));
        when(bookClient.getBookById(2L)).thenReturn(ApiResponse.success("success", bookDto));

        BookResponseDTO returnedBook = BookResponseDTO.builder()
                .id(2L)
                .title("Java Architecture")
                .author("Author A")
                .quantity(4)
                .build();
        when(bookClient.returnBook(2L)).thenReturn(ApiResponse.success("success", returnedBook));

        when(borrowRecordRepository.save(any(BorrowRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        BorrowResponseDTO response = borrowService.returnBook(request);

        assertNotNull(response);
        assertEquals("RETURNED", response.getStatus());
        assertEquals(LocalDate.now(), response.getReturnDate());

        verify(borrowRecordRepository, times(1)).findByUserIdAndBookIdAndStatus(1L, 2L, "BORROWED");
        verify(bookClient, times(1)).returnBook(2L);
        verify(borrowRecordRepository, times(1)).save(any(BorrowRecord.class));
    }
}
