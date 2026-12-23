package com.back.boundedContext.post.out;

import com.back.boundedContext.post.domain.PostMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// extends JpaRepository<PostMember, Integer>
// PostMember (첫 번째 제네릭): 이 리포지토리가 관리할 대상 엔티티(@Entity) 클래스 타입
// Integer (두 번째 제네릭): PostMember 엔티티의 기본 키(@Id) 필드의 데이터 타입
public interface PostMemberRepository extends JpaRepository<PostMember, Integer> {
    Optional<PostMember> findByUsername(String username);
}

/*
* Repository 인터페이스의 구현은 Spring Data JPA가 런타임에 프록시로 자동 생성해요.
* 메서드 이름으로 쿼리도 만들어 줘요.
* JPA는 그 밑에서 쓰이는 표준 명세이고
* 실제 SQL 실행은 구현체인 Hibernate가 수행
* */

