package com.zrx.codesandbox.model;

import lombok.Data;

import java.util.Base64;

/**
 * @version 1.0
 * @author: lkl
 */
@Data
public class ThirdPartyExecuteCodeRequest {
    private Integer language_id;        // 编程语言 ID（必需）
    private String source_code;     // 源代码（必需）
    private String stdin;           // 标准输入（可选）
    private String expected_output; // 期望输出（可选）
    private Float cpu_time_limit;  // CPU 时间限制（可选）
    private Float memory_limit;       // 内存限制（可选）

    public void setSource_code(String source_code) {
        this.source_code= Base64.getEncoder().encodeToString(source_code.getBytes());
    }

    public void setStdin(String stdin) {
        this.stdin = Base64.getEncoder().encodeToString(stdin.getBytes());
    }

    public void setExpected_output(String expected_output) {
        this.expected_output = Base64.getEncoder().encodeToString(expected_output.getBytes());
    }
}
