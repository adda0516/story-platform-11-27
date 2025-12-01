<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-content">
        <div class="logo">
          <h1 class="rainbow-text">魔法故事城堡</h1>
        </div>
        <div class="nav-menu">
          <router-link to="/" class="nav-link magic-nav active">首页</router-link>
          <router-link to="/my-stories" class="nav-link magic-nav">我的故事</router-link>
        </div>
        <div class="user-info">
          <el-dropdown>
            <span class="user-dropdown magic-user">
              <el-avatar :size="40" :icon="'User'" class="magic-avatar" />
              <span class="username">{{ userStore.username }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout" class="magic-dropdown-item">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>

    <!-- 主要内容区域 -->
    <el-main class="main-content">

      <!-- 故事生成区域 -->
      <div class="generate-section">
        <div class="magic-card generate-card">
            <div class="generate-header magic-header-content">
              <h2>创造你的魔法故事</h2>
              <p>在魔法卷轴上写下关键词，让神奇的故事发生</p>
            </div>

            <el-form :model="generateForm" :rules="rules" ref="generateFormRef">
              <el-form-item label="" prop="keywords" class="scroll-form-item">
                <!-- 魔法卷轴输入框 -->
                <div class="magic-scroll">
                  <div class="scroll-top"></div>
                  <div class="scroll-middle">
                    <el-input
                      v-model="generateForm.keywords"
                      type="textarea"
                      :rows="4"
                      placeholder="✨ 输入魔法关键词，例如：魔法森林、勇敢的小兔子、友谊 ✨"
                      resize="none"
                      class="scroll-input"
                    />
                  </div>
                  <div class="scroll-bottom"></div>
                </div>
              </el-form-item>

              <el-form-item class="generate-button-container">
                <!-- 发光魔法按钮 -->
                <el-button
                  type="primary"
                  class="magic-button generate-button"
                  :loading="storyStore.generating"
                  @click="handleGenerateStory"
                  :disabled="storyStore.generating"
                >
                  <template v-if="!storyStore.generating">
                    <span class="magic-wand">🪄</span>
                    施展魔法
                  </template>
                  <template v-else>
                    <el-icon class="is-loading magic-loading"><Loading /></el-icon>
                    <span>魔法正在生效...</span>
                  </template>
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>

      <!-- 生成进度提示 -->
      <div v-if="storyStore.generating" class="progress-section">
        <div class="magic-card progress-card">
          <div class="progress-content">
            <div class="magic-loading-container">
              <div class="magic-book"></div>
              <div class="loading-sparkles">
                <div class="sparkle" v-for="n in 8" :key="n"></div>
              </div>
            </div>
            <div class="progress-text">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>魔法正在编织精彩故事，请稍候...</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 故事展示区域 -->
        <div v-if="storyStore.currentStory" class="story-section">
          <!-- 庆祝特效 -->
          <div class="celebration-effects" v-if="showCelebration">
            <div class="confetti" v-for="n in 50" :key="n"></div>
            <div class="sparkles-celebration">
              <div class="sparkle-celebrate" v-for="n in 30" :key="n"></div>
            </div>
          </div>

          <!-- 故事书展示 -->
          <div class="story-book-container">
            <div class="story-book magic-book" @click="togglePage">
              <!-- 故事书封面 -->
              <div class="book-cover" :class="{ 'page-turned': isPageTurned }">
                <div class="book-spine">
                  <span class="book-spine-title">{{ storyStore.currentStory.title }}</span>
                </div>
                <div class="cover-title">{{ storyStore.currentStory.title }}</div>
                <div class="cover-decoration">
                  <span class="book-icon">📖</span>
                </div>
                <div class="page-turn-indicator" v-if="!isPageTurned">
                  <span>点击翻页</span>
                  <div class="page-corner"></div>
                </div>
              </div>

              <!-- 故事书内页 -->
              <div class="book-pages" :class="{ 'page-turned': isPageTurned }">
                <!-- 故事内容 -->
                <div class="story-content">
                  <!-- 故事封面图片 -->
                  <div class="story-cover magic-frame" v-if="storyStore.currentStory.coverImage">
                    <el-image
                      :src="getImageUrl(storyStore.currentStory.coverImage)"
                      fit="cover"
                      class="cover-image"
                      :placeholder="'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'"
                    />
                  </div>

                  <!-- 故事内容 -->
                  <div class="story-text magic-text">
                    <h3 class="story-text-title">神奇故事</h3>
                    <p class="content-paragraph" v-for="(paragraph, index) in storyParagraphs" :key="index">
                      {{ paragraph }}
                    </p>
                  </div>

                  <!-- 故事音频 -->
                  <div class="story-audio magic-audio">
                    <h3 class="audio-title">魔法朗读</h3>
                    <div class="audio-player">
                      <CustomAudioPlayer
                        :story-content="storyStore.currentStory?.content || ''"
                        :audio-url="storyStore.currentStory?.audioUrl || ''"
                      />
                    </div>
                    <el-button
                      type="info"
                      size="small"
                      class="magic-button small-button regenerate-audio-button"
                      :loading="storyStore.loading"
                      @click="handleRegenerateAudio"
                      :disabled="storyStore.loading"
                    >
                      <span class="magic-wand">🔊</span> 重新生成魔法音频
                    </el-button>
                  </div>

                  <!-- 操作按钮 -->
                  <div class="story-actions">
                    <el-button
                      type="primary"
                      size="large"
                      class="magic-button large-button"
                      @click="handleSaveStory"
                      :loading="storyStore.saving"
                      :disabled="storyStore.saving"
                    >
                      <span class="magic-wand">💾</span> 保存到我的故事
                    </el-button>
                    <el-button
                      type="info"
                      size="large"
                      class="magic-button large-button"
                      @click="handleRegenerateStory"
                      :loading="storyStore.loading"
                      :disabled="storyStore.loading"
                    >
                      <span class="magic-wand">✨</span> 重新生成
                    </el-button>
                    <el-button
                      type="success"
                      size="large"
                      class="magic-button large-button"
                      @click="toggleFavorite"
                      :class="{ 'favorited': isFavorited }"
                      :disabled="storyStore.loading"
                    >
                      <span class="magic-wand">{{ isFavorited ? '❤️' : '🤍' }}</span> {{ isFavorited ? '已收藏' : '收藏' }}
                    </el-button>
                    <el-button
                      type="warning"
                      size="large"
                      class="magic-button large-button"
                      @click="handleShare"
                      :disabled="storyStore.loading"
                    >
                      <span class="magic-wand">📤</span> 分享
                    </el-button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

      <!-- 空状态提示 -->
      <el-empty
        v-if="!storyStore.currentStory && !storyStore.generating"
        description="还没有魔法故事"
        :image-size="200"
        class="magic-empty"
      >
        <template #description>
          <p class="magic-empty-text">在魔法卷轴上写下关键词，点击魔法按钮，开始创作你的第一个魔法故事吧！</p>
        </template>
      </el-empty>
    </el-main>

    <!-- 页脚 -->
    <el-footer class="footer magic-footer">
      <p>✨ © 2024 魔法故事城堡 - 让每个孩子都成为小作家 ✨</p>
    </el-footer>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useStoryStore } from '../stores/stories'
