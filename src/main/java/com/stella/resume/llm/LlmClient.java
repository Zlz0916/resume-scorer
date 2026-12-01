package com.stella.resume.llm;

/** 大模型客户端接口。 */
public interface LlmClient {

    
    String complete(String systemPrompt, String userPrompt);

    /** 当前实现的名称，写进日志方便排查 */
    String providerName();
}
