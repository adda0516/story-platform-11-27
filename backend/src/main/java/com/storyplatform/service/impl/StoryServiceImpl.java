package com.storyplatform.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.storyplatform.entity.Story;
import com.storyplatform.mapper.StoryMapper;
import com.storyplatform.service.StoryService;
import com.storyplatform.service.TtsService;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 故事服务实现类
 */
@Service
public class StoryServiceImpl extends ServiceImpl<StoryMapper, Story> implements StoryService {

    // 请求超时配置（单位：毫秒）
    private static final int REQUEST_TIMEOUT = 30000;
    private static final int CONNECT_TIMEOUT = 10000;

    // Jackson JSON处理
    private final ObjectMapper objectMapper = new ObjectMapper();

    // HttpClient连接池（复用连接，提升性能）
    private final CloseableHttpClient httpClient;

    @Autowired
    private StoryMapper storyMapper;

    @Autowired
    private TtsService ttsService;

    // 从配置文件注入API密钥（推荐方式）
    @Value("${ai-api.deepseek.key:sk-480337bee91049f097ba4f45d6d90ef8}")
    private String deepseekApiKey;

    @Value("${ai-api.tongyi.key:sk-5c38287309d649bda178c25aa7ce3bf8}")
    private String tongyiApiKey;

    // 图片存储基础路径（从配置文件注入，提高灵活性）
    @Value("${story.image.storage-path:${user.dir}/src/main/resources/static/images}")
    private String imageBasePath;

    // 初始化HttpClient连接池
    public StoryServiceImpl() {
        PoolingHttpClientConnectionManager connManager = new PoolingHttpClientConnectionManager();
        connManager.setMaxTotal(50); // 最大连接数
        connManager.setDefaultMaxPerRoute(10); // 每个路由最大连接数

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(CONNECT_TIMEOUT)
                .setSocketTimeout(REQUEST_TIMEOUT)
                .setConnectionRequestTimeout(REQUEST_TIMEOUT)
                .build();

        this.httpClient = HttpClients.custom()
                .setConnectionManager(connManager)
                .setDefaultRequestConfig(requestConfig)
                .build();
    }

    /**
     * 根据关键词生成故事
     * @param keywords 关键词
     * @param userId 用户ID
     * @return 生成的故事
     */
    @Override
    public Story generateStory(String keywords, Long userId) {
        try {
            // 调用AI生成故事内容
            String storyContent = callAIGenerateStory(keywords);

            // 构建故事对象
            Story story = new Story();
            story.setTitle(generateTitle(keywords));
            story.setContent(storyContent);
            story.setSummary(generateSummary(storyContent));
            story.setCreatedTime(new Date());
            story.setUserId(userId);

            // 保存故事到数据库
            storyMapper.insert(story);

            // 生成封面图片（异常不影响故事生成）
            try {
                String imagePath = generateCoverImage(story, keywords);
                story.setCoverImage(imagePath);
                storyMapper.updateById(story);
            } catch (Exception e) {
                logError("生成封面图片失败", e);
            }

            // 生成语音合成（异常不影响故事生成）
            try {
                String audioPath = generateAudio(story, storyContent);
                story.setAudioUrl(audioPath);
                storyMapper.updateById(story);
            } catch (Exception e) {
                logError("生成语音合成失败", e);
            }

            return story;
        } catch (Exception e) {
            throw new RuntimeException("生成故事失败：" + e.getMessage(), e);
        }
    }

    /**
     * 获取所有故事列表
     * @return 故事列表
     */
    @Override
    public List<Story> getAllStories() {
        return storyMapper.selectList(null);
    }
    
