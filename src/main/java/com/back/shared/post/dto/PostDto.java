package com.back.shared.post.dto;

import com.back.boundedContext.post.domain.Post;
import lombok.AllArgsConstructor;
import lombok.Getter;
import com.fasterxml.jackson.annotation.JsonCreator;

import java.time.LocalDateTime;

/*
@JsonCreator는 Jackson에서 JSON을 객체로 역직렬화할 때
기본 생성자 + setter 대신 지정한 생성자나 정적 팩토리 메서드로
인스턴스를 만들게 하는 어노테이션

mode = JsonCreator.Mode.PROPERTIES: JSON의 각 키-값(Key-Value) 쌍을
생성자의 파라미터 이름에 맞춰 1:1로 매핑하라는 모드입니다
* */
@AllArgsConstructor(
        onConstructor_ = @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
)
@Getter
public class PostDto {
    private final int id;
    private final LocalDateTime createDate;
    private final LocalDateTime modifyDate;
    private final int authorId;
    private final String authorName;
    private final String title;
    private final String content;

    public PostDto(Post post) {
        this(
                post.getId(),
                post.getCreateDate(),
                post.getModifyDate(),
                post.getAuthor().getId(),
                post.getAuthor().getNickname(),
                post.getTitle(),
                post.getContent()
        );
    }
}