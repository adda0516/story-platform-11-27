package com.storyplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.storyplatform.entity.Story;

/**
 * 故事Mapper接口
 */
public interface StoryMapper extends BaseMapper<Story> {
    // 继承BaseMapper，已经包含了常用的CRUD方法
}