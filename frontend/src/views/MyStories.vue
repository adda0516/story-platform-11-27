<template>
  <div class="my-stories-container">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-content">
        <div class="logo">
          <h1 class="rainbow-text">魔法故事城堡</h1>
        </div>
        <div class="nav-menu">
          <router-link to="/" class="nav-link magic-nav">首页</router-link>
          <router-link to="/my-stories" class="nav-link active magic-nav">我的故事</router-link>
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
      <el-card class="stories-card magic-card" shadow="hover">
        <template #header>
          <div class="stories-header">
            <h2 class="magic-title">我的故事书架</h2>
            <p class="magic-subtitle">探索你的奇妙故事世界</p>
          </div>
        </template>

        <!-- 搜索和筛选区域 -->
        <div class="search-filter">
          <div class="magic-search-container">
            <el-input
              v-model="searchQuery"
              placeholder="用魔法搜索故事..."
              clearable
              class="search-input magic-input"
            >
              <template #append>
                <el-button @click="handleSearch" class="magic-button">
                  <span class="magic-wand">✨</span> 搜索魔法
                </el-button>
              </template>
            </el-input>
          </div>
        </div>

        <!-- 加载中状态 -->
        <div v-if="storyStore.loading" class="loading-container">
          <div class="magic-loading">
            <div class="loading-book"></div>
            <p>魔法书正在施展魔法...</p>
          </div>
        </div>

        <!-- 空状态提示 -->
        <el-empty
          v-else-if="filteredStories.length === 0"
          description="还没有生成任何故事"
          :image-size="200"
          class="magic-empty"
        >
          <template #description>
            <p class="magic-empty-text">去首页施展魔法，生成你的第一个故事吧！</p>
          </template>
          <el-button type="primary" @click="$router.push('/')" class="magic-button large-button">
            <span class="magic-wand">✨</span> 施展故事魔法
          </el-button>
        </el-empty>

        <!-- 故事列表 - 书架式布局 -->
        <div v-else class="stories-list">
          <!-- 书架 -->
          <div class="magic-bookshelf">
            <!-- 书架顶层装饰 -->
            <div class="bookshelf-top"></div>
            
            <!-- 书架隔板 -->
            <div class="bookshelf-shelf">
              <!-- 故事书 -->
              <div 
                v-for="(story, index) in paginatedStories" 
                :key="story.id" 
                class="story-book"
                :style="{ transform: `rotate(${getRandomRotation()})` }"
                @click="viewStoryDetail(story)"
              >
                <div class="book-spine" :style="{ backgroundColor: getBookColor(index) }">
                  <span class="book-title">{{ story.title }}</span>
                </div>
                <div class="book-cover">
                  <img :src="getImageUrl(story.coverImage)" :alt="story.title" class="cover-image" />
                  <div class="book-info">
                    <h3>{{ story.title }}</h3>
                    <p class="book-description">{{ getStorySummary(story.content) }}</p>
                    <div class="book-tags">
                      <span 
                        v-for="(keyword, keywordIndex) in (story.keywords?.split(',') ?? [])" 
                        :key="keywordIndex" 
                        class="tag"
                      >
                        {{ keyword.trim() }}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <div v-if="filteredStories.length > 0" class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[5, 10, 20, 50]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="filteredStories.length"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
            class="magic-pagination"
          />
        </div>
      </el-card>
    </el-main>

    <!-- 页脚 -->
    <el-footer class="footer magic-footer">
      <p>✨ © 2024 魔法故事城堡 - 让每个孩子都成为小作家 ✨</p>
    </el-footer>

    <!-- 故事详情对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="selectedStory?.title || '故事详情'"
      :width="'80%'"
      :close-on-click-modal="false"
      class="magic-dialog"
      center
    >
      <div v-if="selectedStory" class="story-detail">
        <!-- 故事封面 -->
        <div class="story-cover-large magic-frame">
          <img
            :src="getImageUrl(selectedStory.coverImage)"
            :alt="selectedStory.title"
            class="cover-image-large magic-cover"
          />
        </div>

        <!-- 故事内容 -->
        <div class="story-detail-content">
          <h3 class="magic-section-title">故事内容</h3>
          <div class="story-text magic-scroll">
            <p class="content-paragraph magic-paragraph" v-for="(paragraph, index) in selectedStoryParagraphs" :key="index">
              {{ paragraph }}
            </p>
          </div>

          <!-- 故事音频 -->
          <div class="story-audio">
            <h3 class="magic-section-title">故事音频</h3>
            <div class="audio-player">
              <CustomAudioPlayer
                :story-content="selectedStory?.content || ''"
                :audio-url="selectedStory?.audioUrl || ''"
              />
            </div>
            <el-button
              type="info"
              size="small"
              class="regenerate-audio-button magic-button small-button"
              :loading="storyStore.loading"
              @click="handleRegenerateAudio"
              :disabled="storyStore.loading"
            >
              <span class="magic-wand">🎵</span> 重新生成音频
            </el-button>
          </div>

          <!-- 故事元信息 -->
          <div class="story-meta-detail">
            <h3 class="magic-section-title">故事信息</h3>
            <el-descriptions border class="magic-descriptions">
              <el-descriptions-item label="创建时间" class="magic-description-item">{{ formatDate(selectedStory.createdTime) }}</el-descriptions-item>
              <el-descriptions-item label="关键词" class="magic-description-item">{{ selectedStory.keywords }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button type="danger" @click="handleDeleteConfirm" class="magic-button danger-button">删除故事</el-button>
          <el-button @click="dialogVisible = false" class="magic-button">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useStoryStore } from '../stores/stories'
