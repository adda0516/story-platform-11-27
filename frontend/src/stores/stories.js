import { defineStore } from 'pinia'
import axios from 'axios'

// API基础URL
const API_BASE_URL = import.meta.env.VITE_APP_API_BASE_URL || 'http://localhost:8080/api'

// 故事状态管理
export const useStoryStore = defineStore('story', {
  state: () => ({
    stories: [],
    currentStory: null,
    loading: false,
    generating: false,
    saving: false,
    error: null
  }),

  actions: {
    // 生成故事
    async generateStory(keywords) {
      this.generating = true
      this.error = null
      try {
        const response = await axios.post(`${API_BASE_URL}/stories/generate`, {
          keywords
        })
        this.generating = false
        this.currentStory = response.data.data
        return response.data
      } catch (error) {
        this.generating = false
        this.error = error.response?.data?.message || '生成故事失败'
        throw error
      }
    },

    // 获取所有故事
    async getAllStories() {
      this.loading = true
      this.error = null
      try {
        const response = await axios.get(`${API_BASE_URL}/stories`)
        this.loading = false
        this.stories = response.data.data
        return response.data
      } catch (error) {
        this.loading = false
        this.error = error.response?.data?.message || '获取故事列表失败'
        throw error
      }
    },

    // 获取用户的故事
    async getUserStories() {
      this.loading = true
      this.error = null
      try {
        const response = await axios.get(`${API_BASE_URL}/stories/user`)
        this.loading = false
        this.stories = response.data.data
        return response.data
      } catch (error) {
        this.loading = false
        this.error = error.response?.data?.message || '获取用户故事失败'
        throw error
      }
    },

    // 重新生成音频
    async regenerateAudio(storyId) {
      this.loading = true
      this.error = null
      try {
        const response = await axios.get(`${API_BASE_URL}/stories/${storyId}/audio/generate`)
        this.loading = false
        
        // 更新故事音频URL
        if (this.currentStory && this.currentStory.id === storyId) {
          this.currentStory.audioUrl = response.data.data.audioUrl
        }
        
        // 更新故事列表中的音频URL
        const storyIndex = this.stories.findIndex(s => s.id === storyId)
        if (storyIndex !== -1) {
          this.stories[storyIndex].audioUrl = response.data.data.audioUrl
        }
        
        return response.data
      } catch (error) {
        this.loading = false
        this.error = error.response?.data?.message || '重新生成音频失败'
        throw error
      }
    },

    // 保存故事
    async saveStory() {
      if (!this.currentStory) {
        this.error = '没有可保存的故事'
        throw new Error('没有可保存的故事')
      }
      
      this.saving = true
      this.error = null
      try {
        const response = await axios.post(`${API_BASE_URL}/stories/save`, this.currentStory)
        this.saving = false
        
        // 将保存的故事添加到故事列表
        this.stories.unshift(response.data.data)
        
        return response.data
      } catch (error) {
        this.saving = false
        this.error = error.response?.data?.message || '保存故事失败'
        throw error
      }
    },

    // 删除故事
    async deleteStory(storyId) {
      this.loading = true
      this.error = null
      try {
        const response = await axios.delete(`${API_BASE_URL}/stories/${storyId}`)
        this.loading = false
        
        // 从故事列表中删除
        this.stories = this.stories.filter(story => story.id !== storyId)
        
        // 如果删除的是当前故事，清空当前故事
        if (this.currentStory && this.currentStory.id === storyId) {
          this.currentStory = null
        }
        
        return response.data
      } catch (error) {
        this.loading = false
        this.error = error.response?.data?.message || '删除故事失败'
        throw error
      }
    }
  }
})