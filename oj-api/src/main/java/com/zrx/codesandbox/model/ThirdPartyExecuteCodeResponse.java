package com.zrx.codesandbox.model;

import lombok.Data;

import java.util.Base64;

/**
 * @version 1.0
 * @author: lkl
 */
@Data
public class ThirdPartyExecuteCodeResponse {
    private String stdout;        // 程序运行的标准输出
    private String stderr;        // 程序运行的错误输出
    private String compile_output; // 编译错误输出（如果有）
    private String message;       // 错误信息（如果有）
    private Status status;        // 执行状态
    private String time;          // 执行耗时（秒）
    private Integer memory;           // 使用的内存（KB）
    private String token;         // 唯一标识符，用于异步请求
    @Data
    public static class Status{
        private Integer id;              // 状态 ID（如 3 表示 Accepted）
        private String description;  // 状态描述（如 "Accepted"）
    }

    public String getStdout() {
        if (stdout==null) return null;
        byte[] decodedBytes = Base64.getDecoder().decode(stdout);
        return new String(decodedBytes);
    }

    public String getStderr() {
        if (stderr==null) return null;
        byte[] decodedBytes = Base64.getDecoder().decode(stderr);
        return new String(decodedBytes);
    }

    public String getCompile_output() {
        if (compile_output==null) return null;
        byte[] decodedBytes = Base64.getDecoder().decode(compile_output);
        return new String(decodedBytes);
    }
}
