const STORAGE_KEY = 'food_browse_history'
const MAX_RECORDS = 20

function getLocalHistory() {
  try {
    const data = localStorage.getItem(STORAGE_KEY)
    return data ? JSON.parse(data) : []
  } catch (e) {
    return []
  }
}

function saveLocalHistory(list) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(list.slice(0, MAX_RECORDS)))
}

export function addLocalBrowseHistory(foodId) {
  const list = getLocalHistory()
  const index = list.indexOf(foodId)
  if (index > -1) {
    list.splice(index, 1)
  }
  list.unshift(foodId)
  saveLocalHistory(list)
}

export function getLocalBrowseHistory() {
  return getLocalHistory()
}

export function clearLocalBrowseHistory() {
  localStorage.removeItem(STORAGE_KEY)
}

export function removeLocalBrowseHistory(foodId) {
  const list = getLocalHistory()
  const index = list.indexOf(foodId)
  if (index > -1) {
    list.splice(index, 1)
    saveLocalHistory(list)
  }
}

export function consumeLocalBrowseHistory() {
  const list = getLocalHistory()
  clearLocalBrowseHistory()
  return list
}
