package com.zrx.thirdParty;

import cn.hutool.json.JSONUtil;
import com.zrx.codesandbox.CodeSandBox;
import com.zrx.codesandbox.model.*;
import com.zrx.exception.BusinessException;
import com.zrx.reuslt.ResultCode;
import com.zrx.service.impl.OjProblemSubmitServiceImpl;
import okhttp3.*;
import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

/**
 * @version 1.0
 * @author: lkl
 */
public class ThirdPartyCodeSandBox implements CodeSandBox {
    private static final Logger log = LoggerFactory.getLogger(ThirdPartyCodeSandBox.class);

    private static final String secretKey="e5522deb51msh23abb203f21a9a8p148cf0jsnefc86a44fc50";
    private  static  final  String host="judge0-ce.p.rapidapi.com";

    public static void main(String[] args) throws IOException {
        OkHttpClient client = new OkHttpClient();

        MediaType mediaType = MediaType.parse("application/json");
        String code="print('Hello, World!')";
        ThirdPartyExecuteCodeRequest thirdPartyExecuteCodeRequest=new ThirdPartyExecuteCodeRequest();
        thirdPartyExecuteCodeRequest.setSource_code(code);
        thirdPartyExecuteCodeRequest.setLanguage_id(70);
        thirdPartyExecuteCodeRequest.setStdin("");
        String jsonStr = JSONUtil.toJsonStr(thirdPartyExecuteCodeRequest);
        RequestBody body = RequestBody.create(mediaType, jsonStr);
        Request request = new Request.Builder()
                .url("https://judge0-ce.p.rapidapi.com/submissions?base64_encoded=true&wait=true&fields=*")
                .post(body)
                .addHeader("x-rapidapi-key", "e5522deb51msh23abb203f21a9a8p148cf0jsnefc86a44fc50")
                .addHeader("x-rapidapi-host", "judge0-ce.p.rapidapi.com")
                .addHeader("Content-Type", "application/json")
                .build();
        Response response = client.newCall(request).execute();
        ThirdPartyExecuteCodeResponse thirdPartyExecuteCodeResponse = JSONUtil.toBean(response.body().string(), ThirdPartyExecuteCodeResponse.class);
        System.out.println(thirdPartyExecuteCodeResponse.toString());


    }

    @Override
    public ExecuteCodeResponse executeCode(ExecuteCodeRequest executeCodeRequest) throws IOException {
        List<String> inputList = executeCodeRequest.getInputList();
        String code = executeCodeRequest.getCode();
        String language = executeCodeRequest.getLanguage();
        OkHttpClient client = new OkHttpClient();
        MediaType mediaType = MediaType.parse("application/json");
        ThirdPartyExecuteCodeRequest thirdPartyExecuteCodeRequest=new ThirdPartyExecuteCodeRequest();
        thirdPartyExecuteCodeRequest.setLanguage_id(91);
        thirdPartyExecuteCodeRequest.setSource_code(code);
        ExecuteCodeResponse executeCodeResponse=new ExecuteCodeResponse();
        List<String> outPutList=new ArrayList<>();
        long maxMemory=0;
        long maxRunTime=0;
        int flag=0;
        for (String input:inputList){
            thirdPartyExecuteCodeRequest.setStdin(input);
            String requestBodyJson = JSONUtil.toJsonStr(thirdPartyExecuteCodeRequest);
            RequestBody body = RequestBody.create(mediaType,requestBodyJson);
            //同步判题
            Request request = new Request.Builder()
                    .url("https://judge0-ce.p.rapidapi.com/submissions?base64_encoded=true&wait=true&fields=*")
                    .post(body)
                    .addHeader("x-rapidapi-key", secretKey)
                    .addHeader("x-rapidapi-host", host)
                    .addHeader("Content-Type", "application/json")
                    .build();
            Response response = client.newCall(request).execute();
            //请求是否成功
            if (response.isSuccessful()){
                ThirdPartyExecuteCodeResponse thirdPartyExecuteCodeResponse = JSONUtil.toBean(response.body().string(), ThirdPartyExecuteCodeResponse.class);
                System.out.println(response.toString());
                System.out.println("输出为"+thirdPartyExecuteCodeResponse.toString());
                if (flag==0){
                    executeCodeResponse.setStatus(thirdPartyExecuteCodeResponse.getStatus().getId());
                }
                executeCodeResponse.setMessage(thirdPartyExecuteCodeResponse.getMessage()==null?thirdPartyExecuteCodeResponse.getStatus().getDescription():thirdPartyExecuteCodeResponse.getMessage());

                if (thirdPartyExecuteCodeResponse.getStatus().getId()!=3){
                    flag=1;
                    break;
                }
                JudgeInfo judgeInfo=new JudgeInfo();
                maxMemory=Math.max(thirdPartyExecuteCodeResponse.getMemory().longValue(),maxMemory);
                judgeInfo.setMemory(maxMemory);
                //毫秒
                double time = Double.parseDouble(thirdPartyExecuteCodeResponse.getTime());
                maxRunTime=(long)Math.max((time*1000L),maxRunTime);
                judgeInfo.setTime(maxRunTime);
                judgeInfo.setMessage(thirdPartyExecuteCodeResponse.getMessage()==null?thirdPartyExecuteCodeResponse.getStatus().getDescription():thirdPartyExecuteCodeResponse.getMessage());
                executeCodeResponse.setJudgeInfo(judgeInfo);
                outPutList.add(thirdPartyExecuteCodeResponse.getStdout());

                log.debug(executeCodeResponse+"");
            }
            else {
                log.error("请求失败");
                throw new BusinessException(ResultCode.SERVICE_UNAVAILABLE.getCode(),"第三方代码沙箱不可用");
            }

        }
        executeCodeResponse.setOuputList(outPutList);
        return  executeCodeResponse;


    }
}
