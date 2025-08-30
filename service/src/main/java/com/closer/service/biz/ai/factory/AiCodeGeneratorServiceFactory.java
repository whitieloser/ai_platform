package com.closer.service.biz.ai.factory;

import com.closer.service.biz.ai.service.AiCodeGeneratorService;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiCodeGeneratorServiceFactory {

    private final ChatModel chatModel;

    public AiCodeGeneratorServiceFactory(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Bean
    public AiCodeGeneratorService aiCodeGeneratorService() {
        return AiServices.create(AiCodeGeneratorService.class,chatModel);
    }
}
