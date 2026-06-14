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
import { inject, onUnmounted, ref } from 'vue'
import { useIntersectionObserver } from '@vueuse/core'
import dayjs from 'dayjs'

let { data, hideHeader } = defineProps(['data', 'hideHeader'])
let { detailEvent, moreEvent } = inject('start')

const boxRef = ref(null)
const animateClass = ref('')
// 元素可见时，增加动画
let { stop: aboutusStop } = useIntersectionObserver(
  boxRef,
  ([{ isIntersecting }]) => {
    if (isIntersecting) {
      // 这里修改 动画，https://animate.style/
      animateClass.value = 'animate__animated animate__fadeInUp'

    }
    //else {
      //animateClass.value = ''
    //}
  },
  // 0.01 目标元素与视口的交叉比例达到 ‌1%‌ 时触发回调函数
  { threshold: 0 }
)
onUnmounted(() => {
  aboutusStop()
})
</script>

<template>
  <div class="goods-6" ref="boxRef">

    <div class="title">
      <div class="subtitle">{{ data.subtitle }}</div>
      <div class="title">{{ data.comments }}</div>
      <i></i>
    </div>

    <div class="content" >

      <div class="item" v-for="item in data.list" :key="item.id" @click="detailEvent(data.tableName, item.id)">
        <div class="img-box" v-if="item.img"><img :src="item.img" /></div>
        <div class="info-box">
          <div class="text" v-for="title in item.titles">{{ title }}</div>
          <div class="price" v-if="item.price !== undefined">￥ {{ item.price }}</div>
          <div class="user" v-if="item.user !== undefined"><span>发布人:</span><span>{{ item.user }}</span></div>
          <div class="time"><span>发布时间:</span><span>{{ dayjs(item.addtime).format('YYYY-MM-DD') }}</span></div>
          <div class="other" v-if="item.thumbsUpCount !== undefined"><span>点赞:</span><span>{{ item.thumbsUpCount }}</span></div>
          <div class="other" v-if="item.storeupCount !== undefined"><span>收藏:</span><span>{{ item.storeupCount }}</span></div>
          <div class="other" v-if="item.clickCount !== undefined"><span>查看:</span><span>{{ item.clickCount }}</span></div>
          <div class="other" v-if="item.browseduration !== undefined"><span>时长:</span><span>{{ item.browseduration }}</span></div>
        </div>
      </div>

    </div>
    <div class="more" @click="moreEvent(data.tableName)">查看更多</div>
  </div>
</template>

<style>
.goods-6 {
  width: 100%;
  margin:0 auto 20px;
  padding: 30px 0 20px;
  background: url() fixed no-repeat center top / cover;
  position:relative;
  color:#999;
  font-size:14px;
  text-align:center;
}

.goods-6 .more{
  width:auto;
  display: inline-block;
  background:#eee;
  color:#555;
  border:0;
  border-radius: 5px;
  height: 32px;
  line-height: 32px;
  padding: 0 20px;
  cursor: pointer;
}
.goods-6 .more:hover{
  background: var(--btn-bg-color-); 
  color:#fff;
}

.goods-6 .content {
  width: 100%;
  height: auto;
  padding: 20px 10%;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 30px;
}
.goods-6 .content .item {
  width: 100%;
  height: auto;
  background:#fff;
  padding: 0px;
  border: 0px solid #eee;
  cursor: pointer;
  position: relative;
  border-radius: 6px;
}
.goods-6 .content .item .img-box {
  width: 100%;
  height: 200px;
  overflow: hidden;
  position: relative;
  border-radius: 0px 0px 0 0;
}
.goods-6 .content .item .img-box img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  transition: transform 0.3s linear;
}
.goods-6 .content .item:hover .img-box img {
  transform: scale(1.05);
}
.goods-6 .content .item .info-box {
	width:100%;
	height:auto;
	text-decoration:none;
	cursor:pointer;
	text-indent:1em;
	line-height:24px;
	/*初始化隐藏多余文字*/
	white-space:nowrap;
	overflow:hidden;
	text-overflow:ellipsis;
	background:none;
	/* 背景变灰 */
	transition:all 0.6s;
}

.goods-6 .content .item .info-box .text {
  width:100%;
  font-size: 16px;
  color: #333;
  font-weight: 500;
  margin-bottom: 0px;
}
.goods-6 .content .item:hover .info-box .text {
}
.goods-6 .content .item .info-box .price {
  width:100%;
  font-size: 16px;
  color: #e72c59;
  font-weight: 600;
  margin-bottom: 0px;
}
.goods-6 .content .item .info-box .user{
  width:100%;
  margin: 0 0 0px;
 }
 .goods-6 .content .item .info-box .time{
  width:100%;
  margin: 0 0 0px;
 }
.goods-6 .content .item .info-box .other {
  margin: 0 6px 0px 0;
  display: inline-block;
}
</style>