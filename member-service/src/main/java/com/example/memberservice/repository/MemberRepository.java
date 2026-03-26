package com.example.memberservice.repository;

import com.example.memberservice.model.Member;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class MemberRepository {

    private final List<Member> store = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public MemberRepository() {
        store.add(new Member(idCounter.getAndIncrement(), "Alice Johnson", "alice@library.com", "555-0101"));
        store.add(new Member(idCounter.getAndIncrement(), "Bob Smith",    "bob@library.com",   "555-0102"));
        store.add(new Member(idCounter.getAndIncrement(), "Carol White",  "carol@library.com", "555-0103"));
    }

    public List<Member> findAll() {
        return store;
    }

    public Optional<Member> findById(Long id) {
        return store.stream().filter(m -> m.getId().equals(id)).findFirst();
    }

    public Member save(Member member) {
        member.setId(idCounter.getAndIncrement());
        store.add(member);
        return member;
    }
}