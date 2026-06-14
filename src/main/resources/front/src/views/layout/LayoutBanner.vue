<script setup>
/**
 * @description swiper 弹性切换
 *
 * banners 轮播图列表
 * item.pictrue 图片
 *
 * bannerEvent 轮播图点击事件
 * showBanner 当前页面是否显示轮播图
 */
import { inject, onBeforeUnmount, onMounted, ref } from 'vue'
import Swiper from 'swiper'
import { Autoplay, Navigation, Pagination } from 'swiper/modules'
import 'swiper/css'
import 'swiper/css/navigation'
import 'swiper/css/pagination'

let { banners, bannerEvent, showBanner } = inject('header')
let mySwiper = null
let swiperRef = ref()
let paginationRef = ref()
let nextRef = ref()
let preRef = ref()
onMounted(() => {
  mySwiper = new Swiper(swiperRef.value, {
    modules: [Autoplay, Navigation, Pagination],
    autoplay: true, //启动自动切换
    speed: 2000, //切换速
    loop: false, //开启循环
    spaceBetween: 30, //每个间距是多少
    effect: 'slide', //切换效果
    direction: 'horizontal', //滑动方向，可设置为水平方向切换 horizontal 或垂直方向切换 vertical
    navigation: {
      nextEl: nextRef.value, //设置前进按钮
      prevEl: preRef.value, //设置后退按钮
    },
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
  <div v-if="showBanner" class="banner-wrapper">
    <div class="swiper mySwiper" ref="swiperRef">
      <div class="swiper-wrapper">
        <div class="swiper-slide" v-for="item in banners" :key="item.id"><img :src="item.picture" @click="bannerEvent(item)" draggable="false" /></div>
      </div>
      <div class="swiper-button-next" ref="nextRef"></div>
      <div class="swiper-button-prev" ref="preRef"></div>
      <div class="swiper-pagination" ref="paginationRef"></div>
    </div>
  </div>
</template>

<style>
.banner-wrapper {
  .swiper {
    width: 100%;
    height: 360px;
    position: relative;
  }
  .swiper-slide {
    background-position: center;
    background-size: cover;
  }
  .swiper-slide img {
    display: block;
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
  .swiper-wrapper {
    transition: 2s cubic-bezier(0.68, -0.4, 0.27, 1.34) 0.2s; /* 通过改变animation-timing-function 制作弹性切换效果 */
  }

  /*箭头样式*/
  .swiper-button-prev {
    color: var(--btn-bg-color-);
    left:10%;
  }
  .swiper-button-next {
    color: var(--btn-bg-color-);  
    right:10%;
  }
  
  /*自定义分页器样式*/
  .swiper-pagination span {
    width: 12px;
    height: 12px;
    background: var(--btn-bg-color-);
  }
}
</style>

