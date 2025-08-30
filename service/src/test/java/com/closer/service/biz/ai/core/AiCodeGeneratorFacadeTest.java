package com.closer.service.biz.ai.core;

import com.closer.service.biz.ai.enums.CodeGenTypeEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AiCodeGeneratorFacadeTest {

    @Resource
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Test
    void generateAndSaveCode() {
        var file = aiCodeGeneratorFacade.generateAndSaveCode("生成一个简单的HTML页面，内容是一个简单的任务记录小工具，代码不超过一百行", CodeGenTypeEnum.HTML);
    }


}