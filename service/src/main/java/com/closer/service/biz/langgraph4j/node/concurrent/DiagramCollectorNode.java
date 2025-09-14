package com.closer.service.biz.langgraph4j.node.concurrent;

import com.closer.service.biz.langgraph4j.model.ImageResource;
import com.closer.service.biz.langgraph4j.state.WorkflowContext;
import com.closer.service.biz.langgraph4j.tools.MermaidDiagramTool;
import com.closer.service.biz.langgraph4j.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.action.AsyncNodeAction;
import org.bsc.langgraph4j.prebuilt.MessagesState;

import java.util.ArrayList;

import static org.bsc.langgraph4j.action.AsyncNodeAction.node_async;

/**
 * 架构图生成节点
 */
@Slf4j
public class DiagramCollectorNode {

    public static AsyncNodeAction<MessagesState<String>> create() {
        return node_async(state -> {
            var context = WorkflowContext.getContext(state);
            var diagrams = new ArrayList<ImageResource>();
            try {
                var plan = context.getImageCollectionPlan();
                if (plan != null && plan.getDiagramTasks() != null) {
                    var diagramTool = SpringContextUtil.getBean(MermaidDiagramTool.class);
                    log.info("开始并发生成架构图，任务数: {}", plan.getDiagramTasks().size());
                    for (var task : plan.getDiagramTasks()) {
                        var images = diagramTool.generateMermaidDiagram(
                                task.mermaidCode(), task.description());
                        if (images != null) {
                            diagrams.addAll(images);
                        }
                    }
                    log.info("架构图生成完成，共生成 {} 张图片", diagrams.size());
                }
            } catch (Exception e) {
                log.error("架构图生成失败: {}", e.getMessage(), e);
            }
            context.setDiagrams(diagrams);
            context.setCurrentStep("架构图生成");
            return WorkflowContext.saveContext(context);
        });
    }
}
