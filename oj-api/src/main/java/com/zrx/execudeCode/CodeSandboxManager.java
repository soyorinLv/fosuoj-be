package com.zrx.execudeCode;

import com.zrx.codesandbox.CodeSandBox;
import com.zrx.codesandbox.LocalCodeSandbox;
import com.zrx.exception.BusinessException;
import com.zrx.remote.RemoteCodeSandbox;
import com.zrx.thirdParty.ThirdPartyCodeSandBox;

import static com.zrx.reuslt.ResultCode.NOT_FOUND;

public class CodeSandboxManager {

	public static CodeSandBox instance(String type) {
		if (type.equals("remote")) {
			return new RemoteCodeSandbox();
		}
		else if (type.equals("local")) {
			return new LocalCodeSandbox();
		}
		else if(type.equals("thirdParty")){
			return new ThirdPartyCodeSandBox();
		}
		else {
			throw new BusinessException(NOT_FOUND);
		}
	}

}
