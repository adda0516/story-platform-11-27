package com.storyplatform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.storyplatform.entity.Story;

import java.util.List;

/**
 * 故事服务接口
 */
public interface StoryService extends IService<Story> {
    
    /**
     * 根据关键词生成故事
     * @param keywords 关键词
     * @param userId 用户ID
     * @return 生成的故事
     */
    Story generateStory(String keywords, Long userId);
    
    /**
     * 获取所有故事
     * @return 故事列表
     */
    List<Story> getAllStories();
    
    /**
     * 根据用户ID获取故事列表
     * @param userId 用户ID
     * @return 故事列表
     */
    List<Story> getStoriesByUserId(Long userId);
    
    /**
     * 删除故事
     * @param storyId 故事ID
     * @param userId 用户ID
     * @return 是否删除成功
     */
    boolean deleteStory(Long storyId, Long userId);
39| }