<script setup>
import '@/style/top.scss'

import { ref, shallowRef, watch, watchEffect, defineAsyncComponent, provide, computed, onMounted, onBeforeUnmount } from 'vue'
import { stripHtml } from '@/utils/stripHtml'
import { useRouter, useRoute } from 'vue-router'

import Custom from './Custom.vue'
import HeaderTitle from './HeaderTitle.vue'
import LayoutContent from './LayoutContent.vue'
import LayoutBanner from './LayoutBanner.vue'
import LayoutFooter from './LayoutFooter.vue'
import LayoutMenu from './LayoutMenu.vue'
import Notice from './Notice.vue'
import NotificationBell from './NotificationBell.vue'
import RoleMenu from './RoleMenu.vue'
import Weather from './Weather.vue'
import AIChat from '@/components/AIChat.vue'

import projectConfig from '@/utils/project'
import { getPageTitle } from '@/utils/pageTitle'
import base from '@/utils/base'
import { connect, disconnect } from '@/utils/notificationSocket'
import axios from 'axios'
import { getOptionAPI } from '@/api/common'
import { getDetailAPI, updateAPI, getPageAPI } from '@/api/list'
import { getBannerAPI, getSystemNoticeBannersAPI } from '@/api/front'
import { getFirstFilePath } from '@/utils/getFilePath'
import { isAuth } from '@/utils/auth'
import { useUserInfo } from '@/store'

const router = useRouter()
const route = useRoute()

const pageTitle = computed(() => getPageTitle(route))

// ----------------------------------
// ---------- 角色菜单 ---------------
// ----------------------------------
const roleMenus = ref([])
const userInfoStore = useUserInfo()
let userName = computed(() => userInfoStore.userInfo.username)
let userAvatar = computed(() => userInfoStore.userInfo.avatar)
let isLogin = computed(() => userInfoStore.userInfo.isLogin)
function getUserMenus(isLogin) {
  if (!isLogin) {
    roleMenus.value = []
    return
  }

  let menus = [
    {
      key: 'center',
      url: '/index/center',
      icon: 'UserFilled',
      label: '个人中心',
      action: () =>{
        router.push('/index/center')
      }
    },
    {
      key: 'logout',
      icon: 'Back',
      label: '退出登录',
      action: () =>{
        // 前端登出
        userInfoStore.logOut()
        localStorage.removeItems()
        router.push('/login')
      }
    },
  ]
  roleMenus.value = menus
}
// 角色菜单点击事件
let roleMenuEvent = key => {
  let menu = roleMenus.value.find(menu => menu.key == key)
  menu.action()
}
watch(
  () => userInfoStore.userInfo.isLogin,
  isLogin => {
    getUserMenus(isLogin)
  },
  { immediate: true }
)
// 登录
function loginEvent() {
  router.push('/login')
}

// ----------------------------------
// --------- 页面菜单 ----------------
// ----------------------------------
const menus = ref([
  {
    label: '首页',
    url: '/index/home',
  },
  {
    label: '综合排名',
    url: '/index/comprehensiveRanking',
  },
  {
    label: '考试成绩',
    url: '/index/examScore',
  },
  {
    label: '申请信息',
    url: '/index/applicationInfo',
  },
  {
    label: '评议投票',
    url: '/index/reviewVote',
  },
  {
    label: '评定结果',
    url: '/index/evaluationResult',
  },
  {
    label: '班级公告',
    url: '/index/classAnnouncement',
  },
  {
    label: '奖助学金项目',
    url: '/index/businessInfo',
  },
  {
    label: '公示与备案',
    url: '/index/publicityView',
  },
  {
    label: '奖金发放',
    url: '/index/bonusDistribution',
  },
])
// 提取二级菜单
getSubMenus()
async function getSubMenus() {
  let list = JSON.parse(JSON.stringify(menus.value))
  // 判断是否有分类 --> 添加二级菜单
  for (let index = 0; index < list.length; index++) {
    const item = list[index]

    let { refTable, refColumn, columnName } = item
    if (refTable && refColumn) {
      let res = await getOptionAPI(refTable, refColumn)

      // 添加children字段
      item.children = res.data.map(i => {
        return {
          // 拼接query参数
          url: item.url + '?' + columnName + '=' + i,
          label: i,
        }
      })
    }
  }

  menus.value = list
}

function clickEvent(item) {
  if (!item?.url) return
  const [path, queryString] = item.url.split('?')
  if (queryString) {
    const query = Object.fromEntries(new URLSearchParams(queryString))
    router.push({ path, query })
  } else {
    router.push(path)
  }
}


