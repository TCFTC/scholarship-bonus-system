<script setup>
/**
 * @description 个人信息
 *
 * infoList 数据列表
 * item.label 名称
 * item.value 值
 *
 * userAvatar 头像
 */
import { inject } from 'vue'

let { infoList, userAvatar } = inject('center')
</script>

<template>

  <div class="centerinfo">
    <div class="title2">
      <div class="title">我的菜单<i></i></div>
    </div>
    <div class="centerinfo-inner">
      <!-- 头像 -->
      <div className="avatar">
        <img className="img" :src="userAvatar" draggable="false" />
      </div>

      <!-- 其它信息 -->
      <div class="info-list">
        <div v-for="(item, index) in infoList" :key="index" class="info-item">
          <span class="label">{{ item.label }}:</span>
          <span class="value">{{ item.value }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style>
.centerinfo{
  width: 100%;
  padding:0;
  background: #fff;
  border:0px solid #e4e4e4;
  border-top: 2px solid #767FBA;
  font-size: 14px; 
  color:#999;
  margin:20px 0 0;
}
.title2 .title{
    background:#eee;
    padding: 10px 15px;
    font-size: 16px;
    color:#333;
}
.centerinfo-inner {
    width: 100%;
    border: 1px solid #e4e4e4;
    border-top: none;
    overflow: hidden;
    padding: 10px;
    display: flex;
    flex-direction: column;

  .avatar {
    text-align: center;
    margin-bottom: 20px;

    .img {
      width: 100px;
      height: 100px;
      border-radius: 50%;
      object-fit: cover;
    }
  }

  .info-list {
    display: flex;
    flex-wrap:wrap;
    align-items: center;
    justify-content: space-between;

    .info-item {
      width: 100%;
      height: auto;
      padding: 0 0 10px;
      display:inline-block;
      margin:0px;

      .label {
        color: #999;
      }

      .value {
        margin-left: 10px;
      }
    }
  }
}
</style>