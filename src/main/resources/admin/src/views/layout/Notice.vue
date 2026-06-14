<script setup>
/**
 * @description 说明
 * 1. content: 公告内容
 * 2. Vue3Marquee 配置项
 *  @param { Boolean } pauseOnHover  是否在悬停时暂停滚动
 *  @param { Number }  duration 一轮滚动的持续时间
 */
import { Vue3Marquee } from 'vue3-marquee'
import { inject, computed, unref } from 'vue'
const { noticeContent } = inject('header')
const displayContent = computed(() => {
  const raw = unref(noticeContent)
  return typeof raw === 'string' ? raw : (raw?.content != null ? String(raw.content) : '')
})
</script>

<template>
  <div class="notice">
    <Vue3Marquee :pauseOnHover="true" :duration="20">
      <span class="notice-title">公告：</span>
      <div class="ql-snow ql-editor notice-content" v-html="displayContent"></div>
    </Vue3Marquee>
  </div>
</template>
<style>
.notice {
  flex: auto;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 40px;
  color: var(--btn-font-color-);
  width:100%;
  order:2;
}
</style>

