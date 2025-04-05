package com.zrx.codesandbox.impl_pool.docker;

import com.zrx.codesandbox.impl_pool.template.CodeSandboxTemplate;
import com.zrx.codesandbox.impl_pool.template.CodeSandboxTemplatePool;
import com.zrx.codesandbox.model.ExecuteCodeRequest;
import com.zrx.codesandbox.model.ExecuteCodeResponse;
import org.springframework.stereotype.Service;

@Service("JavaDockerPoolCodeSandbox")
public class JavaDockerCodeSandbox extends CodeSandboxTemplatePool {

	public JavaDockerCodeSandbox() {
		super();
		super.GLOBAL_CODE_FILE_NAME = "Main.java";
		super.ImageName = "openjdk:8-alpine";
		super.volumnName = "/java";
	}

	@Override
	public ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest) {
		return super.executeCode(executeCodeRequest);
	}

}
