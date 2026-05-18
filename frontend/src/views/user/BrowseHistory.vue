<template>
  <div class="browse-history-page page-container">
    <div class="page-header">
      <h1 class="page-title">最近浏览</h1>
      <div class="header-actions">
        <span class="history-count">共 {{ total }} 条记录</span>
        <el-button
          v-if="total > 0"
          type="danger"
          size="small"
          icon="el-icon-delete"
          @click="handleClearAll"
        >
          清空历史
        </el-button>
      </div>
    </div>
    
    <div class="history-list" v-loading="loading">
      <div
        v-for="item in historyList"
        :key="item.id"
        class="history-item"
      >
        <div class="item-content" @click="goToDetail(item.foodId)">
          <div class="food-image">
            <img v-if="item.foodImage" :src="item.foodImage" :alt="item.foodName" />
            <div v-else class="image-placeholder">
              <i class="el-icon-picture-outline"></i>
            </div>
          </div>
          <div class="food-info">
            <h3 class="food-name">{{ item.foodName }}</h3>
            <div class="food-meta">
              <el-tag v-if="item.categoryName" size="mini" type="danger" effect="plain">
                {{ item.categoryName }}
              </el-tag>
              <span class="price" v-if="item.price">¥{{ item.price }}</span>
            </div>
            <div class="food-stats">
              <span><i class="el-icon-view"></i> {{ item.viewCount || 0 }}</span>
              <span><i class="el-icon-star-on"></i> {{ item.favoriteCount || 0 }}</span>
              <el-rate
                :value="item.avgRating || 0"
                disabled
                show-score
                :colors="['#ff6b6b', '#ff6b6b', '#ff6b6b']"
                score-template="{value}"
              />
            </div>
          </div>
        </div>
        <div class="item-actions">
          <span class="browse-time">{{ formatTime(item.browseTime) }}</span>
          <el-button
            type="text"
            size="small"
            icon="el-icon-close"
            @click.stop="handleDelete(item.foodId)"
          >
            删除
          </el-button>
        </div>
      </div>
    </div>
    
    <div v-if="!loading && historyList.length === 0" class="empty-container">
      <i class="el-icon-time empty-icon"></i>
      <p class="empty-text">暂无浏览记录</p>
      <el-button type="primary" @click="$router.push('/foods')">去发现美食</el-button>
    </div>
    
    <div class="pagination-container" v-if="total > pageSize">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page.sync="currentPage"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script>
export default {
  name: 'BrowseHistory',
  
  data() {
    return {
      historyList: [],
      loading: false,
      currentPage: 1,
      pageSize: 10,
      total: 0
    }
  },
  
  created() {
    this.loadHistory()
  },
  
  methods: {
    async loadHistory() {
      this.loading = true
      try {
        const res = await this.$api.browseHistory.getList({
          page: this.currentPage,
          size: this.pageSize
        })
        this.historyList = res.data.records || []
        this.total = res.data.total || 0
      } catch (error) {
        console.error('加载浏览历史失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    async handleDelete(foodId) {
      this.$confirm('确定删除这条浏览记录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await this.$api.browseHistory.delete(foodId)
          this.$message.success('删除成功')
          this.loadHistory()
        } catch (error) {
          console.error('删除失败:', error)
        }
      }).catch(() => {})
    },
    
    handleClearAll() {
      this.$confirm('确定清空所有浏览记录吗？此操作不可恢复。', '提示', {
        confirmButtonText: '确定清空',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await this.$api.browseHistory.clear()
          this.$message.success('清空成功')
          this.currentPage = 1
          this.loadHistory()
        } catch (error) {
          console.error('清空失败:', error)
        }
      }).catch(() => {})
    },
    
    handlePageChange(page) {
      this.currentPage = page
      this.loadHistory()
      window.scrollTo({ top: 0, behavior: 'smooth' })
    },
    
    goToDetail(id) {
      this.$router.push(`/foods/${id}`)
    },
    
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      const now = new Date()
      const diff = now - date
      const minutes = Math.floor(diff / 60000)
      const hours = Math.floor(diff / 3600000)
      const days = Math.floor(diff / 86400000)
      
      if (minutes < 1) return '刚刚'
      if (minutes < 60) return `${minutes}分钟前`
      if (hours < 24) return `${hours}小时前`
      if (days < 7) return `${days}天前`
      
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.browse-history-page {
  padding-top: 24px;
  padding-bottom: 40px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.history-count {
  color: #909399;
  font-size: 14px;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 200px;
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.2s;
  
  &:hover {
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  }
}

.item-content {
  display: flex;
  gap: 16px;
  flex: 1;
  cursor: pointer;
}

.food-image {
  flex-shrink: 0;
  width: 120px;
  height: 90px;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f7fa;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  
  i {
    font-size: 32px;
    color: #c0c4cc;
  }
}

.food-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
}

.food-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.food-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.price {
  color: #ff6b6b;
  font-weight: 600;
  font-size: 14px;
}

.food-stats {
  display: flex;
  align-items: center;
  gap: 16px;
  color: #909399;
  font-size: 12px;
  
  span {
    display: flex;
    align-items: center;
    gap: 4px;
  }
  
  ::v-deep .el-rate {
    font-size: 12px;
  }
  
  ::v-deep .el-rate__text {
    font-size: 12px;
    margin-left: 4px;
  }
}

.item-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
  padding-left: 16px;
  border-left: 1px solid #f0f0f0;
}

.browse-time {
  color: #c0c4cc;
  font-size: 12px;
}

.empty-container {
  text-align: center;
  padding: 80px 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  
  .empty-icon {
    font-size: 64px;
    color: #c0c4cc;
    margin-bottom: 16px;
  }
  
  .empty-text {
    color: #909399;
    margin-bottom: 24px;
  }
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

@media (max-width: 768px) {
  .history-item {
    flex-direction: column;
    align-items: stretch;
  }
  
  .item-actions {
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
    padding-left: 0;
    padding-top: 12px;
    border-left: none;
    border-top: 1px solid #f0f0f0;
  }
  
  .food-image {
    width: 100px;
    height: 75px;
  }
  
  .food-name {
    font-size: 15px;
  }
}
</style>
