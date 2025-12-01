package com.storyplatform.service;

/**
 * 语音合成服务接口
 */
public interface TtsService {

    /**
     * 合成语音
     * @param text 要合成的文本内容
     * @param storyId 故事ID，用于生成音频文件名
     * @return 音频文件的URL路径，如果合成失败则返回null
     */
    String synthesizeSpeech(String text, String storyId);

    /**
     * 删除音频文件
     * @param audioUrl 音频文件的URL路径
     * @return 删除是否成功
     */
    boolean deleteAudio(String audioUrl);
}