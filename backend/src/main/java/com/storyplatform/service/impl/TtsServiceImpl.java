package com.storyplatform.service.impl;

import com.storyplatform.service.TtsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

@Service
@Slf4j
public class TtsServiceImpl implements TtsService {

    @Value("${story.audio.storage-path}")
    private String audioStoragePath;

    /**
     * 模拟语音合成功能
     *
     * @param text 要合成的文本
     * @param storyId 故事ID
     * @return 音频文件路径
     */
    @Override
    public String synthesizeSpeech(String text, String storyId) {
        try {
            // 1. 创建模拟的音频文件
            String audioPath = createMockAudioFile(storyId);
            
            log.info("语音合成模拟成功，文本长度: {}，故事ID: {}", text.length(), storyId);
            return audioPath;
        } catch (Exception e) {
            log.error("语音合成失败: {}", e.getMessage(), e);
            throw new RuntimeException("语音合成失败: " + e.getMessage());
        }
    }

    /**
     * 创建模拟的音频文件
     *
     * @param storyId 故事ID
     * @return 音频文件路径
     */
    private String createMockAudioFile(String storyId) throws Exception {
        // 确保存储目录存在
        File storageDir = new File(audioStoragePath);
        if (!storageDir.exists()) {
            boolean created = storageDir.mkdirs();
            if (!created) {
                throw new RuntimeException("创建音频存储目录失败: " + audioStoragePath);
            }
        }
        
        // 生成唯一的音频文件名
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String fileName = "story_" + storyId + "_" + timestamp + ".mp3";
        String filePath = audioStoragePath + File.separator + fileName;
        
        // 创建一个包含静音的有效MP3文件
        createValidMockMp3(filePath);
        
        // 返回相对路径（用于数据库存储）- 不需要包含/static/前缀，Spring Boot会自动映射
        String relativePath = "/audio/" + fileName;
        log.info("模拟音频文件创建成功: {}, 相对路径: {}", filePath, relativePath);
        return relativePath;
    }
    
    /**
     * 创建一个包含有效音频数据的MP3文件
     * @param filePath 文件路径
     */
    private void createValidMockMp3(String filePath) throws Exception {
        try (FileOutputStream out = new FileOutputStream(filePath)) {
            // 1. 写入最小的ID3v2标签（标准的2.3版本）
            out.write("ID3".getBytes("UTF-8"));  // ID3标签标识
            out.write(new byte[]{0x03, 0x00});   // 版本2.3.0
            out.write(new byte[]{0x00});         // 标志
            
            // 标签大小（4字节，使用7位编码，总大小为10）
            out.write(new byte[]{0x00, 0x00, 0x00, 0x0A});
            
            // 添加一个标题标签
            out.write("TIT2".getBytes("UTF-8"));
            out.write(new byte[]{0x00, 0x00, 0x00, 0x03}); // 标签大小
            out.write(new byte[]{0x00}); // 编码
            out.write("Story".getBytes("UTF-8")); // 标题内容
            
            // 2. 写入MPEG音频帧
            // 使用更兼容的参数：MPEG-1 Layer 3, 64kbps, 44.1kHz, 单声道
            byte[] frameHeader = {
                (byte)0xFF, (byte)0xFB,  // 同步头 + 版本ID(MPEG-1) + Layer(Layer 3)
                (byte)0x0C,              // 位率64kbps + 采样率44.1kHz + 单声道
                (byte)0x00               // 其他标志位
            };
            
            // 计算帧大小 (144 * bitrate / samplerate + padding)
            // 对于64kbps, 44.1kHz, 无填充: 144 * 64000 / 44100 = 208.66 ≈ 208字节
            int frameSize = 208;
            byte[] frameData = new byte[frameSize];
            
            // 复制帧头到帧数据
            System.arraycopy(frameHeader, 0, frameData, 0, frameHeader.length);
            
            // 填充帧数据 - 使用更简单的静音数据，提高兼容性
            for (int i = frameHeader.length; i < frameSize; i++) {
                frameData[i] = 0; // 静音数据，提高浏览器兼容性
            }
            
            // 写入50个帧，约1.3秒的音频
            for (int i = 0; i < 50; i++) {
                out.write(frameData);
            }
        }
    }

    /**
     * 删除音频文件
     *
     * @param audioUrl 音频文件路径
     * @return 是否删除成功
     */
    @Override
    public boolean deleteAudio(String audioUrl) {
        if (audioUrl == null || audioUrl.isEmpty()) {
            return true;
        }
        
        try {
            // 将相对路径转换为绝对路径
            String fileName = audioUrl.substring(audioUrl.lastIndexOf('/') + 1);
            String filePath = audioStoragePath + File.separator + fileName;
            
            File file = new File(filePath);
            if (file.exists()) {
                boolean deleted = file.delete();
                if (deleted) {
                    log.info("音频文件删除成功: {}", filePath);
                } else {
                    log.warn("音频文件删除失败: {}", filePath);
                }
                return deleted;
            }
            return true;
        } catch (Exception e) {
            log.error("删除音频文件失败: {}", e.getMessage(), e);
            return false;
        }
    }
}