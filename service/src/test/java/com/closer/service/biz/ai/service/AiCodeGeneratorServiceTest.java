package com.closer.service.biz.ai.service;

import com.closer.service.biz.ai.core.AiCodeGeneratorFacade;
import com.closer.service.biz.ai.enums.CodeGenTypeEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

import java.util.List;

@SpringBootTest
class AiCodeGeneratorServiceTest {

    @Resource
    private AiCodeGeneratorService aiCodeGeneratorService;

    @Resource
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Test
    void generateHtmlCode() {
        var result = aiCodeGeneratorService.generateHtmlCode("生成一个简单的HTML页面，内容是一个简单的工作记录小工具，代码不超过一百行");
        Assertions.assertNotNull(result);
    }

    @Test
    void generateMultiFileCode() {
        var result = aiCodeGeneratorService.generateMultiFileCode("生成一个简单的HTML页面，内容是一个简单的工作记录小工具，代码不超过一百行");
        Assertions.assertNotNull(result);
    }

    @Test
    void generateVueProjectCodeStream() {
        Flux<String> codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream(
                "简单的任务记录网站，总代码量不超过 200 行",
                CodeGenTypeEnum.VUE_PROJECT, 1L);
        // 阻塞等待所有数据收集完成
        List<String> result = codeStream.collectList().block();
        // 验证结果
        Assertions.assertNotNull(result);
        String completeContent = String.join("", result);
        Assertions.assertNotNull(completeContent);
    }

}