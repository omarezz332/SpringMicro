package com.example.loanservice.controller;

import com.example.loanservice.model.Loan;
import com.example.loanservice.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    public List<Loan> getAllLoans() {
        return loanService.getAllLoans();
    }

    @PostMapping("/borrow")
    public ResponseEntity<?> borrowBook(@RequestParam Long memberId,
                                        @RequestParam Long bookId) {
        try {
            Loan loan = loanService.borrowBook(memberId, bookId);
            return ResponseEntity.ok(loan);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Member or book not found.");
        }
    }
}