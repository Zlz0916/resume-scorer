package com.stella.resume.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.stella.resume.model.entity.ResumeEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 简历 Mapper。继承 BaseMapper 即可，无需手写 SQL。
 */
@Mapper
public interface ResumeMapper extends BaseMapper<ResumeEntity> {
}