    /**
     * 根据用户ID获取故事列表
     * @param userId 用户ID
     * @return 故事列表
     */
    @Override
    public List<Story> getStoriesByUserId(Long userId) {
        return storyMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Story>().eq("user_id", userId));
    }
    
    /**
     * 删除故事
     * @param storyId 故事ID
     * @param userId 用户ID
     * @return 是否删除成功
     */
    @Override
    public boolean deleteStory(Long storyId, Long userId) {
        try {
            // 获取故事
            Story story = storyMapper.selectById(storyId);
            if (story == null) {
                logError("故事不存在，ID: {}", storyId);
                return false;
            }
            
            // 验证权限
            if (!story.getUserId().equals(userId)) {
                logError("无权限删除故事，故事ID: {}, 用户ID: {}, 故事所属用户ID: {}", storyId, userId, story.getUserId());
                return false;
            }
            
            // 删除音频文件（如果存在）
            if (story.getAudioUrl() != null && !story.getAudioUrl().isEmpty()) {
                try {
                    ttsService.deleteAudio(story.getAudioUrl());
                } catch (Exception e) {
                    logError("删除音频文件失败: {}, 错误: {}", story.getAudioUrl(), e.getMessage(), e);
                    // 音频删除失败不影响故事删除
                }
            }
            
            // 删除封面图片文件（如果存在）
            if (story.getCoverImage() != null && !story.getCoverImage().isEmpty()) {
                try {
                    File coverImageFile = new File(imageBasePath, story.getCoverImage().replace("/images/", ""));
                    if (coverImageFile.exists()) {
                        if (coverImageFile.delete()) {
                            logInfo("成功删除封面图片: {}", coverImageFile.getPath());
                        } else {
                            logError("删除封面图片失败: {}", coverImageFile.getPath());
                        }
                    }
                } catch (Exception e) {
                    logError("删除封面图片异常: {}", e.getMessage(), e);
                    // 图片删除失败不影响故事删除
                }
            }
            
            // 删除数据库记录
            int result = storyMapper.deleteById(storyId);
            if (result > 0) {
                logInfo("成功删除故事，ID: {}", storyId);
                return true;
            } else {
                logError("删除故事记录失败，ID: {}", storyId);
                return false;
            }
        } catch (Exception e) {
            logError("删除故事异常: {}", e.getMessage(), e);
            throw new RuntimeException("删除故事失败: " + e.getMessage(), e);
        }
    }

    /**
     * 调用DeepSeek API生成故事内容，失败则回退到模拟实现
     * @param keywords 关键词
     * @return 故事内容
     * @throws Exception 异常信息
     */
    private String callAIGenerateStory(String keywords) throws Exception {
        String apiUrl = "https://api.deepseek.com/chat/completions";

        try {
            HttpPost httpPost = new HttpPost(apiUrl);
            // 设置请求头
            httpPost.setHeader("Content-Type", "application/json");
            httpPost.setHeader("Authorization", "Bearer " + deepseekApiKey);

            // 构建安全的请求体（避免JSON注入）
            String prompt = String.format("请根据关键词 '%s' 生成一个适合儿童阅读的童话故事，故事要生动有趣，充满想象力，并且要有积极的教育意义。故事长度适中，适合儿童阅读。",
                    escapeJson(keywords));

            // 使用ObjectMapper构建JSON，避免手动拼接的格式错误
            String requestBody = objectMapper.writeValueAsString(new Object() {
                public String model = "deepseek-chat";
                public Object[] messages = new Object[]{
                        new Object() {
                            public String role = "system";
                            public String content = "你是一位专业的儿童文学作家，擅长创作生动有趣的童话故事。";
                        },
                        new Object() {
                            public String role = "user";
                            public String content = prompt;
                        }
                };
                public double temperature = 0.7;
                public int max_tokens = 1000;
            });

            httpPost.setEntity(new StringEntity(requestBody, "UTF-8"));

            // 执行请求
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                int statusCode = response.getStatusLine().getStatusCode();
                String responseContent = EntityUtils.toString(response.getEntity(), "UTF-8");

                if (statusCode == 200) {
                    JsonNode rootNode = objectMapper.readTree(responseContent);
                    return rootNode.path("choices")
                            .get(0)
                            .path("message")
                            .path("content")
                            .asText();
                } else {
                    logError("DeepSeek API调用失败: " + statusCode + " - " + responseContent);
                    return generateMockStory(keywords);
                }
            }
        } catch (Exception e) {
            logError("DeepSeek API调用异常", e);
            return generateMockStory(keywords);
        }
    }

    /**
     * 生成模拟故事内容（降级方案）
     * @param keywords 关键词
     * @return 模拟故事
     */
    private String generateMockStory(String keywords) {
        String[] sampleStories = {
                "从前，有一个名叫小明的小男孩，他非常喜欢冒险。有一天，他在森林里发现了一只受伤的小鸟。小明小心地把小鸟带回家，给它包扎伤口，每天喂它食物和水。在小明的悉心照料下，小鸟的伤很快好了。小鸟非常感激小明，决定带他去一个神奇的地方。\n\n小鸟带着小明飞过了高山和大海，来到了一个美丽的仙境。这里有会说话的动物，有发光的花朵，还有一座水晶宫殿。在宫殿里，小明遇到了仙境的女王，她感谢小明对小鸟的善良，送给了他一个神奇的礼物——能够听懂动物说话的能力。\n\n从此，小明和森林里的动物们成为了好朋友，他们一起玩耍，一起冒险，过上了快乐的生活。",
                "在一个遥远的星球上，住着一个名叫小星星的小外星人。小星星非常好奇地球是什么样子的，于是他决定乘坐宇宙飞船去地球探险。\n\n经过漫长的旅行，小星星终于到达了地球。他降落在一片美丽的森林里，这里的一切都让他感到新奇。他看到了高大的树木，听到了鸟儿的歌声，闻到了花朵的香气。\n\n在森林里，小星星遇到了一个名叫小红的小女孩。小红看到小星星，并没有感到害怕，反而友好地和他打招呼。小星星告诉小红他来自外星球，小红非常惊讶，热情地邀请小星星去自己家做客。\n\n在小红家，小星星品尝了地球上的美食，玩了有趣的游戏，还学到了很多地球上的知识。小星星和小红成为了好朋友，他们一起度过了美好的时光。\n\n时间过得很快，小星星不得不返回自己的星球了。他和小红约定，以后一定会再来看她。小星星乘坐宇宙飞船离开了地球，但他永远不会忘记在地球上的美好经历和他的好朋友小红。",
                "冬天到了，雪花纷纷扬扬地飘落下来，大地披上了一层厚厚的白毯子。小动物们都躲在自己的家里取暖，只有小松鼠还在外面忙碌着寻找食物。\n\n小松鼠找啊找，终于找到了一颗大大的松果。他高兴地捧着松果往家跑，却不小心滑倒了，松果滚进了一个树洞里。小松鼠怎么也够不到树洞里的松果，急得直哭。\n\n这时，路过的小熊听到了小松鼠的哭声，连忙跑过来帮忙。小熊把手伸进树洞里，可是树洞太小了，他的手伸不进去。\n\n就在他们一筹莫展的时候，小兔子也来了。小兔子想了个好办法，她拿来一根长长的树枝，小心翼翼地把松果从树洞里拨了出来。\n\n小松鼠终于找回了自己的松果，他感激地对小熊和小兔子说：'谢谢你们！'小熊和小兔子微笑着说：'不用谢，我们是好朋友，就应该互相帮助。'\n\n三个好朋友一起回到了小松鼠的家，他们围坐在温暖的火炉旁，分享着松果，谈论着冬天的故事。这个冬天，因为有了朋友的帮助，变得格外温暖。"
        };

        int index = Math.abs(keywords.hashCode()) % sampleStories.length;
        return sampleStories[index];
    }

    /**
     * 生成故事封面图片
     * @param story 故事对象
     * @param keywords 关键词
     * @return 图片相对路径
     */
    private String generateCoverImage(Story story, String keywords) {
        Long storyId = story.getId();
        logInfo("=== 开始生成故事封面图片 (ID: {}) ===", storyId);
        logInfo("输入关键词: {}", keywords);
        
        try {
            // 从故事内容中提取关键元素，确保图片与故事相关
            String storyContent = story.getContent();
            logInfo("故事内容预览: {}", storyContent.length() > 100 ? storyContent.substring(0, 100) + "..." : storyContent);
            
            logInfo("[步骤1] 开始生成图片提示词");
            String imagePrompt = generateImagePrompt(keywords, storyContent);
            logInfo("[步骤1完成] 生成的图片提示词：{}", imagePrompt);

            // 调用通义千问API生成图片（使用同步接口）
            logInfo("[步骤2] 调用通义千问同步API生成图片");
            String imageUrl = generateImageWithSyncApi(imagePrompt);
            logInfo("[步骤2完成] 图片生成成功，URL：{}", imageUrl);

            // 下载并保存图片
            logInfo("[步骤3] 开始下载并保存图片");
            String imagePath = downloadAndSaveImage(imageUrl, storyId);
            logInfo("[步骤3完成] 图片保存成功，相对路径: {}", imagePath);
            
            logInfo("=== 故事封面图片生成成功 (ID: {}) ===", storyId);
            return imagePath;
        } catch (Exception e) {
            logError("生成封面图片失败: {}", e.getMessage(), e);
            
            // 降级方案：使用Picsum Photos生成随机图片
            try {
                logInfo("[降级方案] 开始使用Picsum随机图片");
                String fallbackPath = downloadFallbackImage(storyId);
                logInfo("[降级方案完成] 随机图片保存成功，相对路径: {}", fallbackPath);
                return fallbackPath;
            } catch (Exception fallbackE) {
                logError("降级方案也失败: {}", fallbackE.getMessage(), fallbackE);
                
                // 最终降级方案：使用默认图片路径（不依赖网络）
                logInfo("[最终降级方案] 使用默认图片");
                return "/images/default_cover.png";
            }
        }
    }
    
    /**
     * 从故事内容和关键词中生成更相关的图片提示词
     * @param keywords 原始关键词
     * @param storyContent 故事内容
     * @return 增强的图片提示词
     */
    private String generateImagePrompt(String keywords, String storyContent) {
        logInfo("开始生成图片提示词，输入关键词: '{}'", keywords);
        
        // 从故事内容中提取关键元素
        List<String> storyElements = extractStoryElements(storyContent);
        logInfo("从故事中提取的关键元素数量: {}", storyElements.size());
        
        // 将原始关键词拆分为列表
        logInfo("将关键词按逗号分割并清理");
        List<String> keywordList = Arrays.asList(keywords.split("[,，]")).stream()
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .collect(Collectors.toList());
        logInfo("清理后的关键词列表 ({}个): {}", keywordList.size(), keywordList);
        
        // 合并元素，确保不重复
        Set<String> allElements = new HashSet<>();
        allElements.addAll(keywordList);
        allElements.addAll(storyElements);
        logInfo("合并后的唯一元素数量: {}", allElements.size());
        
        // 将所有元素转换为字符串
        String elementsStr = String.join(", ", allElements);
        logInfo("元素字符串: '{}'", elementsStr);
        
        // 构建更详细的提示词，强调与故事内容的关联性
        String detailedPrompt = String.format("儿童故事封面图：%s。请创建一个充满想象力的童话场景，包含故事中的主要元素。风格应该是卡通、梦幻、色彩丰富、温馨治愈的插画风格，适合儿童阅读。高质量，清晰，彩色，构图完整，有故事性。", 
                elementsStr);
        
        logInfo("图片提示词生成完成，总长度: {} 字符", detailedPrompt.length());
        logInfo("生成的详细图片提示词：{}", detailedPrompt);
        return detailedPrompt;
    }
    
    /**
     * 从故事内容中提取关键元素（角色、场景、物品等）
     * @param storyContent 故事内容
     * @return 提取的关键元素列表
     */
    private List<String> extractStoryElements(String storyContent) {
        List<String> elements = new ArrayList<>();
        logInfo("使用正则表达式提取关键元素: 匹配2-4个中文字符后跟'是'、'在'或'有'");
        
        // 简单的元素提取逻辑，可以根据需要扩展
        // 1. 提取句子中的名词短语
        // 这里使用简单的正则表达式来提取可能的角色和场景
        Pattern pattern = Pattern.compile("([\u4e00-\u9fa5]{2,4})(?:是|在|有)");
        Matcher matcher = pattern.matcher(storyContent);
        
        while (matcher.find()) {
            String element = matcher.group(1).trim();
            logInfo("匹配到元素: '{}', 是否通用词: {}", element, isCommonWord(element));
            if (!isCommonWord(element) && !elements.contains(element)) {
                elements.add(element);
                logInfo("添加到关键元素列表: '{}'", element);
                // 限制最多提取5个元素
                if (elements.size() >= 5) {
                    logInfo("已达到最大提取元素数量(5)，停止提取");
                    break;
                }
            }
        }
        
        // 2. 如果没有提取到足够的元素，从内容中提取前几个名词
        if (elements.isEmpty()) {
            logInfo("第一次提取未找到元素，使用备用方法按句子提取");
            // 简单地按句子分割，提取每个句子的前几个词
            String[] sentences = storyContent.split("[。！？]");
            logInfo("故事内容分割为 {} 个句子", sentences.length);
            
            for (String sentence : sentences) {
                if (sentence.length() > 5) {
                    // 提取句子中的第一个名词性短语
                    String[] words = sentence.split("\\s*");
                    logInfo("句子分割为 {} 个词: {}", words.length, Arrays.toString(words));
                    
                    for (String word : words) {
                        if (word.length() >= 2 && !isCommonWord(word) && !elements.contains(word)) {
                            elements.add(word);
                            logInfo("从句子中提取并添加: '{}'", word);
                            if (elements.size() >= 3) {
                                logInfo("备用提取已达到最大元素数量(3)，停止提取");
                                break;
                            }
                        }
                    }
                }
                if (elements.size() >= 3) {
                    break;
                }
            }
        }
        
        List<String> finalElements = elements.size() > 5 ? elements.subList(0, 5) : elements;
        logInfo("最终提取的关键元素列表 (共{}个): {}", finalElements.size(), finalElements);
        return finalElements;
    }
    
    /**
     * 判断是否为常见词（过滤掉不需要的通用词汇）
     * @param word 待判断的词
     * @return 是否为常见词
     */
    private boolean isCommonWord(String word) {
        Set<String> commonWords = new HashSet<>(Arrays.asList(
            "我们", "他们", "她们", "它们", "这里", "那里", "这时", "那时", 
            "今天", "明天", "昨天", "但是", "所以", "因为", "然后", "现在",
            "一个", "这个", "那个", "这些", "那些", "没有", "可以", "能够",
            "就是", "不是", "还是", "已经", "自己", "有人", "所有", "什么"
        ));
        return commonWords.contains(word);
    }

    /**
     * 使用通义千问同步API生成图片
     * @param prompt 图片提示词
     * @return 图片URL
     * @throws Exception 异常信息
     */
    private String generateImageWithSyncApi(String prompt) throws Exception {
        // 通义千问同步文生图官方接口 - 使用文生图专用模型
        String syncApiUrl = "https://dashscope.aliyuncs.com/api/v1/services/aigc/image-generation/generation";
        logInfo("=== 开始调用通义千问图片生成API ===");
        logInfo("API URL: {}", syncApiUrl);
        logInfo("提示词长度: {} 字符", prompt.length());

        HttpPost httpPost = new HttpPost(syncApiUrl);
        httpPost.setHeader("Authorization", "Bearer " + tongyiApiKey);
        httpPost.setHeader("Content-Type", "application/json");
        httpPost.setHeader("Accept", "application/json");
        logInfo("HTTP请求头设置完成");

        // 使用传入的详细提示词，不再需要额外格式化
        String storyPrompt = escapeJson(prompt);
        String negativePrompt = "模糊，低质量，文字，水印，签名，暴力，恐怖，写实风格，成人内容，血腥，裸露，政治元素";
        logInfo("构建提示词完成，prompt长度：{} 字符", storyPrompt.length());
        logInfo("负面提示词：{}", negativePrompt);

        // 使用正确的文生图模型和请求格式
        logInfo("使用模型: wanx-v1 (通义万象文生图模型)");
        String requestBody = objectMapper.writeValueAsString(new Object() {
            public String model = "wanx-v1"; // 通义万象文生图模型
            public Object input = new Object() {
                public String prompt = storyPrompt;
                public String negative_prompt = negativePrompt;
            };
            public Object parameters = new Object() {
                public String size = "1024x1024";
                public double n = 1;
                public double steps = 50;
                public double cfg_scale = 7.5;
                public String sampler = "dpmpp_sde_k";
            };
        });
        logInfo("请求体JSON序列化完成，长度: {} 字符", requestBody.length());
        logInfo("请求体内容: {}", requestBody);

        httpPost.setEntity(new StringEntity(requestBody, "UTF-8"));
        logInfo("HTTP请求体设置完成，准备发送请求...");

        try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
            logInfo("收到API响应");
            int statusCode = response.getStatusLine().getStatusCode();
            logInfo("API返回状态码：{}", statusCode);
            
            String responseJson = EntityUtils.toString(response.getEntity(), "UTF-8");
            logInfo("API返回响应长度: {} 字符", responseJson.length());
            logInfo("API返回响应内容：{}", responseJson);
            
            JsonNode rootNode = objectMapper.readTree(responseJson);
            logInfo("响应JSON解析完成");

            // 检查API响应结构
            if (statusCode == 200 && rootNode.has("output") && rootNode.get("output").has("results")) {
                logInfo("响应包含output.results字段");
                JsonNode results = rootNode.get("output").get("results");
                logInfo("results数组大小: {}", results.size());
                
                if (results.size() > 0) {
                    String imageUrl = results.get(0).path("url").asText();
                    logInfo("成功获取图片URL：{}", imageUrl);
                    logInfo("=== 通义千问图片生成API调用成功 ===");
                    return imageUrl;
                }
                String errorMsg = "API返回成功但未包含图片URL：" + responseJson;
                logError(errorMsg);
                throw new Exception(errorMsg);
            } else {
                // 处理不同的错误响应格式
                String errorMessage = rootNode.path("message").asText();
                if (errorMessage.isEmpty()) {
                    errorMessage = rootNode.path("error").path("message").asText();
                }
                if (errorMessage.isEmpty()) {
                    errorMessage = "未知错误：" + responseJson;
                }
                String fullErrorMsg = "图片生成失败，状态码：" + statusCode + ", 错误信息：" + errorMessage + ", 响应：" + responseJson;
                logError(fullErrorMsg);
                throw new Exception(fullErrorMsg);
            }
        } catch (Exception e) {
            logError("通义千问API调用异常: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 下载并保存图片（通用方法）
     * @param imageUrl 图片URL
     * @param storyId 故事ID
     * @return 图片相对路径
     * @throws Exception 异常信息
     */
    private String downloadAndSaveImage(String imageUrl, Long storyId) throws Exception {
        // 创建存储目录（跨平台兼容）
        File dir = new File(imageBasePath);
        if (!dir.exists()) {
            if (!dir.mkdirs()) {
                throw new Exception("创建图片目录失败：" + imageBasePath);
            }
        }

        // 生成唯一文件名（避免重复）
        String fileName = "story_" + storyId + "_" + UUID.randomUUID().toString().substring(0, 8) + ".png";
        // 跨平台路径拼接
        File imageFile = Paths.get(imageBasePath, fileName).toFile();
        String relativePath = "/images/" + fileName; // 数据库存储的相对路径

        // 下载图片（设置超时）
        URL url = new URL(imageUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(CONNECT_TIMEOUT);
        conn.setReadTimeout(REQUEST_TIMEOUT);
        conn.setRequestMethod("GET");

        try (InputStream in = conn.getInputStream();
             FileOutputStream out = new FileOutputStream(imageFile)) {

            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        } finally {
            conn.disconnect();
        }

        logInfo("图片保存成功：{}", imageFile.getAbsolutePath());
        return relativePath;
    }

    /**
     * 降级方案：下载Picsum随机图片
     * @param storyId 故事ID
     * @return 图片相对路径
     * @throws Exception 异常信息
     */
    private String downloadFallbackImage(Long storyId) throws Exception {
        String picsumUrl = "https://picsum.photos/seed/" + storyId + "/1024/1024";
        logInfo("使用降级方案，下载Picsum图片：{}", picsumUrl);
        return downloadAndSaveImage(picsumUrl, storyId);
    }

    /**
     * 生成故事标题
     * @param keywords 关键词
     * @return 标题
     */
    private String generateTitle(String keywords) {
        // 如果关键词包含逗号，尝试提取核心元素创建更精炼的标题
        if (keywords.contains(",")) {
            String[] keywordArray = keywords.split("[,，]");
            List<String> validKeywords = new ArrayList<>();
            
            // 过滤掉可能的辅助词（如"妈妈"、"爸爸"、"小朋友"等），保留核心元素
            String[] auxiliaryWords = {"妈妈", "爸爸", "小朋友", "孩子", "小男孩", "小女孩", "我", "我们", "他", "她", "他们", "神秘", "神奇", "美丽", "可爱"};
            List<String> auxiliaryWordsList = Arrays.asList(auxiliaryWords);
            
            // 收集所有非辅助词的关键词
            for (String keyword : keywordArray) {
                String trimmedKeyword = keyword.trim();
                if (!trimmedKeyword.isEmpty() && !auxiliaryWordsList.contains(trimmedKeyword)) {
                    validKeywords.add(trimmedKeyword);
                }
            }
            
            // 如果过滤后没有关键词，使用所有原始关键词
            if (validKeywords.isEmpty()) {
                for (String keyword : keywordArray) {
                    String trimmedKeyword = keyword.trim();
                    if (!trimmedKeyword.isEmpty()) {
                        validKeywords.add(trimmedKeyword);
                    }
                }
            }
            
            // 如果有足够的关键词，尝试创建更精炼的标题
            if (validKeywords.size() >= 2) {
                // 位置关系模板，用于创建更有故事性的标题
                String[] positionalTemplates = {
                    "%s上的%s",
                    "%s中的%s",
                    "%s与%s",
                    "%s和%s",
                    "%s的%s",
                    "%s之%s"
                };
                
                // 随机选择一个位置关系模板
                int templateIndex = (int) (Math.random() * positionalTemplates.length);
                String template = positionalTemplates[templateIndex];
                
                // 使用前两个核心关键词创建标题
                String keyword1 = validKeywords.get(0);
                String keyword2 = validKeywords.get(1);
                
                // 80%的概率使用精炼标题，20%的概率使用传统模板标题（保持多样性）
                if (Math.random() > 0.2) {
                    return String.format(template, keyword1, keyword2);
                }
            }
        }
        
        // 如果不符合精炼标题条件，使用传统的模板标题
        String[] titleTemplates = {
            "%s的奇幻之旅",
            "%s的冒险故事",
            "%s的精彩传说",
            "%s的神秘历程",
            "%s的奇妙世界",
            "%s的魔法故事",
            "%s的梦幻冒险",
            "%s的精彩旅程",
            "%s的神奇经历",
            "%s的非凡冒险"
        };
        
        // 随机选择一个标题模板
        int randomIndex = (int) (Math.random() * titleTemplates.length);
        String template = titleTemplates[randomIndex];
        
        // 默认使用所有关键词
        return String.format(template, keywords);
    }

    /**
     * 生成故事摘要
     * @param content 故事内容
     * @return 摘要
     */
    private String generateSummary(String content) {
        if (content == null || content.isEmpty()) {
            return "暂无摘要";
        }
        return content.length() <= 100 ? content : content.substring(0, 100) + "...";
    }

    /**
     * 转义JSON特殊字符（避免拼接JSON时格式错误）
     * @param str 原始字符串
     * @return 转义后的字符串
     */
    private String escapeJson(String str) {
        if (str == null) {
            return "";
        }
        return str.replace("\"", "\\\"")
                .replace("\\", "\\\\")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    /**
     * 日志打印（简化版，生产环境建议使用SLF4J）
     * @param message 消息
     * @param args 参数
     */
    private void logInfo(String message, Object... args) {
        System.out.printf("[INFO] " + message + "%n", args);
    }

    /**
     * 错误日志打印
     * @param message 消息
     * @param e 异常
     */
    private void logError(String message, Exception e) {
        System.err.println("[ERROR] " + message);
        e.printStackTrace();
    }

    /**
     * 错误日志打印（支持可变参数）
     * @param message 消息模板
     * @param args 参数列表
     */
    private void logError(String message, Object... args) {
        String formattedMessage = String.format(message, args);
        System.err.println("[ERROR] " + formattedMessage);
    }

    /**
     * 错误日志打印（支持可变参数和异常）
     * @param message 消息模板
     * @param arg1 第一个参数
     * @param e 异常
     */
    private void logError(String message, Object arg1, Exception e) {
        String formattedMessage = String.format(message, arg1);
        System.err.println("[ERROR] " + formattedMessage);
        e.printStackTrace();
    }

    /**
     * 生成故事音频
     * @param story 故事对象
     * @param content 故事内容
     * @return 音频文件路径
     */
    private String generateAudio(Story story, String content) {
        logInfo("开始生成故事音频，故事ID：{}", story.getId());

        try {
            // 调用TTS服务合成语音
            String audioUrl = ttsService.synthesizeSpeech(content, story.getId().toString());
            if (audioUrl != null) {
                logInfo("音频合成成功，故事ID：{}，音频路径：{}", story.getId(), audioUrl);
                return audioUrl;
            } else {
                logError("音频合成失败，故事ID：{}", story.getId());
                return null;
            }
        } catch (Exception e) {
            logError("音频合成过程异常，故事ID：{}", story.getId(), e);
            return null;
        }
    }


}