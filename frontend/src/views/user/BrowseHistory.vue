<template>
  <div class="browse-history-page page-container">
    <div class="page-header">
      <h1 class="page-title">最近浏览</h1>
      <div class="header-actions">
        <span class="history-count">共 {{ total }} 条记录</span>
        <el-button
          v-if="foodList.length > 0"
          type="danger"
          plain
          size="small"
          @click="handleClearAll"
        >
          一键清空
        </el-button>
      </div>
    </div>

    <div class="history-list" v-loading="loading">
      <div
        v-for="item in foodList"
        :key="item.foodId"
        class="history-item"
      >
        <div class="item-image" @click="goToDetail(item.foodId)">
          <img v-if="item.foodImage" :src="item.foodImage" :alt="item.foodName" />
          <div v-else class="image-placeholder">
            <i class="el-icon-picture-outline"></i>
          </div>
        </div>
        <div class="item-info" @click="goToDetail(item.foodId)">
          <h3 class="item-name">{{ item.foodName }}</h3>
          <div class="item-meta">
            <el-tag v-if="item.categoryName" size="mini" type="danger" effect="plain">{{ item.categoryName }}</el-tag>
            <el-tag v-if="item.difficulty" size="mini" effect="plain">{{ item.difficulty }}</el-tag>
            <span v-if="item.foodPrice" class="item-price">¥{{ item.foodPrice }}</span>
          </div>
          <div class="item-stats">
            <span class="browse-time">{{ formatTime(item.browseTime) }}</span>
          </div>
        </div>
        <div class="item-action">
          <el-button
            type="text"
            icon="el-icon-delete"
            @click.stop="handleDelete(item.foodId)"
          />
        </div>
      </div>
    </div>

    <div v-if="!loading && foodList.length === 0" class="empty-container">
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
      foodList: [],
      loading: false,
      currentPage: 1,
      pageSize: 12,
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
        this.foodList = res.data.records || []
        this.total = res.data.total || 0
      } catch (error) {
        console.error('加载浏览历史失败:', error)
      } finally {
        this.loading = false
      }
    },

    handlePageChange(page) {
      this.currentPage = page
      this.loadHistory()
      window.scrollTo({ top: 0, behavior: 'smooth' })
    },

    goToDetail(foodId) {
      this.$router.push(`/foods/${foodId}`)
    },

    async handleDelete(foodId) {
      try {
        await this.$confirm('确定删除这条浏览记录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await this.$api.browseHistory.deleteByFoodId(foodId)
        this.$message.success('删除成功')
        this.loadHistory()
      } catch (e) {
        if (e !== 'cancel') {
          console.error('删除浏览记录失败:', e)
        }
      }
    },

    async handleClearAll() {
      try {
        await this.$confirm('确定清空所有浏览记录吗？此操作不可恢复。', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await this.$api.browseHistory.clearAll()
        this.$message.success('已清空全部浏览记录')
        this.currentPage = 1
        this.loadHistory()
      } catch (e) {
        if (e !== 'cancel') {
          console.error('清空浏览历史失败:', e)
        }
      }
    },

    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      const now = new Date()
      const diff = now - date
      if (diff < 60000) return '刚刚'
      if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
      if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
      if (diff < 604800000) return Math.floor(diff / 86400000) + '天前'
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
  min-height: 200px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 16px;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
  cursor: pointer;

  &:hover {
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  }
}

.item-image {
  flex-shrink: 0;
  width: 100px;
  height: 75px;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f7fa;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  @media (max-width: 576px) {
    width: 80px;
    height: 60px;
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

.item-info {
  flex: 1;
  min-width: 0;

  .item-name {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .item-meta {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 6px;
    flex-wrap: wrap;

    .item-price {
      font-size: 16px;
      font-weight: 600;
      color: #ff6b6b;
    }
  }

  .item-stats {
    .browse-time {
      font-size: 12px;
      color: #909399;
    }
  }
}

.item-action {
  flex-shrink: 0;

  .el-button {
    color: #909399;
    font-size: 18px;

    &:hover {
      color: #ff6b6b;
    }
  }
}

.empty-container {
  text-align: center;
  padding: 80px 20px;
  color: #909399;

  .empty-icon {
    font-size: 64px;
    margin-bottom: 16px;
  }

  .empty-text {
    margin-bottom: 24px;
    font-size: 16px;
  }
}
</style>
