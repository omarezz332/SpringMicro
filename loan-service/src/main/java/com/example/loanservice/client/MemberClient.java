package com.example.loanservice.client;

import com.example.loanservice.dto.MemberDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// "member-service" must match spring.application.name in member-service/application.yml
// Eureka resolves this name to the actual host:port at runtime
@FeignClient(name = "member-service")
public interface MemberClient {

    @GetMapping("/members/{id}")
    MemberDto getMemberById(@PathVariable("id") Long id);
}