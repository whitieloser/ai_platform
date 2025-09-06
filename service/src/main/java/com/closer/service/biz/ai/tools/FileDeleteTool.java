package com.closer.service.biz.ai.tools;

import cn.hutool.json.JSONObject;
import com.closer.service.support.constant.AppConstant;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agent.tool.ToolMemoryId;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

/**
 * 文件删除工具
 * 支持AI 通过工具调用的方式删除文件
 */
@Slf4j
@Component
public class FileDeleteTool extends BaseTool {

    @Tool("删除指定路径的文件")
    public String deleteFile(
            @P("文件相对路径")
            String relativePath,
            @ToolMemoryId Long appId
    ){
        try{
            var path = Paths.get(relativePath);
            if(!path.isAbsolute()){
                var projectDirName = "vue_project_"+appId;
                var projectRoot = Paths.get(AppConstant.CODE_OUTPUT_ROOT_DIR,projectDirName);
                path = projectRoot.resolve(relativePath);
            }
            if(!Files.exists(path)){
                return "警告：文件不存在,无需删除 -" + relativePath;
            }
            if(!Files.isRegularFile(path)){
                return "错误：指定路径不是文件，无法删除 -" + relativePath;
            }
            var fileName = path.getFileName().toString();
            if(isImportantFile(fileName)){
                return "错误：不允许删除重要文件 -" + fileName;
            }
            Files.delete(path);
            log.info("成功删除文件：{}",path.toAbsolutePath());
            return "成功删除文件：" + relativePath;
        } catch (Exception e) {
            var errorMessage = "删除文件失败：" + relativePath + "错误：" + e.getMessage();
            log.error(errorMessage,e);
            return errorMessage;
        }
    }

    /**
     * 判断是否是重要文件，不允许删除
     */
    private boolean isImportantFile(String fileName){
        String[] importantFiles = {
                "package.json", "package-lock.json", "yarn.lock", "pnpm-lock.yaml",
                "vite.config.js", "vite.config.ts", "vue.config.js",
                "tsconfig.json", "tsconfig.app.json", "tsconfig.node.json",
                "index.html", "main.js", "main.ts", "App.vue", ".gitignore", "README.md"
        };
        return Arrays.stream(importantFiles).anyMatch(name->name.equalsIgnoreCase(fileName));
    }

    @Override
    public String getToolName() {
        return "deleteFile";
    }

    @Override
    public String getDisplayName() {
        return "删除文件";
    }

    @Override
    public String generateToolExecutedResult(JSONObject arguments) {
        var relativeFilePath = arguments.getStr("relativeFilePath");
        return String.format(" [工具调用] %s %s", getDisplayName(), relativeFilePath);
    }

}
