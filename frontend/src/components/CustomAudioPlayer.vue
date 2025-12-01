<template>
  <div class="custom-audio-player magic-player">
    <!-- 音符装饰 -->
    <div class="music-notes">
      <div class="note" :style="{ animationDelay: '0s' }">♪</div>
      <div class="note" :style="{ animationDelay: '0.5s' }">♫</div>
      <div class="note" :style="{ animationDelay: '1s' }">♪</div>
    </div>
    
    <div class="audio-controls">
      <!-- 云朵形状的播放按钮 -->
      <button 
        class="play-button cloud-button" 
        @click="togglePlay"
      >
        <span class="play-icon" v-if="!isPlaying">▶️</span>
        <span class="pause-icon" v-else>⏸️</span>
      </button>
      
      <!-- 彩虹进度条 -->
      <div class="progress-container">
        <el-slider
          v-model="currentProgress"
          :min="0"
          :max="audioDuration"
          :step="0.1"
          :format-tooltip="formatTime"
          @change="handleProgressChange"
          @input="handleProgressInput"
        />
        <span class="time-display magic-time">{{ formatTime(currentProgress) }} / {{ formatTime(audioDuration) }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'

// Props
const props = defineProps({
  // 故事内容，用于计算音频时长
  storyContent: {
    type: String,
    required: true
  },
  // 实际音频URL（可选）
  audioUrl: {
    type: String,
    default: ''
  }
})

// 响应式数据
const isPlaying = ref(false)
const currentProgress = ref(0)
const isDragging = ref(false)
const wasPlayingBeforeDrag = ref(false)
let timer = null

// 根据故事字数计算音频时长（假设每100字需要30秒）
const audioDuration = computed(() => {
  if (!props.storyContent) return 0
  const wordCount = props.storyContent.length
  return Math.max(5, Math.ceil(wordCount / 100 * 30)) // 最少5秒，最多根据字数计算
})

// 格式化时间显示
const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
}

// 切换播放状态
const togglePlay = () => {
  if (isPlaying.value) {
    // 暂停
    isPlaying.value = false
    if (timer) {
      clearInterval(timer)
      timer = null
    }
  } else {
    // 播放
    isPlaying.value = true
    startProgressSimulation()
  }
}

// 开始模拟进度
const startProgressSimulation = () => {
  // 清除之前的定时器
  if (timer) {
    clearInterval(timer)
  }
  
  // 每秒更新进度
  timer = setInterval(() => {
    if (!isDragging.value && currentProgress.value < audioDuration.value) {
      currentProgress.value += 0.1 // 每秒增加10%的进度（模拟10秒播放完）
    } else if (currentProgress.value >= audioDuration.value) {
      // 播放结束
      isPlaying.value = false
      currentProgress.value = 0
      clearInterval(timer)
      timer = null
    }
  }, 100) // 每100毫秒更新一次，使进度条更流畅
}

// 处理进度条拖动（拖动结束时）
const handleProgressChange = (value) => {
  currentProgress.value = value
  // 拖动结束后，如果之前是播放状态，恢复播放
  if (wasPlayingBeforeDrag.value) {
    isPlaying.value = true
    wasPlayingBeforeDrag.value = false
    startProgressSimulation()
  }
}

// 处理进度条实时拖动（拖动过程中）
const handleProgressInput = (value) => {
  // 记录拖动前的播放状态
  if (!isDragging.value) {
    wasPlayingBeforeDrag.value = isPlaying.value
    isPlaying.value = false
    // 暂停模拟播放
    if (timer) {
      clearInterval(timer)
      timer = null
    }
  }
  isDragging.value = true
  currentProgress.value = value
}

