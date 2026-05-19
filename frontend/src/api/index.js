import axios from 'axios'
import { Message, MessageBox } from 'element-ui'
import store from '@/store'
import router from '@/router'

// 创建axios实例
const service = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    const token = store.state.token
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('Request Error:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    if (res.code !== 200) {
      Message({
        message: res.message || '请求失败',
        type: 'error',
        duration: 3000
      })
      
      // 401: 未授权
      if (res.code === 401) {
        MessageBox.confirm('登录已过期，请重新登录', '提示', {
          confirmButtonText: '重新登录',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          store.dispatch('logout')
          router.push('/login')
        })
      }
      
      return Promise.reject(new Error(res.message || 'Error'))
    }
    
    return res
  },
  error => {
    console.error('Response Error:', error)
    
    let message = '网络错误，请稍后重试'
    if (error.response) {
      switch (error.response.status) {
        case 401:
          message = '未授权，请登录'
          store.dispatch('logout')
          router.push('/login')
          break
        case 403:
          message = '没有权限访问'
          break
        case 404:
          message = '请求的资源不存在'
          break
        case 500:
          message = '服务器错误'
          break
        default:
          message = error.response.data?.message || '请求失败'
      }
    }
    
    Message({
      message,
      type: 'error',
      duration: 3000
    })
    
    return Promise.reject(error)
  }
)

// API模块
const api = {
  // 认证相关
  auth: {
    login: data => service.post('/auth/login', data),
    register: data => service.post('/auth/register', data),
    getMe: () => service.get('/auth/me'),
    updateMe: data => service.put('/auth/me', data)
  },
  
  // 分类相关
  category: {
    getAll: () => service.get('/categories'),
    getById: id => service.get(`/categories/${id}`),
    create: data => service.post('/categories', data),
    update: (id, data) => service.put(`/categories/${id}`, data),
    delete: id => service.delete(`/categories/${id}`)
  },
  
  // 美食相关
  food: {
    getList: params => service.get('/foods', { params }),
    getById: id => service.get(`/foods/${id}`),
    getHot: () => service.get('/foods/hot'),
    getRecommend: () => service.get('/foods/recommend'),
    create: data => service.post('/foods', data),
    update: (id, data) => service.put(`/foods/${id}`, data),
    delete: id => service.delete(`/foods/${id}`)
  },
  
  // 评价相关
  review: {
    getByFoodId: (foodId, params) => service.get(`/reviews/food/${foodId}`, { params }),
    getLatest: foodId => service.get(`/reviews/food/${foodId}/latest`),
    create: data => service.post('/reviews', data),
    delete: id => service.delete(`/reviews/${id}`)
  },
  
  // 收藏相关
  favorite: {
    add: foodId => service.post(`/favorites/${foodId}`),
    remove: foodId => service.delete(`/favorites/${foodId}`),
    check: foodId => service.get(`/favorites/${foodId}/check`),
    getList: params => service.get('/favorites', { params }),
    getCount: () => service.get('/favorites/count')
  },
  
  // 浏览历史相关
  browseHistory: {
    record: foodId => service.post('/browse-history/record', { foodId }),
    getList: params => service.get('/browse-history', { params }),
    getCount: () => service.get('/browse-history/count'),
    remove: id => service.delete(`/browse-history/${id}`),
    clear: () => service.delete('/browse-history/clear'),
    merge: foodIds => service.post('/browse-history/merge', { foodIds })
  }
}

export default api
