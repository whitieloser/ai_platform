package com.closer.service.biz.langgraph4j.node;

import com.closer.service.biz.langgraph4j.enums.ImageCategoryEnum;
import com.closer.service.biz.langgraph4j.model.ImageResource;
import com.closer.service.biz.langgraph4j.state.WorkflowContext;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.prebuilt.MessagesState;

import java.util.Arrays;

import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

@Slf4j
public class ImageCollectorNode {

    public static AsyncNodeAction<MessagesState<String>>create(){
        return node_async(state->{
            var context = WorkflowContext.getContext(state);
            log.info("执行节点：图片收集");

            //todo 实际执行图片收集逻辑

            //简单的假数据
            var imageList = Arrays.asList(
                    ImageResource.builder()
                            .category(ImageCategoryEnum.CONTENT)
                            .description("假数据图片1")
                            .url("https:/www.codefather.cn/logo.png")
                            .build(),
                    ImageResource.builder()
                            .category(ImageCategoryEnum.CONTENT)
                            .description("假数据图片2")
                            .url("https:/www.codefather.cn/logo.png")
                            .build()
            );

            //更新状态
            context.setCurrentStep("图片收集");
            context.setImageList(imageList);
            log.info("图片收集完成，共收集{}张图片",imageList.size());
            return WorkflowContext.saveContext(context);
        });
    }
}
