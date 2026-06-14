
<script setup>
/**
 * @description 商品属性
 */
import { inject } from 'vue'

let { detailColumns, data } = inject('detail')
</script>
<template>
  <div class="detail-list">
    <div class="item" v-for="column in detailColumns" :key="column.columnName">
      <component
        :key="column.columnName"
        :is="column.detail_type"
        :column="column"
        :data="data"
        :value="data[column.columnName]"
        :label="column.comments"
      />
    </div>
  </div>
</template>

<style>
/* 商品详情 */
.detail-list {
  margin-top: 0px;
  background: #fff;
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 0px;
  border-radius: 0px;
}
/* 盒子 */
.detail-list .item {
  border-bottom: 1px solid #eee;
  padding: 10px 12px;
}

.detail-list .item:has(.detail-rich-text) {
  border-bottom: none;
  padding: 12px 0 4px;
}
/* 文本 */
.detail-list .item .label {
  color: #999;
  margin-right: 20px;
  font-size: inherit;
}
/* 标题 */
.detail-list .item .detail-title {
  display: flex;
  justify-content: space-between;
}
.detail-list .item .detail-title .title {
  font-weight: 600;
}
/* 价格 */
.detail-list .item .detail-price .price {
  color: #f56c6c;
  font-weight: 600;
  font-size: 18px;
}
/* 收藏 */
.detail-list .item .detail-title .storeup {
  color: var(--btn-bg-color-);
  cursor: pointer;
}
 /* 倒计时 */
.detail-list .item .detail-reverseTime {
    display: flex;
}
 /* 下载 */
.detail-list .item .detail-text a{
    font-size: inherit;  
}
 /* 审核状态 */
.detail-list .item .detail-text .el-tag{
    height:auto;
    padding:5px 10px;
    font-size: inherit;  
}
</style>

  