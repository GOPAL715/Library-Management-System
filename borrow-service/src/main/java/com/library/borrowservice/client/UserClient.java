package com.library.borrowservice.client;

import com.library.borrowservice.dto.ApiResponse;
import com.library.borrowservice.dto.UserResponseDTO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange("/users")
public interface UserClient {

    @GetExchange("/{id}")
    ApiResponse<UserResponseDTO> getUserById(@PathVariable("id") Long id);
}
