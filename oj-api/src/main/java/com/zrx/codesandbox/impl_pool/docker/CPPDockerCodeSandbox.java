package com.zrx.codesandbox.impl_pool.docker;

import com.zrx.codesandbox.impl_pool.template.CodeSandboxTemplate;
import com.zrx.codesandbox.impl_pool.template.CodeSandboxTemplatePool;
import com.zrx.codesandbox.model.ExecuteCodeRequest;
import com.zrx.codesandbox.model.ExecuteCodeResponse;

public class CPPDockerCodeSandbox extends CodeSandboxTemplatePool {

	public CPPDockerCodeSandbox() {
		super();
		super.GLOBAL_CODE_FILE_NAME = "main.cpp";
		super.ImageName = "gcc:latest";
		super.volumnName = "/cpp";
	}

	@Override
	public ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest) {
		return super.executeCode(executeCodeRequest);
	}

}
