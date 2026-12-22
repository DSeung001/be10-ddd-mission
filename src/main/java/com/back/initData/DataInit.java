package com.back.initData;

import com.back.entity.Member;
import com.back.service.MemberService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.transaction.annotation.Transactional;

@Configuration
@Slf4j
public class DataInit {
    private final DataInit self;
    private final MemberService memberService;

    public DataInit(@Lazy DataInit self, MemberService memberService) {
        this.self = self;
        this.memberService = memberService;
    }

    @Bean
    public ApplicationRunner baseInitDataRunner() {
        return args -> {
            self.makeBaseMembers();
        };
    }

    // Spring의 AOP Proxy를 거쳐 @Transactional을 실행하기 위함
    // AOP: 공통 관심사를 핵심 비즈니스 로직에서 분리하는 프로그래밍 패러다임
    // AOP Proxy: 메서드 호출에 개입하여 공통 기능을 실행하는 실제 대리 객체 = Go의 미들웨어과 유사
    // 내부 바로 접근은 AOP를 우회하므로 주의
    @Transactional
    public void makeBaseMembers() {
        if (memberService.count() > 0) return;
        Member systemMember = memberService.join("system", "1234", "시스템");
        Member holdingMember = memberService.join("holding", "1234", "홀딩");
        Member adminMember = memberService.join("admin", "1234", "관리자");
        Member user1Member = memberService.join("user1", "1234", "유저1");
        Member user2Member = memberService.join("user2", "1234", "유저2");
        Member user3Member = memberService.join("user3", "1234", "유저3");
    }
}