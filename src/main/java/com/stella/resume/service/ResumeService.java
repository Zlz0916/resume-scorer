package com.stella.resume.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stella.resume.common.BusinessException;
import com.stella.resume.common.ErrorCode;
import com.stella.resume.config.ResumeProperties;
import com.stella.resume.mapper.ResumeMapper;
import com.stella.resume.model.AnalysisStatus;
import com.stella.resume.model.dto.ResumeDetailResponse;
import com.stella.resume.model.dto.ResumeListItem;
import com.stella.resume.model.dto.SubmitResponse;
import com.stella.resume.model.entity.ResumeEntity;
import com.stella.resume.parser.DocumentParserFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 简历的增删查：上传解析、查询、删除。
 *
 * <p>真正耗时的 AI 评分不在这里，在 {@link ResumeAnalysisService} 里异步执行。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeService {

    private static final long MAX_FILE_BYTES = 10L * 1024 * 1024;

    private final ResumeMapper resumeMapper;
    private final DocumentParserFactory parserFactory;
    private final ResumeProperties properties;
    private final ResumeAnalysisService analysisService;
    private final ObjectMapper objectMapper;

    /**
     * 上传简历：同步解析文本 → 落库 → 异步触发 AI 评分 → 立刻返回。
     *
     * <p><b>注意这里没有加 @Transactional，这是故意的</b>：
     * 如果加了事务，异步线程可能在事务提交前就去查这条记录，查不到（经典坑）。
     * 单条 insert 本身就是原子的，不需要事务包裹。
     */
    public SubmitResponse submit(MultipartFile file) {
        validate(file);

        String fileName = file.getOriginalFilename() == null ? "unnamed" : file.getOriginalFilename();
        byte[] bytes = readBytes(file);
        String text = parserFactory.parse(fileName, bytes);

        if (text == null || text.isBlank()) {
            throw new BusinessException(ErrorCode.PARSE_FAILED, "文件里没有解析到文字（可能是扫描件）");
        }
        if (text.length() > properties.getMaxTextLength()) {
            text = text.substring(0, properties.getMaxTextLength());
            log.warn("简历文本超长，已截断到 {} 字: {}", properties.getMaxTextLength(), fileName);
        }

        LocalDateTime now = LocalDateTime.now();
        ResumeEntity entity = new ResumeEntity();
        entity.setFileName(fileName);
        entity.setFileType(extensionOf(fileName));
        entity.setContentText(text);
        entity.setStatus(AnalysisStatus.PENDING.name());
        entity.setRetryCount(0);
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        resumeMapper.insert(entity);

        // 交给线程池，接口立即返回
        analysisService.analyzeAsync(entity.getId());
        log.info("简历已提交 id={} file={} chars={}", entity.getId(), fileName, text.length());

        return new SubmitResponse(entity.getId(), entity.getStatus(), fileName);
    }

    public ResumeDetailResponse get(Long id) {
        ResumeEntity entity = loadOrThrow(id);
        return new ResumeDetailResponse(
                entity.getId(),
                entity.getFileName(),
                entity.getStatus(),
                entity.getScore(),
                entity.getSummary(),
                readJsonMap(entity.getDimensionsJson()),
                readJsonList(entity.getSuggestionsJson()),
                entity.getErrorMsg(),
                entity.getRetryCount() == null ? 0 : entity.getRetryCount(),
                entity.getCreateTime());
    }

    public List<ResumeListItem> list() {
        List<ResumeEntity> entities = resumeMapper.selectList(null);
        return entities.stream()
                .sorted((a, b) -> Long.compare(b.getId(), a.getId()))
                .map(e -> new ResumeListItem(e.getId(), e.getFileName(), e.getStatus(),
                        e.getScore(), e.getCreateTime()))
                .toList();
    }

    public void delete(Long id) {
        ResumeEntity entity = loadOrThrow(id);
        resumeMapper.deleteById(entity.getId());
        log.info("已删除简历 id={}", id);
    }

    private ResumeEntity loadOrThrow(Long id) {
        ResumeEntity entity = resumeMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ErrorCode.RESUME_NOT_FOUND);
        }
        return entity;
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.FILE_EMPTY);
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new BusinessException(ErrorCode.FILE_TOO_LARGE);
        }
    }

    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.PARSE_FAILED, "读取文件失败");
        }
    }

    private String extensionOf(String fileName) {
        int index = fileName.lastIndexOf('.');
        return index < 0 ? "" : fileName.substring(index + 1).toLowerCase();
    }

    private Map<String, Integer> readJsonMap(String json) {
        if (json == null || json.isBlank()) {
            return new LinkedHashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<LinkedHashMap<String, Integer>>() {
            });
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }

    private List<String> readJsonList(String json) {
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<ArrayList<String>>() {
            });
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
