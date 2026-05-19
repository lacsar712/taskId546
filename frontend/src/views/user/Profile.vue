<template>
  <div class="profile-page page-container">
    <div class="profile-card">
      <h2 class="card-title">个人信息</h2>
      
      <el-form
        ref="profileForm"
        :model="form"
        :rules="rules"
        label-width="80px"
        class="profile-form"
      >
        <el-form-item label="用户名">
          <el-input v-model="form.username" disabled />
        </el-form-item>
        
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        
        <el-form-item label="头像">
          <div class="avatar-upload">
            <el-avatar :size="80" :src="form.avatar" icon="el-icon-user-solid" />
            <el-input
              v-model="form.avatar"
              placeholder="请输入头像URL"
              style="margin-left: 16px; flex: 1"
            />
          </div>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSave" :loading="loading">
            保存修改
          </el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <div class="stats-card">
      <h2 class="card-title">我的数据</h2>
      <div class="stats-grid">
        <div class="stat-item">
          <i class="el-icon-star-on"></i>
          <span class="stat-value">{{ favoriteCount }}</span>
          <span class="stat-label">收藏美食</span>
        </div>
        <div class="stat-item">
          <i class="el-icon-view"></i>
          <span class="stat-value">{{ browseHistoryCount }}</span>
          <span class="stat-label">浏览记录</span>
        </div>
        <div class="stat-item">
          <i class="el-icon-edit"></i>
          <span class="stat-value">{{ user.role === 'ADMIN' ? '管理员' : '普通用户' }}</span>
          <span class="stat-label">角色身份</span>
        </div>
      </div>
    </div>

    <div class="history-card">
      <div class="history-header">
        <h2 class="card-title">最近浏览</h2>
        <el-button
          v-if="browseHistoryList.length > 0"
          type="danger"
          plain
          size="small"
          icon="el-icon-delete"
          @click="handleClearAll"
        >
          一键清空
        </el-button>
      </div>

      <div v-if="historyLoading" class="history-empty">
        <i class="el-icon-loading"></i>
        <p>加载中...</p>
      </div>

      <div v-else-if="browseHistoryList.length === 0" class="history-empty">
        <i class="el-icon-view"></i>
        <p>暂无浏览记录</p>
        <el-button type="primary" plain @click="$router.push('/foods')">去逛逛</el-button>
      </div>

      <div v-else class="history-list">
        <div
          v-for="(item, index) in browseHistoryList"
          :key="item.id || item.foodId + '-' + index"
          class="history-item"
        >
          <img v-if="item.image" :src="item.image" :alt="item.name" class="history-image" @click="goToDetail(item.foodId || item.id)" />
          <div v-else class="history-image placeholder" @click="goToDetail(item.foodId || item.id)">
            <i class="el-icon-picture-outline"></i>
          </div>

          <div class="history-info" @click="goToDetail(item.foodId || item.id)">
            <h3 class="history-name">{{ item.name }}</h3>
            <p class="history-desc">{{ item.description }}</p>
            <div class="history-meta">
              <el-tag v-if="item.categoryName" type="danger" effect="plain" size="mini">{{ item.categoryName }}</el-tag>
              <span v-if="item.viewCount != null" class="history-meta-item">
                <i class="el-icon-view"></i> {{ item.viewCount }}
              </span>
              <span v-if="item.favoriteCount != null" class="history-meta-item">
                <i class="el-icon-star-on"></i> {{ item.favoriteCount }}
              </span>
            </div>
          </div>

          <el-button
            type="text"
            icon="el-icon-delete"
            class="history-delete"
            @click="handleDelete(item, index)"
          ></el-button>
        </div>

        <div v-if="browseHistoryTotal > browseHistoryPageSize" class="history-pagination">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="browseHistoryTotal"
            :page-size="browseHistoryPageSize"
            :current-page.sync="browseHistoryPage"
            @current-change="loadBrowseHistory"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import { getBrowseHistory, getBrowseHistoryCount, deleteBrowseHistory, clearBrowseHistory } from '@/utils/browseHistory'