import { ElMessage } from 'element-plus'
import CustomAudioPlayer from '../components/CustomAudioPlayer.vue'
import { Loading } from '@element-plus/icons-vue'

// 路由实例
const router = useRouter()

// 状态管理
const userStore = useUserStore()
const storyStore = useStoryStore()

// 表单引用
const generateFormRef = ref(null)

// 庆祝效果
const showCelebration = ref(false)

// 收藏状态
const isFavorited = ref(false)

// 生成故事表单
const generateForm = reactive({
  keywords: ''
})

// 表单验证规则
const rules = {
  keywords: [
    { required: true, message: '请输入魔法关键词', trigger: 'blur' },
    { min: 2, max: 100, message: '魔法关键词长度在 2 到 100 个字符之间', trigger: 'blur' }
  ]
}

// 将故事内容分割为段落
const storyParagraphs = computed(() => {
  if (!storyStore.currentStory?.content) return []
  return storyStore.currentStory.content.split('\n').filter(paragraph => paragraph.trim() !== '')
})

// 格式化日期
const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 翻页控制
const isPageTurned = ref(true)

// 切换翻页状态
const togglePage = () => {
  isPageTurned.value = !isPageTurned.value
}

// 获取图片URL
const getImageUrl = (imagePath) => {
  return `http://localhost:8080${imagePath}`
}