// 组件卸载时清除定时器
onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style scoped>
/* 魔法音频播放器样式 */
.magic-player {
  background: linear-gradient(135deg, #FFF9F0, #FFFBF0);
  padding: 20px;
  border-radius: 30px;
  border: 3px solid #FFD166;
  box-shadow: 0 8px 25px rgba(255, 209, 102, 0.3);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
}

/* 音符装饰 */
.music-notes {
  position: absolute;
  top: -10px;
  right: 20px;
  display: flex;
  gap: 10px;
  z-index: 1;
}

.note {
  color: #8BD3A4;
  font-size: 24px;
  opacity: 0;
  transform: translateY(0);
  animation: float-up 3s ease-in-out infinite;
}

@keyframes float-up {
  0% {
    opacity: 0;
    transform: translateY(0) scale(0.8);
  }
  50% {
    opacity: 1;
    transform: translateY(-20px) scale(1);
  }
  100% {
    opacity: 0;
    transform: translateY(-40px) scale(0.8);
  }
}

/* 控制区域 */
.audio-controls {
  display: flex;
  align-items: center;
  gap: 20px;
  width: 100%;
  position: relative;
  z-index: 2;
}

/* 云朵形状的播放按钮 */
.cloud-button {
  background: linear-gradient(135deg, #6ECBF5, #87CEEB);
  border: none;
  border-radius: 50% 50% 50% 40%;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  position: relative;
  box-shadow: 0 6px 15px rgba(110, 203, 245, 0.4);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: float 3s ease-in-out infinite;
}

.cloud-button::before {
  content: '';
  position: absolute;
  top: -10px;
  left: -10px;
  right: -10px;
  bottom: -10px;
  background: radial-gradient(circle at 30% 30%, rgba(255, 255, 255, 0.8), transparent 50%);
  border-radius: inherit;
  pointer-events: none;
}

.cloud-button:hover {
  transform: scale(1.1);
  box-shadow: 0 10px 25px rgba(110, 203, 245, 0.6);
}

.cloud-button:active {
  transform: scale(0.95);
}

.play-icon, .pause-icon {
  font-size: 24px;
  position: relative;
  z-index: 1;
}

.play-icon {
  margin-left: 5px;
}

/* 进度条容器 */
.progress-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* 彩虹进度条 */
.progress-wrapper {
  position: relative;
  height: 15px;
  border-radius: 20px;
  background: linear-gradient(90deg, #f8f9fa, #e9ecef);
  overflow: hidden;
  cursor: pointer;
  box-shadow: inset 0 2px 5px rgba(0, 0, 0, 0.1);
}

.rainbow-progress {
  background: linear-gradient(90deg, #FFD166, #8BD3A4, #6ECBF5, #FF9A8B, #DDA0DD);
  background-size: 500% 100%;
  animation: rainbow-shift 3s ease-in-out infinite;
}

@keyframes rainbow-shift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

/* 进度条填充 */
.progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #6ECBF5, #8BD3A4);
  border-radius: 20px;
  position: relative;
  transition: width 0.1s ease-out;
}

.progress-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(90deg, rgba(255, 255, 255, 0.8), transparent);
  border-radius: 20px;
  animation: progress-glow 2s ease-in-out infinite;
}

@keyframes progress-glow {
  0%, 100% { opacity: 0.3; }
  50% { opacity: 0.8; }
}

/* 进度条手柄 */
.progress-handle {
  position: absolute;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 25px;
  height: 25px;
  background: radial-gradient(circle, white, #FFD166);
  border-radius: 50%;
  box-shadow: 0 4px 15px rgba(255, 209, 102, 0.5);
  cursor: grab;
  z-index: 2;
  transition: all 0.2s ease;
}

.progress-handle:hover {
  transform: translate(-50%, -50%) scale(1.2);
}

.progress-handle:active {
  cursor: grabbing;
}

.handle-glow {
  position: absolute;
  top: -5px;
  left: -5px;
  right: -5px;
  bottom: -5px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 209, 102, 0.8), transparent 70%);
  animation: pulse 2s ease-in-out infinite;
}

/* 时间显示 */
.magic-time {
  font-family: '幼圆', 'Comic Sans MS', cursive;
  font-size: 14px;
  font-weight: bold;
  color: #6ECBF5;
  text-align: right;
  text-shadow: 1px 1px 2px rgba(110, 203, 245, 0.2);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .magic-player {
    padding: 15px;
    border-radius: 25px;
  }
  
  .cloud-button {
    width: 50px;
    height: 50px;
  }
  
  .play-icon, .pause-icon {
    font-size: 20px;
  }
  
  .audio-controls {
    gap: 15px;
  }
  
  .music-notes {
    display: none;
  }
}

@media (max-width: 480px) {
  .magic-player {
    padding: 12px;
    border-radius: 20px;
  }
  
  .cloud-button {
    width: 45px;
    height: 45px;
  }
  
  .play-icon, .pause-icon {
    font-size: 18px;
  }
  
  .audio-controls {
    gap: 10px;
  }
  
  .magic-time {
    font-size: 12px;
  }
}
</style>