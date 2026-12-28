package com.back.boundedContext.post.in;

import com.back.boundedContext.post.app.facade.PostFacade;
import com.back.boundedContext.post.domain.Post;
import com.back.shared.post.dto.PostDto;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/post/posts")
@RequiredArgsConstructor
public class ApiV1PostController {

    private final PostFacade postFacade;

    /*
    컨트롤러에도 @Transactional(readOnly = true)를 거는 이유

    open-in-view: false 이므로 영속성 컨텍스트는 트랜잭션이 끝나면 함께 닫힌다.

    1) Facade에만 트랜잭션이 있는 경우
       - postFacade.findByOrderByIdDesc() 가 리턴되는 순간 트랜잭션 종료 → 영속성 컨텍스트 닫힘
       - 이후 컨트롤러에서 new PostDto(post) 실행 시 post.getAuthor().getNickname() 같은
         LAZY 필드에 접근하면 프록시를 초기화할 수 없어 LazyInitializationException 발생

    2) 컨트롤러에도 트랜잭션이 있는 경우
       - 컨트롤러 메서드 시작 시 트랜잭션이 열리고, Facade의 @Transactional은
         기본 전파 속성(REQUIRED)에 의해 기존 트랜잭션에 참여한다
       - 따라서 Facade가 리턴된 뒤에도 영속성 컨텍스트가 살아 있어
         DTO 변환 중 LAZY 필드에 접근해도 정상적으로 조회된다

    ┌────────────────┬────────────┬───────────────────────┐
    │                │ Facade에만 │    Controller에도     │
    ├────────────────┼────────────┼───────────────────────┤
    │ 트랜잭션 범위  │ 조회까지   │ 조회부터 DTO 변환까지 │
    ├────────────────┼────────────┼───────────────────────┤
    │ LAZY 필드 접근 │ ❌ 에러    │ ✅ 가능               │
    └────────────────┴────────────┴───────────────────────┘
    */
    @GetMapping
    @Transactional(readOnly = true)
    public List<PostDto> getItems() {
        return postFacade
                .findByOrderByIdDesc()
                .stream()
                .map(Post::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public PostDto getItem(
            @PathVariable int id
    ) {
        return postFacade
                .findById(id)
                .map(Post::toDto)
                .get();
    }
}
