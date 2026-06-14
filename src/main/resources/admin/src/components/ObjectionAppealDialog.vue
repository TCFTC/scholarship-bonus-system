<script setup>
/**
 * 异议申诉对话弹窗（复用嵌入式聊天组件）
 */
import ObjectionChatPanel from '@/components/ObjectionChatPanel.vue'

defineOptions({ inheritAttrs: false })

const visible = defineModel()
const props = defineProps({
  data: {
    type: Object,
    default: () => ({}),
  },
})

const objectionRow = () => props.data?.objectionRow
</script>

<template>
  <div class="objection-appeal-dialog" v-if="objectionRow()">
    <div class="appeal-head">
      <h4>{{ objectionRow().title }}</h4>
      <p class="appeal-meta">
        学生：{{ objectionRow().studentName }}（{{ objectionRow().studentNo }}）
        <span v-if="objectionRow().auditStatus"> · {{ objectionRow().auditStatus }}</span>
      </p>
    </div>
    <ObjectionChatPanel v-if="visible" :objection="objectionRow()" />
  </div>
</template>

<style lang="scss" scoped>
.objection-appeal-dialog {
  min-height: 320px;
}
.appeal-head {
  margin-bottom: 12px;
  h4 {
    margin: 0 0 4px;
    font-size: 16px;
  }
}
.appeal-meta {
  margin: 0;
  font-size: 13px;
  color: #64748b;
}
</style>
