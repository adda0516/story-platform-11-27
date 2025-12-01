<script setup>
import { onMounted } from 'vue'
import { useUserStore } from './stores/user'

// 初始化用户认证状态
const userStore = useUserStore()
onMounted(() => {
  userStore.initAuth()
})
</script>

<template>
  <div class="app-container">
    <!-- 装饰元素 -->
    <div class="decorations">
      <div class="cloud cloud-1"></div>
      <div class="cloud cloud-2"></div>
      <div class="cloud cloud-3"></div>
      <div class="star star-1"></div>
      <div class="star star-2"></div>
      <div class="star star-3"></div>
      <div class="star star-4"></div>
    </div>
    
    <router-view v-slot="{ Component }">
      <transition name="slide" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </div>
</template>

<style>
/* 应用容器 */
.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  position: relative;
  overflow-x: hidden;
}

/* 装饰元素 */
.decorations {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

/* 云朵装饰 */
.cloud {
  position: absolute;
  background-color: white;
  border-radius: 50px;
  opacity: 0.8;
}

.cloud-1 {
  width: 100px;
  height: 60px;
  top: 10%;
  left: 10%;
  animation: float 8s ease-in-out infinite;
}

.cloud-2 {
  width: 120px;
  height: 70px;
  top: 20%;
  right: 15%;
  animation: float 10s ease-in-out infinite 2s;
}

.cloud-3 {
  width: 80px;
  height: 50px;
  bottom: 30%;
  left: 20%;
  animation: float 9s ease-in-out infinite 1s;
}

.cloud::before,
.cloud::after {
  content: '';
  position: absolute;
  background-color: white;
  border-radius: 50%;
}

.cloud-1::before {
  width: 50px;
  height: 50px;
  top: -25px;
  left: 20px;
}

.cloud-1::after {
  width: 60px;
  height: 60px;
  top: -30px;
  right: 15px;
}

.cloud-2::before {
  width: 60px;
  height: 60px;
  top: -30px;
  left: 20px;
}

.cloud-2::after {
  width: 70px;
  height: 70px;
  top: -35px;
  right: 20px;
}

.cloud-3::before {
  width: 40px;
  height: 40px;
  top: -20px;
  left: 15px;
}

.cloud-3::after {
  width: 50px;
  height: 50px;
  top: -25px;
  right: 10px;
}

/* 星星装饰 */
.star {
  position: absolute;
  width: 10px;
  height: 10px;
  background-color: var(--sunshine-yellow);
  clip-path: polygon(50% 0%, 61% 35%, 98% 35%, 68% 57%, 79% 91%, 50% 70%, 21% 91%, 32% 57%, 2% 35%, 39% 35%);
  animation: sparkle 3s infinite;
}

.star-1 {
  top: 15%;
  left: 20%;
  animation-delay: 0s;
}

.star-2 {
  top: 25%;
  right: 25%;
  animation-delay: 1s;
}

.star-3 {
  bottom: 20%;
  right: 15%;
  animation-delay: 2s;
}

.star-4 {
  bottom: 35%;
  left: 10%;
  animation-delay: 0.5s;
}

/* 路由过渡动画 */
.slide-enter-active,
.slide-leave-active {
  transition: all 0.4s ease;
}

.slide-enter-from {
  opacity: 0;
  transform: translateX(30px);
}

.slide-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}
</style>