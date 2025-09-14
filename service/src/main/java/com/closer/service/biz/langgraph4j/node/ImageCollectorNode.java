package com.closer.service.biz.langgraph4j.node;

import com.closer.service.biz.langgraph4j.service.ImageCollectionService;
import com.closer.service.biz.langgraph4j.state.WorkflowContext;
import com.closer.service.biz.langgraph4j.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.prebuilt.MessagesState;

import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

@Slf4j
public class ImageCollectorNode {

    public static AsyncNodeAction<MessagesState<String>>create(){
        return node_async(state->{
            var context = WorkflowContext.getContext(state);
            var originalPrompt =context.getOriginalPrompt();
            String imageListStr = "";
            try {
                //获取AI图片收集服务
                var imageCollectionService = SpringContextUtil.getBean(ImageCollectionService.class);
                //使用AI服务进行智能图片收集
                imageListStr = imageCollectionService.collectImages(originalPrompt);
                imageCollectionService.collectImages(originalPrompt);
            } catch (Exception e) {
                log.error("图片收集失败：{}",e.getMessage(),e);
            }

            //更新状态
            context.setCurrentStep("图片收集");
            context.setImageListStr(imageListStr);
            return WorkflowContext.saveContext(context);
        });
    }
}
