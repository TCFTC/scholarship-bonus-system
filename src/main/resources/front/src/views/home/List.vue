<script setup>
/**
 * @description 列表
 *
 * data.title 标题
 * data.subtitle 副标题
 * data.tableName 表名
 * data.list 单个列表的数据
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
 * hideHeader 隐藏头部
 * detailEvent 点击详情事件
 * moreEvent 更多事件
 */
import { inject, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import dayjs from 'dayjs'
import Swiper from 'swiper'
import { Autoplay, Pagination } from 'swiper/modules'
import 'swiper/css'
import 'swiper/css/pagination'

let { data, hideHeader } = defineProps(['data', 'hideHeader'])
let { detailEvent, moreEvent } = inject('start')
let mySwiper = null
let swiperRef = ref()
let paginationRef = ref()
onMounted(() => {
  mySwiper = new Swiper(swiperRef.value, {
    modules: [Autoplay, Pagination],
    autoplay: true, //启动自动切换
    slidesPerView: 4,
    spaceBetween: 30,
    pagination: {
      el: paginationRef.value,
      clickable: true,
    },
    observer: true,
    observeParents: true,
  })
})
onBeforeUnmount(() => {
  mySwiper && mySwiper.destroy()
  mySwiper = null
})
</script>

<template>
  <div class="goods-8">
    <div class="title">
      <div class="subtitle">{{ data.subtitle }}</div>
      <div class="title">{{ data.comments }}</div>
      <i></i>
    </div>

    <div class="content">
      <div class="swiper mySwiper" ref="swiperRef">
        <div class="swiper-wrapper">
          <div class="swiper-slide" v-for="item in data.list" :key="item.id">
            <div class="item" @click="detailEvent(data.tableName, item.id)">
              <div class="img-box"><img :src="item.img" /></div>
              <div class="info-box">
                <div class="text" v-for="title in item.titles">{{ title }}</div>
                <div class="price" v-if="item.price !== undefined">￥ {{ item.price }}</div>
                <div class="user" v-if="item.user !== undefined">
                  <span>发布人:</span>
                  <span>{{ item.user }}</span>
                </div>
                <div class="time">
                  <span>发布时间:</span>
                  <span>{{ dayjs(item.addtime).format('YYYY-MM-DD') }}</span>
                </div>
                <div class="other" v-if="item.thumbsUpCount !== undefined">
                  <span>点赞:</span>
                  <span>{{ item.thumbsUpCount }}</span>
                </div>
                <div class="other" v-if="item.storeupCount !== undefined">
                  <span>收藏:</span>
                  <span>{{ item.storeupCount }}</span>
                </div>
                <div class="other" v-if="item.clickCount !== undefined">
                  <span>查看:</span>
                  <span>{{ item.clickCount }}</span>
                </div>
                <div class="other" v-if="item.browseduration !== undefined">
                  <span>时长:</span>
                  <span>{{ item.browseduration }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="swiper-pagination" ref="paginationRef"></div>
      </div>
    </div>

    <div class="more" @click="moreEvent(data.tableName)">查看更多</div>
  </div>
</template>

<style>
.goods-8 .swiper {
  width: 100%;
  height: 100%;
  padding: 0 0 35px;
}
.goods-8 .swiper-slide {
  width: 100%;
  text-align: center;
  font-size: 18px;
  height: calc((100% - 30px) / 1) !important;
  display: flex;
  justify-content: center;
  align-items: center;
}
/*自定义分页器样式*/
.swiper-pagination span {
  width: 10px;
  height: 10px;
  background: var(--btn-bg-color-);
}

.goods-8 {
  width: 100%;
  margin: 0 auto 20px;
  padding: 30px 0 20px;
  background: url() fixed no-repeat center top / cover;
  position: relative;
  color: #999;
  font-size: 14px;
  text-align: center;
}
.goods-8 .content {
  width: 100%;
  height: auto;
  padding: 20px 10%;
  margin: 0 auto;
}
.goods-8 .content .item {
  width: 100%;
  height: auto;
  background: #fff;
  padding: 0px;
  border: 0px solid #eee;
  cursor: pointer;
  position: relative;
  border-radius: 6px;
}
.goods-8 .content .item .img-box {
  width: 100%;
  height: 200px;
  overflow: hidden;
  position: relative;
  border-radius: 0px 0px 0 0;
}
.goods-8 .content .item .img-box img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  transition: transform 0.3s linear;
}
.goods-8 .content .item:hover .img-box img {
  transform: scale(1.05);
}
.goods-8 .content .item .info-box {
  width: 100%;
  height: auto;
  text-decoration: none;
  cursor: pointer;
  line-height: 24px;
  transition: all 0.6s;
  font-size: 14px;
}

.goods-8 .content .item .info-box .text {
  width: 100%;
  font-size: 16px;
  color: #333;
  font-weight: 500;
  margin-bottom: 0px;
}
.goods-8 .content .item:hover .info-box .text {
}
.goods-8 .content .item .info-box .price {
  width: 100%;
  font-size: 16px;
  color: #e72c59;
  font-weight: 600;
  margin-bottom: 0px;
}
.goods-8 .content .item .info-box .user {
  width: 100%;
  margin: 0 0 0px;
}
.goods-8 .content .item .info-box .time {
  width: 100%;
  margin: 0 0 0px;
}
.goods-8 .content .item .info-box .other {
  margin: 0 6px 0px 0;
  display: inline-block;
}

.goods-8 .more {
  width: auto;
  display: inline-block;
  background: #eee;
  color: #555;
  border: 0;
  border-radius: 5px;
  height: 32px;
  line-height: 32px;
  padding: 0 20px;
  cursor: pointer;
}
.goods-8 .more:hover {
  background: var(--btn-bg-color-);
  color: #fff;
}
</style>
