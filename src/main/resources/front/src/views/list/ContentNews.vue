<script setup>
/**
 * @description 公告 / 新闻列表卡片
 */
import { inject } from 'vue'
import dayjs from 'dayjs'

let { data } = defineProps(['data'])
let { detailEvent } = inject('start')

function formatTime(time) {
  if (!time) return ''
  const d = dayjs(time)
  return d.isValid() ? d.format('YYYY-MM-DD HH:mm') : String(time)
}
</script>

<template>
  <div class="announcement-list">
    <el-empty v-if="!data.list?.length" description="暂无公告" />
    <article
      v-for="item in data.list"
      :key="item.id"
      class="announcement-card"
      @click="detailEvent(data.tableName, item.id)"
    >
      <div v-if="item.img" class="card-cover">
        <img :src="item.img" alt="" />
      </div>
      <div class="card-body">
        <h3 class="card-title">{{ item.titles?.[0] || '未命名公告' }}</h3>
        <p v-if="item.introduction" class="card-excerpt">{{ item.introduction }}</p>
        <div class="card-meta">
          <span v-if="item.user" class="meta-item">
            <el-icon><User /></el-icon>
            {{ item.user }}
          </span>
          <span v-if="item.department" class="meta-item">{{ item.department }}</span>
          <span v-if="item.className" class="meta-item">{{ item.className }}</span>
          <span v-if="item.addtime" class="meta-item meta-time">
            <el-icon><Clock /></el-icon>
            {{ formatTime(item.addtime) }}
          </span>
        </div>
      </div>
      <el-icon class="card-arrow"><ArrowRight /></el-icon>
    </article>
  </div>
</template>

<style scoped>
.announcement-list {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 4px 0 20px;
}

.announcement-card {
  display: flex;
  align-items: stretch;
  gap: 20px;
  padding: 20px 22px;
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition:
    box-shadow 0.2s ease,
    border-color 0.2s ease,
    transform 0.2s ease;
  position: relative;
}

.announcement-card:hover {
  border-color: #cbd5e1;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.08);
  transform: translateY(-2px);
}

.card-cover {
  flex: none;
  width: 140px;
  height: 100px;
  border-radius: 10px;
  overflow: hidden;
  background: #f1f5f9;
}

.card-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.card-title {
  margin: 0;
  font-size: 17px;
  font-weight: 600;
  color: #0f172a;
  line-height: 1.4;
}

.card-excerpt {
  margin: 0;
  font-size: 14px;
  line-height: 1.65;
  color: #64748b;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.card-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 16px;
  margin-top: auto;
  font-size: 13px;
  color: #94a3b8;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.meta-time {
  margin-left: auto;
}

.card-arrow {
  flex: none;
  align-self: center;
  font-size: 18px;
  color: #cbd5e1;
  transition: color 0.2s, transform 0.2s;
}

.announcement-card:hover .card-arrow {
  color: var(--btn-bg-color-, #2563eb);
  transform: translateX(4px);
}

@media (max-width: 640px) {
  .announcement-card {
    flex-wrap: wrap;
    padding: 16px;
  }

  .card-cover {
    width: 100%;
    height: 160px;
  }

  .meta-time {
    margin-left: 0;
  }

  .card-arrow {
    position: absolute;
    right: 16px;
    top: 20px;
  }
}
</style>
