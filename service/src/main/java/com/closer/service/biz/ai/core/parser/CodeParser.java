package com.closer.service.biz.ai.core.parser;

/**
 * 代码解析器接口
 * @param <T>
 */
public interface CodeParser<T> {

    /**
     * 解析代码
     * @param codeContent 原始代码内容
     * @return 解析结果
     */
    T parseCode(String codeContent);
}