// ----------------------------------
// ---------- 公告 ----------------
// ----------------------------------
const noticeContent = ref('')
getNotice()
async function getNotice() {
  try {
    const res = await getSystemNoticeBannersAPI()
    const list = res?.data || []
    if (!list.length) {
      noticeContent.value = ''
      return
    }
    noticeContent.value = list
      .map(item => {
        const c = item?.content
        return typeof c === 'string' ? c : (c != null ? String(c) : '')
      })
      .filter(Boolean)
      .join('　｜　')
  } catch (e) {
    noticeContent.value = ''
  }
}
const hasSystemNotice = computed(() => !!stripHtml(noticeContent.value))

// ----------------------------------
// ---------- 轮播图 ----------------
// ----------------------------------
const banners = ref([])
const showBanner = computed(() => {
  let path = route.path
  let hasPicture = banners.value.length

  return hasPicture && (path == '/index/home' || true)
})
getBanners()
async function getBanners() {
  let res = await getBannerAPI()
  res.data.list.forEach(item => {
    item.picture = getFirstFilePath(item.value)
  })
  banners.value = res.data.list
}
// 轮播图点击跳转
function bannerEvent(item) {

  let { url } = item
  if (!url) {
    return
  }

  if (url.startsWith('/')) {
    // 本项目内链
    router.push(url)
  } else {
    // 外链
    // 是否有http , https域名
    !/^http:\/\/|https:\/\//.test(url) && (url = 'https://' + url)

    window.open(url, '_blank')
  }
}




// ----------------------------------
// ------------ 底部 ----------------
// ----------------------------------
const footerContent = ref('')


// ----------------------------------
// ---------- 通知WebSocket ----------
// ----------------------------------
function handleNotification(data) {
  const type = data.type
  const content = data.content || data.message || ''
  const title = data.title || ''

  if (type === 'NEW_RECORD') {
    const table = data.table || ''
    const notifyTitle = title
      ? `您的${table}申请有新的审核进展`
      : `您的申请有新的进展`
    ElNotification({
      title: '申请动态',
      message: notifyTitle,
      type: 'info',
      duration: 6000,
    })
  } else if (type === 'BONUS_GRANTED' || type === 'FINAL_AUDIT_TO_STUDENT') {
    ElNotification({
      title: '奖学金通知',
      message: content,
      type: 'success',
      duration: 8000,
    })
  } else if (type === 'BANK_INFO') {
    ElNotification({
      title: '温馨提示',
      message: content,
      type: 'warning',
      duration: 8000,
    })
  } else if (type === 'OBJECTION_CHAT') {
    window.dispatchEvent(new CustomEvent('objection-chat-message', { detail: data }))
    ElNotification({
      title: '异议申诉',
      message: '辅导员回复了您的消息',
      type: 'info',
      duration: 4000,
    })
  } else if (type === 'COUNSELOR_REVIEW_TO_STUDENT' || type === 'ACADEMIC_REVIEW_TO_STUDENT') {
    ElNotification({
      title: '审核结果通知',
      message: content || `您的${data.table || ''}申请有新的审核结果`,
      type: 'info',
      duration: 6000,
    })
  } else {
    ElNotification({
      title: '系统消息',
      message: content,
      type: 'info',
      duration: 5000,
    })
  }
}

onMounted(() => {
  const sessionTable = localStorage.getItem('sessionTable')
  if (sessionTable) {
    let userId = null
    if (sessionTable === 'student') {
      try {
        const userForm = JSON.parse(localStorage.getItem('userForm') || '{}')
        userId = userForm.studentNo || userForm.studentNumber || null
      } catch (e) {}
    }
    connect(sessionTable, handleNotification, userId)
  }
})

onBeforeUnmount(() => {
  disconnect()
})


provide('pageTitle', pageTitle)

provide('header', {

  noticeContent,
  pageTitle,

  isLogin,
  roleMenus,
  userName,
  userAvatar,
  roleMenuEvent,
  loginEvent,

  banners,
  showBanner,
  bannerEvent,

  menus,
  clickEvent,

  footerContent,
})
</script>

<template>
  <div class="layout-page" :class="{ 'has-system-notice': hasSystemNotice }">
    
    <div class="header-wrapper">
      <HeaderTitle />
      <LayoutMenu />
      <Weather />
      <NotificationBell />
      <RoleMenu />
    </div>
    <Notice />
    <LayoutBanner v-if="showBanner" />
    <LayoutContent />
    <LayoutFooter />
    <Custom />
      


    <!-- 滚动到顶部 -->
    <el-backtop :right="100" :bottom="100" />

    <!-- AI智能助手 -->
    <AIChat />

  </div>
</template>
