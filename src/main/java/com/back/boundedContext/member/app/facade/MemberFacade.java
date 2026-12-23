package com.back.boundedContext.member.app.facade;

import com.back.boundedContext.member.app.useCase.MemberJoinUseCase;
import com.back.boundedContext.member.domain.Member;
import com.back.boundedContext.member.out.MemberRepository;
import com.back.global.rsData.RsData;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class MemberFacade {
    private final MemberRepository memberRepository;
    private final MemberJoinUseCase memberJoinUseCase;

    public MemberFacade(MemberRepository memberRepository, MemberJoinUseCase memberJoinUseCase) {
        this.memberRepository = memberRepository;
        this.memberJoinUseCase = memberJoinUseCase;
    }

    @Transactional
    public RsData<Member> join(String username, String password, String nickname){
        return memberJoinUseCase.join(username, password, nickname);
    }

    @Transactional(readOnly = true)
    public long count() {
        return memberRepository.count();
    }

    @Transactional(readOnly = true)
    public Optional<Member> findByUsername(String username) {
        return memberRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public Optional<Member> findById(int id){
        return memberRepository.findById(id);
    }
}