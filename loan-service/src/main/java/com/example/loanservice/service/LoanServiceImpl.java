package com.example.loanservice.service;

import com.example.loanservice.client.BookClient;
import com.example.loanservice.client.MemberClient;
import com.example.loanservice.dto.BookDto;
import com.example.loanservice.dto.MemberDto;
import com.example.loanservice.model.Loan;
import com.example.loanservice.repository.LoanRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final MemberClient memberClient;
    private final BookClient bookClient;

    public LoanServiceImpl(LoanRepository loanRepository,
                           MemberClient memberClient,
                           BookClient bookClient) {
        this.loanRepository = loanRepository;
        this.memberClient = memberClient;
        this.bookClient = bookClient;
    }

    @Override
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    @Override
    public Loan borrowBook(Long memberId, Long bookId) {
        // Validate member via Feign → member-service
        MemberDto member = memberClient.getMemberById(memberId);

        // Validate and mark book via Feign → book-service
        BookDto book = bookClient.getBookById(bookId);
        if (!book.isAvailable()) {
            throw new IllegalStateException("Book '" + book.getTitle() + "' is not available.");
        }
        bookClient.borrowBook(bookId);

        Loan loan = new Loan(
                null,
                member.getId(), member.getName(),
                book.getId(), book.getTitle(), book.getAuthor(),
                LocalDate.now()
        );
        return loanRepository.save(loan);
    }
}