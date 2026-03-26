package com.example.loanservice.repository;

import com.example.loanservice.model.Loan;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class LoanRepository {

    private final List<Loan> store = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public List<Loan> findAll() {
        return store;
    }

    public Loan save(Loan loan) {
        loan.setLoanId(idCounter.getAndIncrement());
        store.add(loan);
        return loan;
    }
}