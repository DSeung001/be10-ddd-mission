package com.back.global.global;

import com.back.global.eventPublisher.EventPublisher;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GlobalConfig {
    @Getter
    private static EventPublisher eventPublisher;

    // 스프링 컨테이너에 등록된 빈(Bean)을 타입에 맞춰
    // 자동으로 찾아 의존성 주입(DI)을 해주는 어노테이션
    @Autowired
    public void setEventPublisher(EventPublisher eventPublisher){
        GlobalConfig.eventPublisher = eventPublisher;
    }
}
