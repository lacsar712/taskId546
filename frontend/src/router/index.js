import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '@/store'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    component: () => import('@/views/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'foods',
        name: 'FoodList',
        component: () => import('@/views/food/FoodList.vue'),
        meta: { title: '美食列表' }
      },
      {
        path: 'foods/:id',
        name: 'FoodDetail',
        component: () => import('@/views/food/FoodDetail.vue'),
        meta: { title: '美食详情' }
      },
      {
        path: 'favorites',
        name: 'Favorites',
        component: () => import('@/views/user/Favorites.vue'),
        meta: { title: '我的收藏', requireAuth: true }
      },
      {
        path: 'browse-history',
        name: 'BrowseHistory',
        component: () => import('@/views/user/BrowseHistory.vue'),
        meta: { title: '最近浏览', requireAuth: true }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/user/Profile.vue'),
        meta: { title: '个人中心', requireAuth: true }
      },
      {
        path: 'manage/foods',
        name: 'ManageFoods',
        component: () => import('@/views/manage/ManageFoods.vue'),
        meta: { title: '美食管理', requireAuth: true }
      },
      {
        path: 'manage/categories',
        name: 'ManageCategories',
        component: () => import('@/views/manage/ManageCategories.vue'),
        meta: { title: '分类管理', requireAuth: true, requireAdmin: true }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '*',
    redirect: '/'
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes,
  scrollBehavior() {
    return { x: 0, y: 0 }
  }
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 美食管理系统` : '美食管理系统'
  
  // 检查是否需要登录
  if (to.meta.requireAuth && !store.getters.isLoggedIn) {
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
    return
  }
  
  // 检查是否需要管理员权限
  if (to.meta.requireAdmin && !store.getters.isAdmin) {
    Vue.prototype.$message.warning('没有权限访问')
    next({ path: '/' })
    return
  }
  
  next()
})

export default router
