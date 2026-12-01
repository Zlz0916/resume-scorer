package com.stella.resume.llm;

/**
 * 大模型客户端接口。
 *
 * <p>业务层只依赖这个接口，不关心背后是 Mock、DeepSeek 还是通义千问。
 * 换模型时只需要新增一个实现 + 改配置，不动业务代码。
 */
public interface LlmClient {

    /**
     * @param systemPrompt 系统提示词（角色 + 输出格式约束）
     * @param userPrompt   用户提示词（简历正文）
     * @return 模型原始输出（期望是 JSON 字符串）
     */
    String complete(String systemPrompt, String userPrompt);

    /** 当前实现的名称，写进日志方便排查 */
    String providerName();
}
