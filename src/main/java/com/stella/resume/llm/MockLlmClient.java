package com.stella.resume.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Mock 大模型：不联网、不花钱，本地就能跑通全流程。
 *
 * <p>它的输出<b>不是随机数</b>，而是根据简历正文做了几个简单统计：
 * 技术关键词命中数、项目/实习关键词数、量化结果数、文本长度。
 * 所以同一份简历每次得分一样，方便演示和写测试。
 *
 * <p>面试价值：这体现了「把外部依赖抽象成接口」的工程能力——
 * 开发阶段用 Mock 跑通链路，上线前把 provider 切到 openai 即可。
 */
@Slf4j
public class MockLlmClient implements LlmClient {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String[] TECH_KEYWORDS = {
            "java", "spring", "springboot", "redis", "mysql", "mybatis", "jvm",
            "并发", "多线程", "分布式", "docker", "kafka", "linux", "算法"
    };

    private static final String[] EXPERIENCE_KEYWORDS = {
            "实习", "项目", "竞赛", "开源", "github", "奖学金", "负责", "重构", "优化"
    };

    private static final String[] QUANTIFIED_MARKERS = {
            "%", "qps", "ms", "万", "次", "提升", "降低", "从"
    };

    @Override
    public String complete(String systemPrompt, String userPrompt) {
        // 模拟一点点网络延迟，让前端的「分析中」状态能被看到
        sleep(400);

        String text = userPrompt.toLowerCase(Locale.ROOT);
        int techHits = countHits(text, TECH_KEYWORDS);
        int expHits = countHits(text, EXPERIENCE_KEYWORDS);
        int quantHits = countHits(text, QUANTIFIED_MARKERS);
        int length = userPrompt.length();

        int techScore = clamp(40 + techHits * 6);
        int projectScore = clamp(35 + expHits * 8 + quantHits * 5);
        int clarityScore = clarityScore(length);
        int matchScore = clamp(30 + techHits * 7);

        int overall = (int) Math.round(
                techScore * 0.3 + projectScore * 0.3 + clarityScore * 0.2 + matchScore * 0.2);

        Map<String, Integer> dimensions = new LinkedHashMap<>();
        dimensions.put("技术深度", techScore);
        dimensions.put("项目经验", projectScore);
        dimensions.put("表达清晰度", clarityScore);
        dimensions.put("岗位匹配度", matchScore);

        List<String> suggestions = new ArrayList<>();
        if (projectScore < 70) {
            suggestions.add("项目描述缺少量化结果，建议补充 QPS、耗时、数据量等指标");
        }
        if (techScore < 70) {
            suggestions.add("技术栈偏窄，建议补一个中间件（Redis / Kafka）的实际使用场景");
        }
        if (quantHits == 0) {
            suggestions.add("全篇没有数字，面试官很难判断贡献大小，建议每条经历都量化");
        }
        // 兜底到 3 条：用互不相同的备选，避免出现三条一模一样的建议
        List<String> fallbacks = List.of(
                "建议按「背景-方案-结果」重写项目经历，突出你个人的决策",
                "建议补一段实习或开源经历，哪怕是小的也能显著加分",
                "建议在简历顶部加一行「求职意向：Java 后端实习」，方便 HR 快速匹配");
        for (String fallback : fallbacks) {
            if (suggestions.size() >= 3) {
                break;
            }
            if (!suggestions.contains(fallback)) {
                suggestions.add(fallback);
            }
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("score", clamp(overall));
        report.put("summary", summaryOf(overall));
        report.put("dimensions", dimensions);
        report.put("suggestions", suggestions);

        try {
            return MAPPER.writeValueAsString(report);
        } catch (Exception e) {
            throw new IllegalStateException("Mock 报告序列化失败", e);
        }
    }

    @Override
    public String providerName() {
        return "mock";
    }

    private int countHits(String text, String[] keywords) {
        int hits = 0;
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                hits++;
            }
        }
        return hits;
    }

    private int clarityScore(int length) {
        if (length < 300) {
            return 45;
        }
        if (length < 800) {
            return 65;
        }
        if (length <= 6000) {
            return 85;
        }
        return 70;
    }

    private String summaryOf(int overall) {
        if (overall >= 80) {
            return "简历质量较好，项目和技术栈都比较扎实，可以冲击中大型公司的实习岗位。";
        }
        if (overall >= 70) {
            return "基础不错，但项目深度和量化不够，建议补充 1 个能讲透的项目。";
        }
        if (overall >= 60) {
            return "处于及格线附近，技术栈有了但项目偏薄，需要重点打磨项目经历。";
        }
        return "当前简历竞争力不足，建议先补齐项目和技术栈，再投递。";
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
