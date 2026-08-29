package com.library.borrowservice.client;

import com.library.borrowservice.dto.ApiResponse;
import com.library.borrowservice.dto.BookResponseDTO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PutExchange;

@HttpExchange("/books")
public interface BookClient {

    @GetExchange("/{id}")
    ApiResponse<BookResponseDTO> getBookById(@PathVariable("id") Long id);

    @PutExchange("/{id}/borrow")
    ApiResponse<BookResponseDTO> borrowBook(@PathVariable("id") Long id);

    @PutExchange("/{id}/return")
    ApiResponse<BookResponseDTO> returnBook(@PathVariable("id") Long id);
}