import { ElMessage, ElMessageBox } from 'element-plus'
import CustomAudioPlayer from '../components/CustomAudioPlayer.vue'
// 暂时移除图标导入
// import { User, ArrowDown, Search } from '@element-plus/icons-vue'

// 路由实例
const router = useRouter()

// 状态管理
const userStore = useUserStore()
const storyStore = useStoryStore()

// 故事列表相关
const searchQuery = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

// 故事详情对话框
const dialogVisible = ref(false)
const selectedStory = ref(null)

// 过滤后的故事列表
const filteredStories = computed(() => {
  if (!searchQuery.value) {
    return storyStore.stories
  }
  const query = searchQuery.value.toLowerCase()
  return storyStore.stories.filter(story => 
    (story.title && story.title.toLowerCase().includes(query)) || 
    (story.keywords && story.keywords.toLowerCase().includes(query)) ||
    (story.content && story.content.toLowerCase().includes(query))
  )
})

// 当前页码的故事列表
const paginatedStories = computed(() => {
  const startIndex = (currentPage.value - 1) * pageSize.value
  const endIndex = startIndex + pageSize.value
  return filteredStories.value.slice(startIndex, endIndex)
})

// 分割选中故事的段落
const selectedStoryParagraphs = computed(() => {
  if (!selectedStory.value?.content) return []
  return selectedStory.value.content.split('\n').filter(paragraph => paragraph.trim() !== '')
})

// 获取故事摘要
const getStorySummary = (content) => {
  if (!content) return ''
  const summary = content.replace(/\n/g, ' ')
  return summary.length > 100 ? summary.substring(0, 100) + '...' : summary
}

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

// 获取图片URL
const getImageUrl = (imagePath) => {
  return `http://localhost:8080${imagePath}`
}

// 获取音频URL
const getAudioUrl = (audioPath) => {
  return `http://localhost:8080${audioPath}`
}

// 搜索故事
const handleSearch = () => {
  currentPage.value = 1 // 重置页码
}

// 分页大小变化
const handleSizeChange = (newSize) => {
  pageSize.value = newSize
  currentPage.value = 1
}

// 页码变化
const handleCurrentChange = (newPage) => {
  currentPage.value = newPage
}

