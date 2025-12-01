package com.storyplatform.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import java.util.Date;

/**
 * 儿童故事实体类
 */
@Data
@TableName("story")
public class Story {
    /**
     * 故事ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 故事标题
     */
    private String title;

    /**
     * 故事内容
     */
    private String content;

    /**
     * 故事摘要
     */
    private String summary;

    /**
     * 创建时间
     */
    private Date createdTime;
    
    /**
     * 封面图片路径
     */
    private String coverImage;
    
    /**
     * 音频文件路径
     */
    private String audioUrl;
    
    /**
     * 用户ID（外键）
     */
    @TableField("user_id")
    private Long userId;
}
