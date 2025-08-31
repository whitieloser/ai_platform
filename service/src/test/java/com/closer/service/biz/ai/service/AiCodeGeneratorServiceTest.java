package com.closer.service.biz.ai.service;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AiCodeGeneratorServiceTest {

    @Resource
    private AiCodeGeneratorService aiCodeGeneratorService;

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
}