// 查看故事详情
const viewStoryDetail = (story) => {
  selectedStory.value = story
  dialogVisible.value = true
}

// 重新生成音频
const handleRegenerateAudio = async () => {
  if (!selectedStory.value) return
  
  try {
    await storyStore.regenerateAudio(selectedStory.value.id)
    // 更新当前选中故事的音频URL
    selectedStory.value.audioUrl = storyStore.currentStory?.audioUrl
    ElMessage.success('音频重新生成成功！')
  } catch (error) {
    ElMessage.error(storyStore.error || '音频重新生成失败，请稍后重试')
  }
}

// 删除故事确认
const handleDeleteConfirm = () => {
  if (!selectedStory.value) return
  
  ElMessageBox.confirm(
    `确定要删除故事《${selectedStory.value.title}》吗？此操作无法恢复。`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
      center: true
    }
  ).then(async () => {
    await handleDeleteStory()
  }).catch(() => {
    // 用户取消删除
  })
}

// 删除故事
const handleDeleteStory = async () => {
  if (!selectedStory.value) return
  
  try {
    await storyStore.deleteStory(selectedStory.value.id)
    dialogVisible.value = false
    ElMessage.success('故事删除成功！')
  } catch (error) {
    ElMessage.error(storyStore.error || '故事删除失败，请稍后重试')
  }
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/login')
  ElMessage.success('退出登录成功')
}

// 获取用户故事列表
const getUserStories = async () => {
  try {
    await storyStore.getUserStories()
  } catch (error) {
    ElMessage.error(storyStore.error || '获取故事列表失败，请稍后重试')
  }
}

// 生成随机旋转角度，让书架上的书看起来更自然
const getRandomRotation = () => {
  return `${Math.random() * 4 - 2}deg`; // -2 到 2 度之间的随机旋转
};

// 为每本书生成不同的颜色
const getBookColor = (index) => {
  const colors = [
    '#6ECBF5', // 天空蓝
    '#FFD166', // 阳光黄
    '#8BD3A4', // 青草绿
    '#FF9A8B', // 蜜桃粉
    '#DDA0DD', // 紫罗兰
    '#98D8C8', // 薄荷绿
    '#F7DC6F', // 柠檬黄
    '#BB8FCE'  // 薰衣草紫
  ];
  return colors[index % colors.length];
};

// 监听搜索查询变化
watch(searchQuery, () => {
  currentPage.value = 1
})

// 初始化
onMounted(() => {
  userStore.initAuth()
  getUserStories()
})
</script>

<style scoped>
.my-stories-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: var(--background-color);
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
  background: linear-gradient(45deg, #6ECBF5, #FFD166, #8BD3A4, #FF9A8B);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
  animation: rainbow-shine 3s ease-in-out infinite;
}

@keyframes rainbow-shine {
  0%, 100% { filter: brightness(1); }
  50% { filter: brightness(1.2); }
}

.nav-menu {
  display: flex;
  gap: 30px;
}

.nav-link {
  color: white;
  text-decoration: none;
  font-size: 18px;
  font-weight: bold;
  padding: 10px 20px;
  border-radius: 30px;
  transition: all 0.3s ease;
}

