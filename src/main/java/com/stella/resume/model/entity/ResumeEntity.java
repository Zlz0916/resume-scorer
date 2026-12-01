package com.stella.resume.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 简历实体，对应表 t_resume。
 *
 * <p>status 用字符串而不是枚举：数据库里直接能看懂，
 * 也避免了枚举与数据库映射的额外配置（这个项目不需要那么重）。
 */
@Data
@TableName("t_resume")
public class ResumeEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String fileName;

    private String fileType;

    /** 解析出来的纯文本；生产环境应存 OSS，这里为了演示直接入库 */
    private String contentText;

    /** PENDING / ANALYZING / SUCCESS / FAILED */
    private String status;

    private Integer score;

    private String dimensionsJson;

    private String suggestionsJson;

    private String summary;

    private String errorMsg;

    private Integer retryCount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
