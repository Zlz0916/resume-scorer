package com.stella.resume.controller;

import com.stella.resume.common.Result;
import com.stella.resume.model.dto.ResumeDetailResponse;
import com.stella.resume.model.dto.ResumeListItem;
import com.stella.resume.model.dto.SubmitResponse;
import com.stella.resume.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 简历接口。
 *
 * <p>注意上传接口只做三件事：收文件、调 Service、返回 id。
 * 评分是异步的，所以响应里没有分数——这是「接口快速返回」的关键设计。
 */
@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    /**
     * 上传简历，立即返回 id；评分在后台进行。
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<SubmitResponse> upload(@RequestParam("file") MultipartFile file) {
        return Result.ok(resumeService.submit(file));
    }

    /**
     * 查询结果。前端轮询这个接口：status 变成 SUCCESS / FAILED 就停止。
     */
    @GetMapping("/{id}")
    public Result<ResumeDetailResponse> detail(@PathVariable Long id) {
        return Result.ok(resumeService.get(id));
    }

    @GetMapping
    public Result<List<ResumeListItem>> list() {
        return Result.ok(resumeService.list());
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resumeService.delete(id);
        return Result.ok(null);
    }

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("UP");
    }
}