.magic-nav:hover,
.magic-nav.active {
  background-color: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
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
  background-color: #FFD166;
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

/* 主要内容区域样式 */
.main-content {
  flex: 1;
  padding: 30px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

/* 故事卡片样式 */
.stories-card {
  border-radius: 20px;
  background-color: white;
  overflow: hidden;
}

.magic-card {
  background: linear-gradient(135deg, white, #FFF9F0);
  border: 2px solid var(--accent-color);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.stories-header {
  text-align: center;
  padding: 20px;
}

.magic-title {
  margin: 0 0 10px;
  color: var(--primary-color);
  font-size: 32px;
  font-weight: bold;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.1);
}

.magic-subtitle {
  margin: 0;
  color: var(--secondary-color);
  font-size: 18px;
}

/* 搜索筛选区域 */
.search-filter {
  margin-bottom: 30px;
  text-align: center;
}

.magic-search-container {
  max-width: 600px;
  margin: 0 auto;
}

.search-input {
  max-width: 100%;
  border-radius: 30px;
  overflow: hidden;
}

.magic-input {
  font-family: '幼圆', 'Comic Sans MS', cursive;
  font-size: 16px;
  border: 3px solid var(--accent-color);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.magic-input:focus {
  box-shadow: 0 0 20px rgba(255, 209, 102, 0.5);
  transform: translateY(-2px);
}

/* 魔法按钮样式 */
.magic-button {
  background: linear-gradient(135deg, var(--accent-color), #FFE082);
  border: none;
  color: #333;
  font-family: '幼圆', 'Comic Sans MS', cursive;
  font-weight: bold;
  border-radius: 30px;
  padding: 10px 20px;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.magic-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 15px rgba(0, 0, 0, 0.2);
  background: linear-gradient(135deg, #FFE082, var(--accent-color));
}

.magic-button:active {
  transform: translateY(1px);
}

.large-button {
  padding: 15px 30px;
  font-size: 18px;
}

.small-button {
  padding: 6px 12px;
  font-size: 14px;
}

.magic-wand {
  font-size: 1.2em;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); }
}

/* 加载中状态 */
.loading-container {
  padding: 40px;
  text-align: center;
}

.magic-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.loading-book {
  width: 80px;
  height: 100px;
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  border-radius: 5px;
  position: relative;
  animation: book-flip 2s ease-in-out infinite;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.2);
}

.loading-book::before {
  content: '';
  position: absolute;
  top: 10px;
  left: 10px;
  right: 10px;
  height: 10px;
  background-color: rgba(255, 255, 255, 0.5);
  border-radius: 5px;
}

@keyframes book-flip {
  0%, 100% { transform: rotateY(0deg); }
  50% { transform: rotateY(180deg); }
}

.magic-loading p {
  margin-top: 20px;
  font-size: 18px;
  color: var(--primary-color);
  font-weight: bold;
}

/* 空状态提示 */
.magic-empty {
  padding: 40px;
}

.magic-empty-text {
  font-size: 18px;
  color: var(--secondary-color);
  margin-bottom: 20px;
}

/* 故事列表 - 书架式布局 */
.stories-list {
  padding: 20px;
}

/* 魔法书架 */
.magic-bookshelf {
  background-color: #8B4513; /* 木色 */
  border-radius: 20px;
  padding: 30px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  margin: 0 auto;
  max-width: 100%;
}

.bookshelf-top {
  height: 15px;
  background-color: #A0522D; /* 深木色 */
  border-radius: 15px 15px 0 0;
  margin-bottom: 30px;
  box-shadow: 0 5px 10px rgba(0, 0, 0, 0.3);
}

.bookshelf-shelf {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  padding: 30px;
  background-color: #CD853F; /* 书架隔板颜色 */
  border-radius: 15px;
  min-height: 350px;
  align-items: flex-end;
  justify-content: center;
}

/* 故事书样式 */
.story-book {
  width: 100px;
  height: 250px;
  cursor: pointer;
  transition: all 0.4s ease;
  position: relative;
  perspective: 1000px;
  margin-bottom: 20px;
}

.story-book:hover {
  transform: rotate(0deg) translateY(-15px) scale(1.1);
  z-index: 10;
}

.book-spine {
  width: 100%;
  height: 100%;
  border-radius: 8px 0 0 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px;
  box-shadow: -5px 5px 10px rgba(0, 0, 0, 0.3);
  position: relative;
  overflow: hidden;
}

.book-spine::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(to right, rgba(255, 255, 255, 0.3), transparent);
}

.book-title {
  writing-mode: vertical-rl;
  text-orientation: mixed;
  color: white;
  font-weight: bold;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
  font-size: 16px;
  text-align: center;
  line-height: 1.4;
  z-index: 2;
}

.book-cover {
  position: absolute;
  top: 0;
  left: 0;
  width: 180px;
  height: 250px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 8px 8px 20px rgba(0, 0, 0, 0.4);
  transform: translateX(100%) rotateY(0deg);
  transform-origin: left center;
  opacity: 0;
  transition: all 0.4s ease;
  z-index: 11;
  overflow: hidden;
}

.story-book:hover .book-cover {
  transform: translateX(100%) rotateY(-30deg);
  opacity: 1;
}

.cover-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.book-info {
  position: absolute;
  top: 0;
  left: 100%;
  width: 250px;
  background-color: white;
  border-radius: 0 15px 15px 0;
  padding: 20px;
  box-shadow: 8px 8px 20px rgba(0, 0, 0, 0.3);
  transform: translateX(0);
  opacity: 0;
  transition: all 0.4s ease;
  z-index: 10;
  max-height: 250px;
  overflow-y: auto;
}

.story-book:hover .book-info {
  transform: translateX(15px);
  opacity: 1;
}

.book-info h3 {
  font-size: 18px;
  color: var(--primary-color);
  margin-bottom: 15px;
  font-weight: bold;
}

.book-description {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.book-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tag {
  background-color: var(--background-color);
  color: var(--primary-color);
  padding: 4px 12px;
  border-radius: 15px;
  font-size: 12px;
  border: 1px solid var(--accent-color);
  font-weight: bold;
}

/* 分页样式 */
.pagination-container {
  margin-top: 40px;
  display: flex;
  justify-content: center;
}

.magic-pagination {
  font-family: '幼圆', 'Comic Sans MS', cursive;
}

.el-pagination__prev,
.el-pagination__next,
.el-pagination__sizes,
.el-pagination__total,
.el-pager li {
  font-family: '幼圆', 'Comic Sans MS', cursive !important;
  border-radius: 10px !important;
  margin: 0 5px;
}

.el-pager li:hover {
  background-color: var(--accent-color) !important;
  color: #333 !important;
}

.el-pager li.active {
  background-color: var(--primary-color) !important;
  color: white !important;
}

/* 故事详情对话框样式 */
.magic-dialog {
  font-family: '幼圆', 'Comic Sans MS', cursive;
  border-radius: 20px;
  overflow: hidden;
}

.el-dialog__header {
  background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
  padding: 20px;
  margin: 0;
}

.el-dialog__title {
  color: white !important;
  font-size: 24px !important;
  font-weight: bold !important;
}

.el-dialog__headerbtn .el-dialog__close {
  color: white !important;
  font-size: 24px !important;
}

.story-detail {
  padding: 20px;
}

.story-cover-large {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
}

.magic-frame {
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

.cover-image-large {
  width: 100%;
  max-width: 600px;
  border-radius: 10px;
}

.magic-cover {
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
}

.story-detail-content {
  margin-top: 30px;
}

.magic-section-title {
  color: var(--primary-color);
  margin: 30px 0 20px;
  padding-bottom: 15px;
  border-bottom: 3px solid var(--accent-color);
  font-size: 24px;
  font-weight: bold;
}

.story-text {
  padding: 20px;
  background-color: white;
  border-radius: 15px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.magic-scroll {
  background: linear-gradient(135deg, #FFF9F0, white);
  border: 2px solid var(--accent-color);
}

.content-paragraph {
  font-size: 18px;
  line-height: 1.8;
  color: #303133;
  margin-bottom: 20px;
}

.magic-paragraph {
  font-family: '幼圆', 'Comic Sans MS', cursive;
  text-indent: 2em;
}

.story-audio {
  margin: 30px 0;
  padding: 20px;
  background-color: white;
  border-radius: 15px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.audio-player {
  margin-bottom: 20px;
}

.story-meta-detail {
  margin-top: 30px;
}

.magic-descriptions {
  background-color: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.magic-description-item {
  font-family: '幼圆', 'Comic Sans MS', cursive;
  font-size: 16px;
}

.el-descriptions__label {
  background-color: var(--background-color) !important;
  color: var(--primary-color) !important;
  font-weight: bold !important;
}

/* 页脚样式 */
.footer {
  background: linear-gradient(135deg, #6ECBF5, #8BD3A4);
  text-align: center;
  padding: 20px;
  color: #333;
  font-weight: bold;
  font-size: 16px;
}

.magic-footer {
  box-shadow: 0 -4px 15px rgba(0, 0, 0, 0.1);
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
  
  .bookshelf-shelf {
    padding: 20px;
    gap: 15px;
  }
  
  .story-book {
    width: 70px;
    height: 200px;
  }
  
  .book-cover {
    width: 150px;
    height: 200px;
  }
  
  .book-info {
    width: 200px;
    max-height: 200px;
    padding: 15px;
  }
}

@media (max-width: 768px) {
  .header-content {
    padding: 0 15px;
    height: 70px;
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
  
  .magic-title {
    font-size: 24px;
  }
  
  .magic-subtitle {
    font-size: 16px;
  }
  
  .magic-bookshelf {
    padding: 20px;
  }
  
  .bookshelf-shelf {
    padding: 15px;
    gap: 10px;
    min-height: 250px;
  }
  
  .story-book {
    width: 60px;
    height: 180px;
  }
  
  .book-title {
    font-size: 12px;
  }
  
  .book-cover {
    width: 120px;
    height: 180px;
  }
  
  .book-info {
    width: 180px;
    max-height: 180px;
    padding: 10px;
  }
  
  .book-info h3 {
    font-size: 16px;
    margin-bottom: 10px;
  }
  
  .book-description {
    font-size: 12px;
  }
  
  .tag {
    font-size: 10px;
    padding: 3px 8px;
  }
  
  .magic-frame {
    padding: 15px;
  }
  
  .content-paragraph {
    font-size: 14px;
  }
  
  .magic-section-title {
    font-size: 20px;
  }
}

@media (max-width: 480px) {
  .header-content {
    flex-direction: column;
    height: auto;
    padding: 15px;
    gap: 15px;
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
  
  .magic-title {
    font-size: 20px;
  }
  
  .magic-subtitle {
    font-size: 14px;
  }
  
  .magic-search-container {
    flex-direction: column;
    gap: 10px;
  }
  
  .search-input {
    padding: 10px;
    font-size: 14px;
  }
  
  .search-button {
    padding: 10px 20px;
    font-size: 14px;
  }
  
  .bookshelf-shelf {
    flex-direction: column;
    align-items: center;
    gap: 20px;
    padding: 10px;
  }
  
  /* 在小屏幕上优化故事书显示 */
  .story-book {
    width: 90px;
    height: 130px;
    transform: rotate(0deg) !important;
    position: relative;
    margin-bottom: 10px;
  }
  
  .book-spine {
    width: 20px;
    height: 130px;
    padding: 5px;
    writing-mode: vertical-rl;
    text-orientation: mixed;
    font-size: 11px;
  }
  
  /* 为移动设备添加迷你书角效果 */
  .story-book::after {
    content: '';
    position: absolute;
    top: 0;
    right: 0;
    width: 0;
    height: 0;
    border-style: solid;
    border-width: 0 20px 20px 0;
    border-color: transparent #f9c74f transparent transparent;
  }
  
  .book-cover,
  .book-info {
    display: none;
  }
  
  .story-book:hover {
    transform: translateY(-10px) scale(1.1);
  }
  
  /* 优化空书架提示 */
  .empty-bookshelf {
    padding: 30px 15px;
    text-align: center;
  }
  
  .empty-bookshelf h3 {
    font-size: 18px;
    margin-bottom: 10px;
  }
  
  .empty-bookshelf p {
    font-size: 14px;
    margin-bottom: 20px;
  }
  
  .create-story-button {
    padding: 10px 20px;
    font-size: 14px;
  }
}
</style>