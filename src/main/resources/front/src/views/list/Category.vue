
<script setup>
/**
 * @description 分类
 * @param { Array } list_category 列表
 * @param { String } act_category 激活
 * @param { Function } categoryEvent 点击事件
 */
import { inject } from 'vue'
let { list_category, act_category, categoryEvent } = inject('listFront')
</script>

<template>
  <div class="category-view">
    <h3 class="bgColor">栏目分类</h3>
    <div class="item" :class="{ act: act_category == '' }" @click="categoryEvent('')">全部</div>
    <div
      v-for="item in list_category"
      :key="item"
      class="item"
      :class="{ act: act_category === item }"
      @click="categoryEvent(item)"
    >
      {{ item }}
    </div>
  </div>
</template>

<style>
.category-view {
  width:100%;
  display: flex;
  flex-wrap: wrap;
  padding: 0px;
  margin:0 0 20px;
  background:#fff;
  border:0px solid #ddd;

  .bgColor {
    width:100%;
    background: #767FBA;
    padding: 10px 20px;
    border-radius: 4px 4px 0 0;
    font-weight: normal;
    color: #fff;
    font-size: 16px;
    border-bottom: 1px solid #000;
  }

  .item {
    width:100%;
    cursor: pointer;
    display: block;
    background: #222;
    border-bottom: 1px solid #000;
    border-top: 1px solid #333;
    padding: 5px 20px;
    color:#fff;

    &:hover {
      color: var(--btn-bg-color-);
      background: #323232;
    }
  }
  .act {
      color: var(--btn-bg-color-);
      background: #323232;
  }
}
</style>

  