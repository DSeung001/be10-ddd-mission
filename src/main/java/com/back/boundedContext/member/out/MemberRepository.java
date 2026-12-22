package com.back.boundedContext.member.out;

import com.back.boundedContext.member.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// 현재 폴더 구조는 JAP에 종속되지만 이해를 위해 감안
public interface MemberRepository extends JpaRepository<Member, Integer> {
    Optional<Member> findByUsername(String username);
}