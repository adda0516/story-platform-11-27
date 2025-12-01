package com.storyplatform.controller;

import com.storyplatform.common.ResponseResult;
import com.storyplatform.entity.Story;
import com.storyplatform.service.StoryService;
import com.storyplatform.service.TtsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

/**
 * 故事控制器
 */
@RestController
@RequestMapping("/api/stories")
public class StoryController {
    
    @Autowired
    private StoryService storyService;

    @Autowired
    private TtsService ttsService;
    
    /**
     * 根据关键词生成故事
     * @param request 请求对象，包含keywords字段
     * @param request HTTP请求，用于获取用户信息
     * @return 生成的故事
     */
    @PostMapping("/generate")
    public ResponseResult<Story> generateStory(@RequestBody GenerateStoryRequest request, javax.servlet.http.HttpServletRequest httpRequest) {
        if (request.getKeywords() == null || request.getKeywords().trim().isEmpty()) {
            return ResponseResult.error(400, "关键词不能为空");
        }
        
        // 从请求中获取用户ID
        Long userId = (Long) httpRequest.getAttribute("userId");
        
        Story story = storyService.generateStory(request.getKeywords(), userId);
        return ResponseResult.success(story);
    }
    
    /**
     * 生成故事请求对象
     */
    static class GenerateStoryRequest {
        private String keywords;
        
        public String getKeywords() {
            return keywords;
        }
        
        public void setKeywords(String keywords) {
            this.keywords = keywords;
        }
    }
    
    /**
     * 获取故事列表
     * @return 故事列表
     */
    @GetMapping
    public ResponseResult<List<Story>> getStories() {
        List<Story> stories = storyService.getAllStories();
        return ResponseResult.success(stories);
    }
    
    /**
     * 获取当前用户的故事列表
     * @param request HTTP请求，用于获取用户信息
     * @return 当前用户的故事列表
     */
    @GetMapping("/user")
    public ResponseResult<List<Story>> getUserStories(javax.servlet.http.HttpServletRequest request) {
        // 从请求中获取用户ID
        Long userId = (Long) request.getAttribute("userId");
        
        List<Story> stories = storyService.getStoriesByUserId(userId);
        return ResponseResult.success(stories);
    }

    /**
     * 重新生成故事音频
     * @param storyId 故事ID
     * @return 响应结果
     */
    @PostMapping("/{storyId}/audio/generate")
    public ResponseResult<Story> regenerateAudio(@PathVariable Long storyId) {
        try {
            // 获取故事
            Story story = storyService.getById(storyId);
            if (story == null) {
                return ResponseResult.error(404, "故事不存在");
            }

            // 调用服务层重新生成音频
            String audioUrl = ttsService.synthesizeSpeech(story.getContent(), storyId.toString());
            if (audioUrl != null) {
                // 更新故事的音频路径
                story.setAudioUrl(audioUrl);
                storyService.updateById(story);
                return ResponseResult.success(story);
            } else {
                return ResponseResult.error(500, "音频生成失败");
            }
        } catch (Exception e) {
            return ResponseResult.error(500, "音频生成过程异常：" + e.getMessage());
        }
    }
    
    /**
     * 删除故事
     * @param storyId 故事ID
     * @param request HTTP请求，用于获取用户信息
     * @return 响应结果
     */
    @DeleteMapping("/{storyId}")
    public ResponseResult<Void> deleteStory(@PathVariable Long storyId, javax.servlet.http.HttpServletRequest request) {
        try {
            // 从请求中获取用户ID
            Long userId = (Long) request.getAttribute("userId");
            
            // 调用服务层删除故事
            boolean result = storyService.deleteStory(storyId, userId);
            if (result) {
                return ResponseResult.success();
            } else {
                return ResponseResult.error(404, "故事不存在或无权限删除");
            }
        } catch (Exception e) {
            return ResponseResult.error(500, "删除故事失败：" + e.getMessage());
        }
    }
}