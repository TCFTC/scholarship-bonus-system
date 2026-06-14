
<script setup>
/**
 * @description 详情页操作按钮
 */
import { inject } from 'vue'

let { payButtons, payLoading, hasBuyInput, buynumber, shopEvent, actionButtons, actionEvent } =
  inject('detail')

const iconMap =
  typeof ElementPlusIconsVue !== 'undefined'
    ? ElementPlusIconsVue
    : window.ElementPlusIconsVue || {}

function resolveIcon(name) {
  if (!name) return null
  return iconMap[name] || null
}
</script>
<template>
  <div class="detailbutton-wrapper">
    <!-- 购物按钮 -->
    <div class="btn-list" v-loading="payLoading">
      <el-input-number v-if="hasBuyInput" v-model="buynumber" :min="1" :step="1" :precision="0" />
      <el-button
        v-for="item in payButtons"
        :key="item.key"
        :data-key="item.key"
        @click="shopEvent(item.key)"
      >
        <el-icon v-if="resolveIcon(item.iconName)" class="btn-icon">
          <component :is="resolveIcon(item.iconName)" />
        </el-icon>
        {{ item.title }}
      </el-button>
    </div>

    <!-- 操作按钮 -->
    <div class="btn-list" v-if="actionButtons.length">
      <el-button
        v-for="item in actionButtons"
        :key="item.key"
        :data-key="item.key"
        @click="actionEvent(item)"
      >
        <el-icon v-if="resolveIcon(item.iconName)" class="btn-icon">
          <component :is="resolveIcon(item.iconName)" />
        </el-icon>
        {{ item.title }}
      </el-button>
    </div>
  </div>
</template>
<style>
.detailbutton-wrapper {
  .btn-list {
    display: flex;
    flex-wrap: wrap;
    padding-top: 10px;
    gap: 8px;
  }
  .btn-icon {
    margin-right: 4px;
  }
  .el-button + .el-button {
    margin-left: 0;
    font-size: inherit;
  }
  .el-button {
    border-radius: var(--el-border-radius-base);
    font-size: inherit;
  }

  /* 添加到购物车 */
  .el-button[data-key='cartBtn'] {
    border: 0;
    background: var(--btn-bg-color-);
    color: #fff;
  }
  .el-button[data-key='cartBtn']:hover {
    background: var(--btn-bg-hover-color-);
  }
  /* 立即购买 */
  .el-button[data-key='buyBtn'] {
    border: 0;
    background: #51a2ee;
    color: #fff;
  }
  .el-button[data-key='buyBtn']:hover {
    background: #3480c6;
  }
  /* 积分兑换 */
  .el-button[data-key='jfBtn'] {
    border: 0;
    background: #4dd9ce;
    color: #fff;
  }
  .el-button[data-key='jfBtn']:hover {
    background: #2fb4aa;
  }
  /* 修改 */
  .el-button[data-key='edit'] {
    border: 0;
    background: #4fd69b;
    color: #fff;
  }
  .el-button[data-key='edit']:hover {
    background: #2fb47a;
  }
  /* 删除*/
  .el-button[data-key='remove'] {
    border: 0;
    background: #d64f50;
    color: #fff;
  }
  .el-button[data-key='remove']:hover {
    background: #b43839;
  }
  /* 私聊 */
  .el-button[data-key='chat'] {
    border: 0;
    background: #7164da;
    color: #fff;
  }
  .el-button[data-key='chat']:hover {
    background: #4c3eb2;
  }
  /* 跨表 */
  .el-button[data-key='crossTable_0'],
  .el-button[data-key='crossTable_1'],
  .el-button[data-key='crossTable_2'],
  .el-button[data-key='objectionAppeal'] {
    border: 0;
    background: #dd9d36;
    color: #fff;
  }
  .el-button[data-key='crossTable_0']:hover,
  .el-button[data-key='crossTable_1']:hover,
  .el-button[data-key='crossTable_2']:hover,
  .el-button[data-key='objectionAppeal']:hover {
    background: #b88128;
  }
  /* 重置投票 */
  .el-button[data-key='resetVote'] {
    border: 0;
    background: #64748b;
    color: #fff;
  }
  .el-button[data-key='resetVote']:hover {
    background: #475569;
  }
  /* 审核 */
  .el-button[data-key='auditStatus'] {
    border: 0;
    background: #f78138;
    color: #fff;
  }
  .el-button[data-key='auditStatus']:hover {
    background: #d6621a;
  }
}
</style>
