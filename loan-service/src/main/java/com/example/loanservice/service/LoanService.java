package com.example.loanservice.service;

import com.example.loanservice.model.Loan;

import java.util.List;

public interface LoanService {

    List<Loan> getAllLoans();

    Loan borrowBook(Long memberId, Long bookId);
}