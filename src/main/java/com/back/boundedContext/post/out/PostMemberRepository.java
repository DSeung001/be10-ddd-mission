package com.back.boundedContext.post.out;

import com.back.boundedContext.post.domain.PostMember;
import org.springframework.data.jpa.repository.JpaRepository;

// extends JpaRepository<PostMember, Integer>
// PostMember (첫 번째 제네릭): 이 리포지토리가 관리할 대상 엔티티(@Entity) 클래스 타입
// Integer (두 번째 제네릭): PostMember 엔티티의 기본 키(@Id) 필드의 데이터 타입
public interface PostMemberRepository extends JpaRepository<PostMember, Integer> {
}