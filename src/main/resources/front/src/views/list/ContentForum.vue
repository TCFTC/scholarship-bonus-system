
  <script setup>
/**
 * @description 论坛的列表
 *
 * data.title 标题
 * data.subtitle 副标题
 * data.tableName 表名
 * data.list 列表的数据
 *
 * item.picture 图片
 * item.titles 标题列表,可能多个标题
 * item.img 价格,可能没有 undefined判断
 * item.user 发布人,可能没有 undefined判断
 * item.addtime 发布时间
 * item.thumbsUpCount 点赞,可能没有 undefined判断
 * item.storeupCount 收藏,可能没有 undefined判断
 * item.clickCount 查看量,可能没有 undefined判断
 * item.browseduration 浏览时长,可能没有 undefined判断
 *
 * item.introduction 简介
 *
 * detailEvent 点击详情事件
 */
import { inject } from 'vue'
import dayjs from 'dayjs'

let { data } = defineProps(['data'])
let { detailEvent } = inject('start')
</script>

<template>
  <div class="forumlist-default">
    <div class="item" v-for="item in data.list" :key="item.id" @click="detailEvent(data.tableName, item.id)">
      <div class="img-box" v-if="item.img"><img :src="item.img" /></div>
      <div class="info-box">
        <div v-for="title in item.titles" class="text">{{ title }}</div>
        <div v-if="item.introduction !== undefined" class="introduction">{{ item.introduction }}</div>
        <div v-if="item.user !== undefined" class="user">
          <span>发布人:</span>
          <span>{{ item.user }}</span>
        </div>
        <div class="other">
          <span>发布时间:</span>
          <span>{{ dayjs(item.addtime).format('YYYY-MM-DD') }}</span>
        </div>
        <div v-if="item.thumbsUpCount !== undefined" class="other">
          <span>点赞:</span>
          <span>{{ item.thumbsUpCount }}</span>
        </div>
        <div v-if="item.storeupCount !== undefined" class="other">
          <span>收藏:</span>
          <span>{{ item.storeupCount }}</span>
        </div>
        <div v-if="item.clickCount !== undefined" class="other">
          <span>查看:</span>
          <span>{{ item.clickCount }}</span>
        </div>
        <div v-if="item.browseduration !== undefined" class="other">
          <span>时长:</span>
          <span>{{ item.browseduration }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style>
.forumlist-default{
  width:100%;
  background:#fff;
  margin: 0 auto;
  height: auto;
  padding: 20px;
  margin: 0;
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-start;
  align-items: flex-start;
  gap: 20px;

  .header {
    width: 100%;
    display: flex;
    justify-content: center;
    align-items: center;
    position: relative;
    flex-direction: column;
    &::before {
      content: '';
      width: 100%;
      height: 1px;
      background: #ddd;
      position: absolute;
      top: 25px;
    }
    .title {
      font-size: 28px;
      color: #0071bf;
      padding: 0 50px;
      margin: 0 0 10px;
      background: #fff;
      z-index: 3;
      font-weight: 600;
    }
    .subtitle {
      font-size: 18px;
      color: #ccc;
      padding: 0 20px;
      margin: 0;
      background: #fff;
      z-index: 2;
    }
    .more {
      position: absolute;
      right: 20px;
      bottom: 0;
    }
  }
  .item {
    flex: 0 0 auto;
    width: calc(100% - 0px);
    height: auto;
    padding: 0 10px 10px;
    border-bottom: 1px solid #eee;
    position: relative;
    cursor: pointer;
    transition: boxShadow 0.3s linear, transform 0.3s linear;
    display:flex;
    background:#fff;

    &:hover {
      box-shadow: 0px 0px 0px 0px rgba(0, 0, 0, 0.3);
      transform: translateY(5px);
    }
  }
  .img-box {
    overflow: hidden;
    margin: 0 20px 0 0;

    img {
      width: 60px;
      height: 60px;
      border-radius: 100%;
      object-fit: cover;
    }
  }
  .info-box {
    width: 100%;
    height: auto;
    margin: 0;
    padding: 0;
    flex:1;

    .text {
      color: #000000;
      font-size: 16px;
      font-weight: 600;
      margin: 10px 0;
    }
    .price {
      color: #e72c59;
      font-size: 16px;
      font-weight: 600;
      margin: 10px 0;
    }
    .introduction {
      color: #787878;
      font-size: 14px;
      display: -webkit-box;
      -webkit-box-orient: vertical;
      -webkit-line-clamp: 3;
      overflow: hidden;
      text-overflow: ellipsis;
      margin-bottom: 6px;
    }
    .user,
    .other {
      color: #787878;
      font-size: 12px;
      margin: 0 12px 6px 0;
      display: inline-block;
      gap: 6px;
    }
  }
}
</style>
