<script setup>
defineOptions({
  inheritAttrs: false,
})
const { value, label } = defineProps(['value', 'label'])
</script>

<template>
  <div class="detail-text detail-rich-text">
    <span class="label">{{ label }}</span>
    <div v-if="value" class="rich-text-body" v-html="value"></div>
    <span v-else class="text muted">暂无内容</span>
  </div>
</template>

<style scoped>
.detail-rich-text {
  flex-direction: column;
  align-items: stretch;
  gap: 10px;
}

.detail-rich-text .label {
  flex: none;
}

.detail-rich-text .rich-text-body {
  padding: 16px 18px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
}

.muted {
  color: #94a3b8;
}
</style>
