package com.back.boundedContext.member.app.facade;

import com.back.boundedContext.member.app.useCase.MemberJoinUseCase;
import com.back.boundedContext.member.domain.Member;
import com.back.boundedContext.member.out.MemberRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class MemberFacade {
    private final MemberRepository memberRepository;
    private final MemberJoinUseCase memberJoinUseCase;

    public MemberFacade(MemberRepository memberRepository, MemberJoinUseCase memberJoinUseCase) {
        this.memberRepository = memberRepository;
        this.memberJoinUseCase = memberJoinUseCase;
    }

    public Member join(String username, String password, String nickname){
        return memberJoinUseCase.join(username, password, nickname);
    }

    public long count() {
        return memberRepository.count();
    }

    public Optional<Member> findByUsername(String username) {
        return memberRepository.findByUsername(username);
    }

    public Optional<Member> findById(int id){
        return memberRepository.findById(id);
    }
}