// 生成故事
const handleGenerateStory = async () => {
  if (!generateFormRef.value) return
  await generateFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await storyStore.generateStory(generateForm.keywords)
        // 显示庆祝效果
        showCelebration.value = true
        setTimeout(() => {
          showCelebration.value = false
        }, 3000)
        ElMessage.success({
          message: '✨ 魔法故事生成成功！✨',
          duration: 3000
        })
      } catch (error) {
        ElMessage.error({
          message: storyStore.error || '魔法失效了，请稍后重试',
          duration: 3000
        })
      }
    }
  })
}

// 重新生成音频
const handleRegenerateAudio = async () => {
  if (!storyStore.currentStory) return
  
  try {
    await storyStore.regenerateAudio(storyStore.currentStory.id)
    ElMessage.success({
      message: '🔊 魔法音频重新生成成功！🔊',
      duration: 3000
    })
  } catch (error) {
    ElMessage.error({
      message: storyStore.error || '魔法音频生成失败，请稍后重试',
      duration: 3000
    })
  }
}

// 切换收藏状态
const toggleFavorite = () => {
  isFavorited.value = !isFavorited.value
  ElMessage.success({
    message: isFavorited.value ? '❤️ 故事已加入收藏！' : '🤍 已取消收藏',
    duration: 2000
  })
  // 显示小型庆祝动画
  if (isFavorited.value) {
    showCelebration.value = true
    setTimeout(() => {
      showCelebration.value = false
    }, 2000)
  }
}

// 处理分享
const handleShare = () => {
  // 模拟分享功能
  ElMessage.success({
    message: '📤 分享链接已复制到剪贴板！',
    duration: 2000
  })
  // 显示庆祝动画
  showCelebration.value = true
  setTimeout(() => {
    showCelebration.value = false
  }, 2000)
}

// 保存故事
const handleSaveStory = async () => {
  if (!storyStore.currentStory || storyStore.saving) return
  
  try {
    await storyStore.saveStory()
    ElMessage.success({
      message: '💝 故事已成功保存到我的故事书！💝',
      duration: 3000
    })
    // 显示庆祝动画
    showCelebration.value = true
    setTimeout(() => {
      showCelebration.value = false
    }, 3000)
  } catch (error) {
    ElMessage.error({
      message: storyStore.error || '故事保存失败，请稍后重试',
      duration: 3000
    })
  }
}

// 重新生成故事
const handleRegenerateStory = async () => {
  if (!generateForm.keywords || storyStore.loading) return
  
  // 先翻回封面
  isPageTurned.value = false
  
  try {
    await storyStore.generateStory(generateForm.keywords)
    ElMessage.success({
      message: '✨ 新的魔法故事生成成功！✨',
      duration: 3000
    })
    // 显示庆祝动画
    showCelebration.value = true
    setTimeout(() => {
      showCelebration.value = false
    }, 3000)
  } catch (error) {
    ElMessage.error({
      message: storyStore.error || '魔法故事生成失败，请稍后重试',
      duration: 3000
    })
  }
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/login')
  ElMessage.success({
    message: '✨ 已退出魔法世界 ✨',
    duration: 2000
  })
}

