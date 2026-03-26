package com.example.loanservice.client;

import com.example.loanservice.dto.BookDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

// "book-service" must match spring.application.name in book-service/application.yml
@FeignClient(name = "book-service")
public interface BookClient {

    @GetMapping("/books/{id}")
    BookDto getBookById(@PathVariable("id") Long id);

    @PutMapping("/books/{id}/borrow")
    BookDto borrowBook(@PathVariable("id") Long id);
}