
<script setup>
/**
 * @description 头部标题logo
 *
 * projectName 项目名
 * pageTitle 当前页面标题（由 layout 注入）
 * $projectImages.logo logo图片
 */
import { computed, inject } from 'vue'

const pageTitle = inject('pageTitle', computed(() => ''))
</script>
<template>
  <div class="header-title">
    <div class="logo" v-if="$projectImages.logo">
      <img :src="$projectImages.logo" draggable="false" />
    </div>

    <div class="title-scroll">
      <span class="title-system">{{ projectName }}</span>
      <template v-if="pageTitle">
        <span class="title-sep">/</span>
        <span class="title-page">{{ pageTitle }}</span>
      </template>
    </div>
  </div>
</template>

<style>
/* 标题 */
.header-title {
  display: flex;
  align-items: center;
  flex: 0 1 auto;
  min-width: 0;
  max-width: min(360px, 42vw);
  margin: 0 auto 0 0;

  .logo {
    flex: none;
    height: 40px;
    margin-right: 10px;
    img {
      width: auto;
      max-width: 120px;
      height: 100%;
      object-fit: contain;
    }
  }

  .title-scroll {
    flex: 1 1 auto;
    min-width: 0;
    overflow-x: auto;
    overflow-y: hidden;
    white-space: nowrap;
    -webkit-overflow-scrolling: touch;
    scrollbar-width: thin;
    font-weight: bold;
    font-size: 18px;
    line-height: 1.2;
    padding-bottom: 2px;
  }

  .title-system {
    color: inherit;
  }

  .title-sep {
    margin: 0 6px;
    color: #94a3b8;
    font-weight: normal;
  }

  .title-page {
    color: var(--btn-bg-color-, #4f46e5);
  }
}
</style>
  