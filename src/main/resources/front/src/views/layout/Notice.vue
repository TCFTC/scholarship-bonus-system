<script setup>
/**
 * @description 系统公告条（独立于顶栏，横向滚动展示）
 */
import { computed, inject, unref } from 'vue'
import { Vue3Marquee } from 'vue3-marquee'
import { stripHtml } from '@/utils/stripHtml'

const { noticeContent } = inject('header')

const plainText = computed(() => {
  const raw = unref(noticeContent)
  const text = typeof raw === 'string' ? raw : (raw?.content != null ? String(raw.content) : '')
  return stripHtml(text)
})
const visible = computed(() => !!plainText.value)
</script>

<template>
  <div v-show="visible" class="system-notice-bar">
    <div class="system-notice-bar-inner">
      <span class="system-notice-label">
        <el-icon><Bell /></el-icon>
        系统公告
      </span>
      <div class="system-notice-marquee">
        <Vue3Marquee :pause-on-hover="true" :duration="25" :clone="true">
          <span class="system-notice-text">{{ plainText }}</span>
        </Vue3Marquee>
      </div>
    </div>
  </div>
</template>

<style scoped>
.system-notice-bar {
  width: 100%;
  background: linear-gradient(90deg, #eff6ff 0%, #f8fafc 50%, #eff6ff 100%);
  border-bottom: 1px solid #dbeafe;
}

.system-notice-bar-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 40px;
  padding: 0 24px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.system-notice-label {
  flex: none;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #1d4ed8;
  white-space: nowrap;
}

.system-notice-label .el-icon {
  font-size: 16px;
}

.system-notice-marquee {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  color: #334155;
  font-size: 14px;
}

.system-notice-text {
  padding-right: 80px;
  line-height: 40px;
}
</style>
