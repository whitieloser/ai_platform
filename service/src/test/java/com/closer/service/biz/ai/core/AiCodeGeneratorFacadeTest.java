package com.closer.service.biz.ai.core;

import com.closer.service.biz.ai.enums.CodeGenTypeEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AiCodeGeneratorFacadeTest {

    @Autowired
    private AiCodeGeneratorFacade aiCodeGeneratorFacade;

    @Test
    void generateAndSaveCodeStream() {
        var codeStream = aiCodeGeneratorFacade.generateAndSaveCodeStream(
                "生成一个简单的HTML页面，内容是一个简单的任务记录小工具，代码不超过一百行", CodeGenTypeEnum.MULTI_FILE,1L);
        //阻塞等待所有数据收集完成
        var result = codeStream.collectList().block();
        //验证结果
        Assertions.assertNotNull(result);
        var completeContent = String.join("", result);
        Assertions.assertNotNull(completeContent);
    }
}