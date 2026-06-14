/**
 * @description: 路由页面列表
 */

const routes = [
  {
    path: "/",
    redirect: "/index/home",
  },  
  {
    path: '/index',
    component: () => import('@/views/layout/layout.vue'),  
    children: [
      {
        path: 'home',
        component: () => import('@/views/home/home.vue'),
      },
      {
        path: 'center',
        component: () => import('@/views/center/center.vue'),
      },
      {
        path: 'storeup',
        component: () => import('@/views/storeup/storeUp.vue'),       
      },
      {
        path: 'discussreviewVote',
        component: () => import('@/views/discuss/DiscussPage.vue'),
        meta: {
          title: '评议投票评论',
        },
      },
      {
        path: 'discussbusinessInfo',
        component: () => import('@/views/discuss/DiscussPage.vue'),
        meta: {
          title: '奖助学金项目评论',
        },
      },
      {
        path: 'publicityView',
        component: () => import('@/views/publicity/PublicityStudentPage.vue'),
        meta: {
          title: '公示与备案',
        },
      },
      {
        path: ':tableName(\\w+)Detail',
        component: () => import('@/views/detail/detail.vue'),
        props: route => ({ tableName: route.params.tableName }),
        meta: {
          title: '详情',
        },
      },
      {
        path: ':tableName(\\w+)',
        component: () => import('@/views/list/list.vue'),
        props: route => ({ tableName: route.params.tableName }),
        meta: {
          title: '列表',
        },
      },            
    ],
  },
  {
    path: "/login",
    component: () => import("@/views/login/login.vue"),
  },
  {
    path: "/register",
    component: () => import("@/views/register/register.vue"),
  },
  {
    path: "/forgetPassword",
    component: () => import("@/views/forgetPassword.vue"),
  },
  {
    path: "/:pathMatch(.*)*",
    component: () => import("@/views/404.vue"),
  },
]


export default routes