// 初始化认证状态
onMounted(() => {
  userStore.initAuth()
  
  // 随机生成星星位置
  setTimeout(() => {
    const stars = document.querySelectorAll('.star')
    stars.forEach(star => {
      const left = Math.random() * 100
      const top = Math.random() * 100
      const delay = Math.random() * 3
      const duration = 2 + Math.random() * 3
      
      star.style.left = `${left}%`
      star.style.top = `${top}%`
      star.style.animationDelay = `${delay}s`
      star.style.animationDuration = `${duration}s`
    })
  }, 100)
})
</script>

<style scoped>
/* 主容器 */
.home-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: linear-gradient(135deg, #6ECBF5, #8BD3A4);
  font-family: '幼圆', 'Comic Sans MS', cursive;
}

/* 顶部导航栏样式 */
.header {
  background: linear-gradient(135deg, #6ECBF5, #8BD3A4);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  padding: 0;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 80px;
  padding: 0 30px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.logo h1 {
  margin: 0;
  font-size: 28px;
  font-weight: bold;
}

/* 彩虹文字效果 */
.rainbow-text {
  background: linear-gradient(45deg, var(--primary-color), var(--secondary-color), var(--accent-color), var(--primary-color));
  background-size: 400% 400%;
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
  animation: rainbow-shine 3s ease-in-out infinite;
}

@keyframes rainbow-shine {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

.nav-menu {
  display: flex;
  gap: 20px;
  align-items: center;
}

.nav-link {
  color: white;
  text-decoration: none;
  font-weight: 500;
  font-size: 16px;
  padding: 10px 15px;
  border-radius: 20px;
  transition: all 0.3s ease;
  position: relative;
  font-family: '幼圆', 'Comic Sans MS', cursive;
}

.nav-link:hover,
.nav-link.active {
  background-color: var(--accent-color);
  color: #333;
  font-weight: bold;
  box-shadow: 0 3px 10px rgba(255, 209, 102, 0.3);
  transform: translateY(-2px);
}

.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: white;
  padding: 8px 15px;
  border-radius: 30px;
  transition: all 0.3s ease;
}

.magic-user:hover {
  background-color: rgba(255, 255, 255, 0.2);
}

.magic-avatar {
  background-color: var(--accent-color);
  border: 2px solid white;
}

.username {
  margin: 0 10px;
  font-weight: bold;
  font-size: 16px;
}

.magic-dropdown-item {
  font-family: '幼圆', 'Comic Sans MS', cursive;
  transition: all 0.3s ease;
}

.magic-dropdown-item:hover {
  background-color: var(--accent-color);
  color: white;
}



.magic-link {
  color: white;
  text-decoration: none;
  font-weight: 500;
  font-size: 16px;
  padding: 10px 15px;
  border-radius: 20px;
  transition: all 0.3s ease;
  position: relative;
  font-family: '幼圆', 'Comic Sans MS', cursive;
}

.magic-link:hover,
.magic-link.active {
  background-color: var(--accent-color);
  color: #333;
  font-weight: bold;
  box-shadow: 0 3px 10px rgba(255, 209, 102, 0.3);
  transform: translateY(-2px);
}

/* 魔法用户信息 */
.magic-user {
  position: relative;
}

.magic-avatar {
  border: 3px solid var(--accent-color);
  box-shadow: 0 0 10px rgba(255, 209, 102, 0.5);
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  color: white;
  font-weight: 500;
  padding: 5px 10px;
  border-radius: 20px;
  transition: all 0.3s ease;
}

.user-dropdown:hover {
  background-color: rgba(255, 255, 255, 0.2);
}

.username {
  font-size: 16px;
}

.magic-dropdown-menu {
  border: 2px solid var(--accent-color);
  border-radius: 15px;
  background: linear-gradient(135deg, #ffffff, var(--light-yellow));
  box-shadow: 0 6px 20px rgba(255, 209, 102, 0.2);
}

.magic-dropdown-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.magic-dropdown-item:hover {
  background-color: rgba(255, 209, 102, 0.3);
}

.magic-wand {
  font-size: 18px;
}

/* 主要内容区域 */
.main-content {
  flex: 1;
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  position: relative;
}

/* 魔法卡片 */
.magic-card {
  background: white;
  border-radius: 20px;
  border: 2px solid var(--accent-color);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  padding: 20px;
}

.magic-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.15);
}

/* 故事生成区域 */
.generate-section {
  margin-bottom: 40px;
}

.generate-card {
  padding: 30px;
}

.magic-header-content {
  text-align: center;
  margin-bottom: 30px;
}

.magic-header-content h2 {
  margin: 0 0 10px;
  color: var(--primary-color);
  font-size: 28px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
}

.magic-header-content p {
  margin: 0;
  color: var(--text-secondary);
  font-size: 16px;
}

/* 魔法卷轴输入框 */
.scroll-form-item {
  margin-bottom: 30px;
}

.magic-scroll {
  width: 100%;
  max-width: 600px;
  margin: 0 auto;
  position: relative;
}

.scroll-top,
.scroll-bottom {
  height: 30px;
  background-color: #d4a574;
  border-radius: 10px;
  border: 2px solid #8b5a2b;
}

.scroll-top {
  background: linear-gradient(180deg, #8b5a2b, #d4a574);
  box-shadow: inset 0 -2px 5px rgba(0, 0, 0, 0.3);
}

.scroll-bottom {
  background: linear-gradient(0deg, #8b5a2b, #d4a574);
  box-shadow: inset 0 2px 5px rgba(0, 0, 0, 0.3);
}

.scroll-middle {
  background-color: #f5deb3;
  border-left: 2px solid #8b5a2b;
  border-right: 2px solid #8b5a2b;
  padding: 20px;
  box-shadow: inset 0 0 20px rgba(0, 0, 0, 0.1);
  position: relative;
}

.scroll-middle::before {
  content: '';
  position: absolute;
  top: 0;
  left: 50%;
  width: 2px;
  height: 100%;
  background-color: rgba(139, 90, 43, 0.3);
}

.scroll-input {
  background-color: transparent;
  border: none;
  font-family: 'Comic Sans MS', '幼圆', '微软雅黑', sans-serif;
  font-size: 16px;
  color: #5d4037;
  line-height: 1.8;
  resize: none;
  outline: none;
  text-align: center;
}

.scroll-input::placeholder {
  color: #a1887f;
  font-style: italic;
}

/* 发光魔法按钮 */
.generate-button-container {
  text-align: center;
  margin-top: 30px;
}

.magic-button {
  background: linear-gradient(135deg, var(--accent-color), #FFE082);
  border: none;
  color: #333;
  font-family: '幼圆', 'Comic Sans MS', cursive;
  font-weight: bold;
  border-radius: 30px;
  padding: 12px 40px;
  font-size: 18px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  position: relative;
  overflow: hidden;
}

.magic-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 15px rgba(0, 0, 0, 0.2);
  background: linear-gradient(135deg, #FFE082, var(--accent-color));
}

.magic-button:active {
  transform: translateY(1px);
}

.magic-button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.magic-button.small-button {
  padding: 6px 12px;
  font-size: 14px;
}

.magic-button.large-button {
  padding: 15px 30px;
  font-size: 18px;
  border-radius: 30px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.magic-loading {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

/* 进度区域 */
.progress-section {
  margin-bottom: 40px;
}

.progress-card {
  padding: 30px;
  text-align: center;
}

.magic-loading-container {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 20px;
}

.magic-book {
  width: 80px;
  height: 100px;
  background: linear-gradient(135deg, var(--primary-yellow), var(--accent-yellow));
  border-radius: 10px 15px 15px 10px;
  position: relative;
  box-shadow: 0 0 20px rgba(255, 209, 102, 0.5);
  animation: book-flip 2s ease-in-out infinite;
}

.magic-book::before {
  content: '';
  position: absolute;
  left: 10px;
  top: 10px;
  bottom: 10px;
  width: 3px;
  background-color: rgba(255, 255, 255, 0.3);
  border-radius: 2px;
  box-shadow: 10px 0 0 rgba(255, 255, 255, 0.3),
              20px 0 0 rgba(255, 255, 255, 0.3),
              30px 0 0 rgba(255, 255, 255, 0.3);
}

.magic-book::after {
  content: '';
  position: absolute;
  right: -5px;
  top: 0;
  bottom: 0;
  width: 10px;
  background-color: #5a9fd6;
  border-radius: 0 10px 10px 0;
}

@keyframes book-flip {
  0%, 100% {
    transform: rotateY(0deg);
  }
  50% {
    transform: rotateY(15deg);
  }
}

.loading-sparkles {
  position: absolute;
  width: 100px;
  height: 100px;
}

.sparkle {
  position: absolute;
  width: 6px;
  height: 6px;
  background-color: var(--sunshine-yellow);
  border-radius: 50%;
  opacity: 0;
  animation: sparkle 2s ease-in-out infinite;
}

.sparkle:nth-child(1) { top: 10%; left: 50%; animation-delay: 0s; }
.sparkle:nth-child(2) { top: 50%; right: 10%; animation-delay: 0.25s; }
.sparkle:nth-child(3) { bottom: 10%; left: 50%; animation-delay: 0.5s; }
.sparkle:nth-child(4) { top: 50%; left: 10%; animation-delay: 0.75s; }
.sparkle:nth-child(5) { top: 20%; right: 20%; animation-delay: 1s; }
.sparkle:nth-child(6) { bottom: 20%; right: 20%; animation-delay: 1.25s; }
.sparkle:nth-child(7) { bottom: 20%; left: 20%; animation-delay: 1.5s; }
.sparkle:nth-child(8) { top: 20%; left: 20%; animation-delay: 1.75s; }

.progress-text {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: var(--primary-yellow);
  font-weight: 600;
  font-size: 16px;
}

/* 故事区域 */
.story-section {
  position: relative;
}

/* 庆祝特效 */
.celebration-effects {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 100;
}

.confetti {
  position: absolute;
  width: 10px;
  height: 10px;
  background-color: var(--sunshine-yellow);
  border-radius: 2px;
  opacity: 0;
  animation: confetti-fall 3s ease-in-out forwards;
}

@keyframes confetti-fall {
  0% {
    transform: translateY(-100vh) rotate(0deg);
    opacity: 1;
  }
  100% {
    transform: translateY(100vh) rotate(360deg);
    opacity: 0;
  }
}

.sparkles-celebration {
  position: absolute;
  width: 100%;
  height: 100%;
}

.sparkle-celebrate {
  position: absolute;
  width: 8px;
  height: 8px;
  background-color: var(--sunshine-yellow);
  border-radius: 50%;
  opacity: 0;
  animation: celebrate-sparkle 1s ease-in-out;
}

@keyframes celebrate-sparkle {
  0% {
    opacity: 0;
    transform: scale(0);
  }
  50% {
    opacity: 1;
    transform: scale(1.2);
  }
  100% {
    opacity: 0;
    transform: scale(0);
  }
}

/* 故事书样式 */
.story-book-container {
  perspective: 2000px;
  display: flex;
  justify-content: center;
  margin: 0 auto;
  max-width: 800px;
}

.story-book {
  width: 100%;
  height: 600px;
  background-color: #8b4513;
  border-radius: 10px;
  box-shadow: var(--shadow-medium), 0 0 50px rgba(139, 69, 19, 0.3);
  position: relative;
  overflow: hidden;
  transform-style: preserve-3d;
  transition: transform 0.5s ease;
  cursor: pointer;
}

.story-book:hover {
  transform: rotateY(5deg) rotateX(5deg);
}

/* 书脊 */
.book-spine {
  position: absolute;
  top: 0;
  left: 0;
  width: 30px;
  height: 100%;
  background: linear-gradient(180deg, #5d4037, #8b4513, #a0522d);
  transform-origin: right center;
  transform: rotateY(90deg);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 5px 0 10px rgba(0, 0, 0, 0.3);
  border-radius: 5px 0 0 5px;
}

.book-spine-title {
  writing-mode: vertical-rl;
  text-orientation: mixed;
  color: #ffd700;
  font-weight: bold;
  font-size: 14px;
  padding: 20px 0;
  text-shadow: 1px 1px 3px rgba(0, 0, 0, 0.5);
  text-align: center;
}

/* 封面样式 */
.book-cover {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #8b4513, #a0522d);
  text-align: center;
  padding: 40px 30px;
  border-radius: 10px;
  transition: all 0.8s cubic-bezier(0.645, 0.045, 0.355, 1.000);
  transform-origin: left center;
  transform-style: preserve-3d;
  z-index: 2;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.book-cover::before {
  content: '';
  position: absolute;
  top: 10px;
  left: 10px;
  right: 10px;
  bottom: 10px;
  border: 2px solid rgba(255, 215, 0, 0.3);
  border-radius: 8px;
}

.book-cover.page-turned {
  transform: rotateY(-120deg);
  box-shadow: -5px 5px 20px rgba(0, 0, 0, 0.2);
}

.cover-title {
  font-size: 28px;
  font-weight: bold;
  color: #ffd700;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
  margin-bottom: 20px;
  animation: pulse 2s ease-in-out infinite;
  z-index: 1;
}

.cover-decoration {
  font-size: 64px;
  animation: float 3s ease-in-out infinite;
  z-index: 1;
}

/* 翻页指示器 */
.page-turn-indicator {
  position: absolute;
  bottom: 20px;
  right: 30px;
  color: #ffd700;
  font-size: 14px;
  font-weight: bold;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
  opacity: 0.8;
  animation: float 2s ease-in-out infinite;
}

.page-corner {
  width: 20px;
  height: 20px;
  background: linear-gradient(135deg, transparent 50%, rgba(255, 215, 0, 0.3) 50%);
  cursor: pointer;
  transition: all 0.3s ease;
}

.page-corner:hover {
  width: 25px;
  height: 25px;
  opacity: 1;
}

/* 内页样式 */
.book-pages {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: #fffef0;
  border-radius: 10px;
  padding: 30px;
  transform-origin: left center;
  transform-style: preserve-3d;
  transition: all 0.8s cubic-bezier(0.645, 0.045, 0.355, 1.000);
  transform: rotateY(30deg);
  box-shadow: inset 5px 0 15px rgba(0, 0, 0, 0.1);
  z-index: 1;
  overflow-y: auto;
}

.book-pages.page-turned {
  transform: rotateY(0deg);
  z-index: 3;
}

.book-pages::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 20px;
  background: linear-gradient(90deg, #f0ebe5, transparent);
}

/* 故事操作按钮 */
.story-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 2px dashed var(--sunshine-yellow);
  flex-wrap: wrap;
}

.magic-button.large-button {
  padding: 15px 30px;
  font-size: 18px;
  border-radius: 30px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 收藏按钮心跳动画 */
.magic-button.favorited {
  animation: heartbeat 1.5s ease-in-out infinite;
}

@keyframes heartbeat {
  0%, 100% {
    transform: scale(1);
  }
  14% {
    transform: scale(1.1);
  }
  28% {
    transform: scale(1);
  }
  42% {
    transform: scale(1.1);
  }
  70% {
    transform: scale(1);
  }
}

/* 翻页动画 */
@keyframes pageFlip {
  0% {
    transform: rotateY(0deg);
  }
  50% {
    transform: rotateY(-60deg);
  }
  100% {
    transform: rotateY(-120deg);
  }
}

/* 故事内容样式 */
.story-content {
  position: relative;
}

/* 魔法相框 */
.magic-frame {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
  position: relative;
  padding: 20px;
  background: linear-gradient(135deg, var(--accent-color), #FFE082);
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.magic-frame::before {
  content: '';
  position: absolute;
  top: 10px;
  left: 10px;
  right: 10px;
  bottom: 10px;
  border: 3px solid white;
  border-radius: 15px;
  pointer-events: none;
}

.cover-image {
  width: 100%;
  max-width: 500px;
  border-radius: 10px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
}

/* 魔法文本样式 */
.magic-text {
  text-align: center;
  margin-bottom: 30px;
}

.story-text-title {
  color: var(--primary-color);
  font-size: 24px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 3px solid var(--accent-color);
  font-weight: bold;
}

.content-paragraph {
  font-size: 18px;
  line-height: 1.8;
  color: var(--text-primary);
  margin-bottom: 20px;
  text-align: justify;
  text-indent: 2em;
  font-family: '幼圆', 'Comic Sans MS', cursive;
}

/* 魔法音频样式 */
.magic-audio {
  background-color: white;
  padding: 20px;
  border-radius: 15px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
  text-align: center;
  margin: 30px 0;
}

.audio-title {
  color: var(--primary-yellow);
  font-size: 20px;
  margin-bottom: 15px;
}

.audio-player {
  margin-bottom: 15px;
}

/* 空状态 */
.empty-section {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 50px 0;
}

.el-empty {
  padding: 40px;
}

.magic-empty-text {
  font-size: 18px;
  color: var(--secondary-color);
  margin-bottom: 20px;
}

/* 魔法页脚 */
.magic-footer {
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  color: white;
  text-align: center;
  padding: 20px;
  border-top: 4px solid var(--accent-color);
  position: relative;
  overflow: hidden;
  box-shadow: 0 -4px 15px rgba(0, 0, 0, 0.1);
  margin-top: auto;
}

.footer-content {
  position: relative;
  z-index: 1;
}

.footer-stars {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 10px;
}

.star-icon {
  font-size: 16px;
  animation: sparkle 2s ease-in-out infinite;
}

.star-icon:nth-child(2) {
  animation-delay: 0.5s;
}

.star-icon:nth-child(3) {
  animation-delay: 1s;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .header-content {
    padding: 0 20px;
  }
  
  .logo h1 {
    font-size: 24px;
  }
  
  .nav-menu {
    gap: 20px;
  }
  
  .nav-link {
    font-size: 16px;
    padding: 8px 15px;
  }
  
  .main-content {
    padding: 20px;
  }
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 15px;
    height: 70px;
    line-height: 70px;
  }
  
  .logo h1 {
    font-size: 20px;
  }
  
  .nav-menu {
    gap: 15px;
  }
  
  .nav-link {
    font-size: 14px;
    padding: 5px 10px;
  }
  
  .username {
    display: none;
  }
  
  .main-content {
    padding: 15px;
  }
  
  .generate-header h2 {
    font-size: 24px;
  }
  
  .generate-header p {
    font-size: 16px;
  }
  
  .generate-card {
    padding: 20px;
  }
  
  .magic-button {
    padding: 12px 30px;
    font-size: 16px;
  }
  
  .content-paragraph {
    font-size: 16px;
  }
  
  .cover-image {
    max-width: 100%;
  }
  
  .book-cover {
    padding: 30px 20px;
  }
  
  .cover-title {
    font-size: 24px;
  }
  
  .book-pages {
    padding: 20px;
  }
  
  .story-actions {
    gap: 10px;
  }
  
  .magic-button.large-button {
    padding: 10px 15px;
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .header-content {
    flex-direction: column;
    height: auto;
    padding: 15px;
    gap: 15px;
    line-height: normal;
  }
  
  .nav-menu {
    justify-content: center;
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .nav-link {
    font-size: 12px;
    padding: 5px 10px;
  }
  
  .main-content {
    padding: 10px;
  }
  
  .generate-header h2 {
    font-size: 20px;
  }
  
  .generate-header p {
    font-size: 14px;
  }
  
  .scroll-middle {
    padding: 15px;
  }
  
  .scroll-input {
    font-size: 14px;
  }
  
  .content-paragraph {
    text-indent: 1em;
  }
  
  .magic-frame {
    padding: 15px;
  }
  
  .story-actions {
    flex-direction: column;
    align-items: center;
  }
}
</style>