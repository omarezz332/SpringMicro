package com.example.memberservice.service;

import com.example.memberservice.model.Member;

import java.util.List;
import java.util.Optional;

public interface MemberService {

    List<Member> getAllMembers();

    Optional<Member> getMemberById(Long id);

    Member createMember(Member member);
}