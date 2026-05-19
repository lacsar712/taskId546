import api from '@/api'

const STORAGE_KEY = 'food_browse_history'
const MAX_LOCAL_RECORDS = 20

function readLocalHistory() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return []
    const arr = JSON.parse(raw)
    if (!Array.isArray(arr)) return []
    return arr.filter(item => item && item.foodId)
  } catch (e) {
    return []
  }
}

function writeLocalHistory(list) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(list))
  } catch (e) {
    console.error('写入本地浏览历史失败:', e)
  }
}

function syncServerRecord(foodId) {
  const token = localStorage.getItem('token')
  if (!token) return Promise.resolve()
  return api.browseHistory.record(foodId).catch(() => {})
}

/**
 * 本地+服务端双重记录浏览历史
 * - 未登录：写入 localStorage，最多保留 20 条，同一美食去重并置顶
 * - 已登录：调用服务端接口，服务端负责去重并更新时间
 */
export function recordBrowseHistory(foodId) {
  const token = localStorage.getItem('token')
  if (!token) {
    const list = readLocalHistory()
    const existIdx = list.findIndex(i => i.foodId === foodId)
    if (existIdx !== -1) {
      list.splice(existIdx, 1)
    }
    list.unshift({ foodId, browseTime: Date.now() })
    const trimmed = list.slice(0, MAX_LOCAL_RECORDS)
    writeLocalHistory(trimmed)
    return
  }
  syncServerRecord(foodId)
}

/**
 * 获取当前登录用户的浏览历史（分页）
 */
export async function getBrowseHistory(page = 1, size = 12) {
  return api.browseHistory.getList({ page, size })
}

/**
 * 获取当前登录用户浏览历史数量
 */
export async function getBrowseHistoryCount() {
  return api.browseHistory.getCount()
}

/**
 * 删除单条浏览记录（按历史ID）
 */
export async function deleteBrowseHistory(id) {
  return api.browseHistory.remove(id)
}

/**
 * 一键清空浏览历史
 */
export async function clearBrowseHistory() {
  return api.browseHistory.clear()
}

/**
 * 清除本地缓存（例如用户登出时）
 */
export function clearLocalHistory() {
  localStorage.removeItem(STORAGE_KEY)
}

/**
 * 登录后首次进入详情页时调用，将本地 localStorage 中的浏览历史合并到服务端
 */
export async function mergeLocalHistoryToServer() {
  const token = localStorage.getItem('token')
  if (!token) return
  const list = readLocalHistory()
  if (!list.length) return
  const foodIds = list.map(item => item.foodId)
  try {
    await api.browseHistory.merge(foodIds)
    clearLocalHistory()
  } catch (e) {
    console.error('合并本地浏览历史失败:', e)
  }
}