export default {
  name: 'Profile',
  
  data() {
    return {
      form: {
        username: '',
        nickname: '',
        email: '',
        phone: '',
        avatar: ''
      },
      rules: {
        nickname: [
          { max: 50, message: '昵称长度不能超过50', trigger: 'blur' }
        ],
        email: [
          { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
        ],
        phone: [
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
        ]
      },
      loading: false,
      favoriteCount: 0,

      historyLoading: false,
      browseHistoryList: [],
      browseHistoryTotal: 0,
      browseHistoryPage: 1,
      browseHistoryPageSize: 10,
      browseHistoryCount: 0
    }
  },
  
  computed: {
    ...mapState(['user'])
  },
  
  created() {
    this.initForm()
    this.loadFavoriteCount()
    this.loadBrowseHistory()
    this.loadBrowseHistoryCount()
  },
  
  methods: {
    initForm() {
      if (this.user) {
        this.form = {
          username: this.user.username || '',
          nickname: this.user.nickname || '',
          email: this.user.email || '',
          phone: this.user.phone || '',
          avatar: this.user.avatar || ''
        }
      }
    },
    
    async loadFavoriteCount() {
      try {
        const res = await this.$api.favorite.getCount()
        this.favoriteCount = res.data || 0
      } catch (error) {
        console.error('加载收藏数量失败:', error)
      }
    },
    
    async loadBrowseHistory() {
      this.historyLoading = true
      try {
        const res = await getBrowseHistory(this.browseHistoryPage, this.browseHistoryPageSize)
        if (res && res.data) {
          this.browseHistoryList = res.data.records || []
          this.browseHistoryTotal = res.data.total || 0
        }
      } catch (error) {
        console.error('加载浏览历史失败:', error)
        this.browseHistoryList = []
        this.browseHistoryTotal = 0
      } finally {
        this.historyLoading = false
      }
    },

    async loadBrowseHistoryCount() {
      try {
        const res = await getBrowseHistoryCount()
        this.browseHistoryCount = res.data || 0
      } catch (error) {
        console.error('加载浏览历史数量失败:', error)
      }
    },

    goToDetail(foodId) {
      if (foodId) {
        this.$router.push(`/foods/${foodId}`)
      }
    },

    async handleDelete(item, index) {
      try {
        await this.$confirm('确定要删除这条浏览记录吗？', '提示', {
          confirmButtonText: '删除',
          cancelButtonText: '取消',
          type: 'warning'
        })
      } catch (e) {
        return
      }

      this.historyLoading = true
      try {
        const historyId = item.id || item.historyId
        await deleteBrowseHistory(historyId)
        this.browseHistoryList.splice(index, 1)
        if (this.browseHistoryList.length === 0 && this.browseHistoryPage > 1) {
          this.browseHistoryPage--
          this.loadBrowseHistory()
        } else if (this.browseHistoryList.length === 0) {
          this.browseHistoryTotal = 0
          this.browseHistoryCount = 0
        } else {
          this.browseHistoryTotal = Math.max(0, this.browseHistoryTotal - 1)
          this.browseHistoryCount = Math.max(0, this.browseHistoryCount - 1)
        }
        this.$message.success('已删除')
      } catch (error) {
        console.error('删除浏览记录失败:', error)
      } finally {
        this.historyLoading = false
      }
    },

    async handleClearAll() {
      try {
        await this.$confirm('确定要清空全部浏览记录吗？此操作不可恢复', '提示', {
          confirmButtonText: '清空',
          cancelButtonText: '取消',
          type: 'warning'
        })
      } catch (e) {
        return
      }

      this.historyLoading = true
      try {
        await clearBrowseHistory()
        this.browseHistoryList = []
        this.browseHistoryTotal = 0
        this.browseHistoryCount = 0
        this.browseHistoryPage = 1
        this.$message.success('已清空浏览历史')
      } catch (error) {
        console.error('清空浏览历史失败:', error)
      } finally {
        this.historyLoading = false
      }
    },
    
    handleSave() {
      this.$refs.profileForm.validate(async valid => {
        if (!valid) return
        
        this.loading = true
        try {
          const res = await this.$api.auth.updateMe({
            nickname: this.form.nickname,
            email: this.form.email,
            phone: this.form.phone,
            avatar: this.form.avatar
          })
          
          this.$store.dispatch('updateUser', res.data)
          this.$message.success('保存成功')
        } catch (error) {
          console.error('保存失败:', error)
        } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.profile-page {
  padding-top: 24px;
  padding-bottom: 40px;
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
  
  @media (max-width: 992px) {
    grid-template-columns: 1fr;
  }
}

.profile-card,
.stats-card,
.history-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.profile-card {
  grid-column: 1 / 2;
  grid-row: 1 / 2;
}

.stats-card {
  grid-column: 2 / 3;
  grid-row: 1 / 2;
}

.history-card {
  grid-column: 1 / 3;
  grid-row: 2 / 3;
}

@media (max-width: 992px) {
  .profile-card,
  .stats-card,
  .history-card {
    grid-column: 1;
  }
  .profile-card {
    grid-row: 1;
  }
  .stats-card {
    grid-row: 2;
  }
  .history-card {
    grid-row: 3;
  }
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.history-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;

  .card-title {
    margin-bottom: 0;
    padding-bottom: 0;
    border-bottom: none;
  }
}

.profile-form {
  max-width: 500px;
}

.avatar-upload {
  display: flex;
  align-items: center;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.stat-item {
  text-align: center;
  padding: 24px;
  background: #f5f7fa;
  border-radius: 12px;
  
  i {
    font-size: 32px;
    color: #ff6b6b;
    margin-bottom: 12px;
  }
  
  .stat-value {
    display: block;
    font-size: 24px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 8px;
  }
  
  .stat-label {
    font-size: 14px;
    color: #909399;
  }
}

.history-empty {
  text-align: center;
  padding: 60px 20px;
  color: #909399;

  i {
    font-size: 48px;
    margin-bottom: 16px;
  }

  p {
    margin-bottom: 20px;
  }
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f9fafc;
  border-radius: 12px;
  transition: background 0.2s ease;
  position: relative;

  &:hover {
    background: #f0f2f7;
  }
}

.history-image {
  width: 100px;
  height: 80px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
  cursor: pointer;

  &.placeholder {
    display: flex;
    align-items: center;
    justify-content: center;
    background: #ebeef5;
    color: #c0c4cc;

    i {
      font-size: 28px;
    }
  }
}

.history-info {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}

.history-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.history-desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.history-meta {
  display: flex;
  align-items: center;
  gap: 8px;

  .history-meta-item {
    font-size: 12px;
    color: #909399;

    i {
      margin-right: 4px;
    }
  }
}

.history-delete {
  flex-shrink: 0;
  color: #909399;

  &:hover {
    color: #f56c6c;
  }
}

.history-pagination {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
