import { createRouter, createWebHistory } from 'vue-router'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

/**
 * 路由配置
 * 定义应用的所有路由
 */
const routes = [
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      // 团长管理
      {
        path: 'leader',
        name: 'Leader',
        redirect: '/leader/list',
        meta: { title: '团长管理', icon: 'User' },
        children: [
          {
            path: 'list',
            name: 'LeaderList',
            component: () => import('@/views/leader/list.vue'),
            meta: { title: '团长列表' }
          },
          {
            path: 'audit',
            name: 'LeaderAudit',
            component: () => import('@/views/leader/audit.vue'),
            meta: { title: '团长审核' }
          }
        ]
      },
      // 社区管理
      {
        path: 'community',
        name: 'Community',
        component: () => import('@/views/community/index.vue'),
        meta: { title: '社区管理', icon: 'OfficeBuilding' }
      },
      // 商品管理
      {
        path: 'product',
        name: 'Product',
        redirect: '/product/list',
        meta: { title: '商品管理', icon: 'Goods' },
        children: [
          {
            path: 'list',
            name: 'ProductList',
            component: () => import('@/views/product/list.vue'),
            meta: { title: '商品列表' }
          },
          {
            path: 'category',
            name: 'ProductCategory',
            component: () => import('@/views/product/category.vue'),
            meta: { title: '商品分类' }
          },
          {
            path: 'seckill',
            name: 'ProductSeckill',
            component: () => import('@/views/product/seckill.vue'),
            meta: { title: '秒杀管理' }
          }
        ]
      },
      // 拼团管理
      {
        path: 'group',
        name: 'Group',
        redirect: '/group/list',
        meta: { title: '拼团管理', icon: 'Connection' },
        children: [
          {
            path: 'list',
            name: 'GroupList',
            component: () => import('@/views/group/list.vue'),
            meta: { title: '拼团列表' }
          },
          {
            path: 'detail/:id',
            name: 'GroupDetail',
            component: () => import('@/views/group/detail.vue'),
            meta: { title: '拼团详情' }
          },
          {
            path: 'join',
            name: 'GroupJoin',
            component: () => import('@/views/group/join.vue'),
            meta: { title: '发起拼团' }
          }
        ]
      },
      // 佣金管理
      {
        path: 'commission',
        name: 'Commission',
        component: () => import('@/views/commission/index.vue'),
        meta: { title: '佣金管理', icon: 'Money' }
      }
    ]
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/user-login',
    name: 'UserLogin',
    component: () => import('@/views/home/login.vue'),
    meta: { title: '用户登录' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/login/register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/leader-apply',
    name: 'LeaderApply',
    component: () => import('@/views/leader/apply.vue'),
    meta: { title: '团长入驻' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '404' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 白名单路由（不需要登录）
const whiteList = ['/home', '/login', '/register', '/leader-apply', '/group/join', '/group/detail', '/user-login']

// 路由守卫
router.beforeEach((to, from, next) => {
  NProgress.start()
  document.title = to.meta.title ? `${to.meta.title} - 社区团购平台` : '社区团购平台'
  
  const token = localStorage.getItem('token')
  
  if (token) {
    // 已登录
    if (to.path === '/login') {
      // 已登录访问登录页，跳转到首页
      next('/dashboard')
    } else {
      next()
    }
  } else {
    // 未登录
    if (whiteList.includes(to.path)) {
      // 在白名单中，直接放行
      next()
    } else {
      // 不在白名单中，跳转到登录页
      next('/login')
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
