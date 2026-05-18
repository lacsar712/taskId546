<template>
  <div class="food-detail-page page-container">
    <div v-loading="loading" class="detail-content">
      <template v-if="food">
        <!-- 面包屑 -->
        <el-breadcrumb separator="/" class="breadcrumb">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: '/foods' }">美食列表</el-breadcrumb-item>
          <el-breadcrumb-item>{{ food.name }}</el-breadcrumb-item>
        </el-breadcrumb>
        
        <!-- 主要信息 -->
        <div class="food-main">
          <div class="food-image-wrapper">
            <img v-if="food.image" :src="food.image" :alt="food.name" class="food-image" />
            <div v-else class="image-placeholder">
              <i class="el-icon-picture-outline"></i>
            </div>
          </div>
          
          <div class="food-info">
            <h1 class="food-name">{{ food.name }}</h1>
            
            <div class="food-meta">
              <el-tag v-if="food.categoryName" type="danger" effect="plain">{{ food.categoryName }}</el-tag>
              <el-tag v-if="food.difficulty" effect="plain">{{ food.difficulty }}</el-tag>
              <el-tag v-if="food.cookingTime" type="info" effect="plain">
                <i class="el-icon-time"></i> {{ food.cookingTime }}
              </el-tag>
            </div>
            
            <div class="food-rating">
              <el-rate
                :value="food.avgRating || 0"
                disabled
                show-score
                :colors="['#ff6b6b', '#ff6b6b', '#ff6b6b']"
                score-template="{value}分"
              />
              <span class="review-count">（{{ reviewCount }}条评价）</span>
            </div>
            
            <div class="food-stats">
              <span><i class="el-icon-view"></i> {{ food.viewCount || 0 }} 浏览</span>
              <span><i class="el-icon-star-on"></i> {{ food.favoriteCount || 0 }} 收藏</span>
            </div>
            
            <div class="food-price" v-if="food.price">
              参考价格：<span class="price">¥{{ food.price }}</span>
            </div>
            
            <div class="food-actions">
              <el-button
                :type="isFavorite ? 'danger' : 'default'"
                :icon="isFavorite ? 'el-icon-star-on' : 'el-icon-star-off'"
                @click="toggleFavorite"
                :loading="favoriteLoading"
              >
                {{ isFavorite ? '已收藏' : '收藏' }}
              </el-button>
              <el-button icon="el-icon-share" @click="handleShare">分享</el-button>
            </div>
          </div>
        </div>
        
        <!-- 详细内容 -->
        <div class="food-details">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="简介" name="intro">
              <div class="detail-section">
                <p class="description">{{ food.description || '暂无简介' }}</p>
              </div>
            </el-tab-pane>
            
            <el-tab-pane label="食材" name="ingredients">
              <div class="detail-section">
                <div v-if="food.ingredients" class="ingredients-content">
                  {{ food.ingredients }}
                </div>
                <p v-else class="no-content">暂无食材信息</p>
              </div>
            </el-tab-pane>
            
            <el-tab-pane label="做法" name="steps">
              <div class="detail-section">
                <div v-if="food.steps" class="steps-content">
                  {{ food.steps }}
                </div>
                <p v-else class="no-content">暂无做法信息</p>
              </div>
            </el-tab-pane>
            
            <el-tab-pane label="小贴士" name="tips">
              <div class="detail-section">
                <div v-if="food.tips" class="tips-content">
                  {{ food.tips }}
                </div>
                <p v-else class="no-content">暂无小贴士</p>
              </div>
            </el-tab-pane>
            
            <el-tab-pane :label="`评价(${reviewCount})`" name="reviews">
              <div class="reviews-section">
                <!-- 发表评价 -->
                <div class="review-form" v-if="isLoggedIn">
                  <h4>发表评价</h4>
                  <el-form :model="reviewForm" ref="reviewForm">
                    <el-form-item label="评分">
                      <el-rate v-model="reviewForm.rating" :colors="['#ff6b6b', '#ff6b6b', '#ff6b6b']" />
                    </el-form-item>
                    <el-form-item label="评价内容">
                      <el-input
                        v-model="reviewForm.content"
                        type="textarea"
                        :rows="3"
                        placeholder="分享您的美食体验..."
                        maxlength="500"
                        show-word-limit
                      />
                    </el-form-item>
                    <el-form-item>
                      <el-button type="primary" @click="submitReview" :loading="reviewLoading">
                        发表评价
                      </el-button>
                    </el-form-item>
                  </el-form>
                </div>
                <div v-else class="login-tip">
                  <p>登录后可以发表评价</p>
                  <el-button type="primary" plain @click="$router.push('/login')">去登录</el-button>
                </div>
                
                <!-- 评价列表 -->
                <div class="review-list">
                  <div v-if="reviews.length === 0" class="no-reviews">
                    <i class="el-icon-chat-dot-square"></i>
                    <p>暂无评价，快来发表第一条评价吧</p>
                  </div>
                  <div v-else>
                    <div v-for="review in reviews" :key="review.id" class="review-item">
                      <div class="review-header">
                        <el-avatar :size="40" :src="review.userAvatar" icon="el-icon-user-solid" />
                        <div class="review-user">
                          <span class="username">{{ review.userName || '匿名用户' }}</span>
                          <el-rate :value="review.rating" disabled :colors="['#ff6b6b', '#ff6b6b', '#ff6b6b']" />
                        </div>
                        <span class="review-time">{{ formatTime(review.createTime) }}</span>
                      </div>
                      <div class="review-content">{{ review.content }}</div>
                    </div>
                    
                    <div class="pagination-container" v-if="reviewTotal > reviewPageSize">
                      <el-pagination
                        background
                        layout="prev, pager, next"
                        :total="reviewTotal"
                        :page-size="reviewPageSize"
                        :current-page.sync="reviewPage"
                        @current-change="loadReviews"
                      />
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </template>
      
      <!-- 不存在 -->
      <div v-else-if="!loading" class="not-found">
        <i class="el-icon-warning-outline"></i>
        <p>美食不存在或已被删除</p>
        <el-button type="primary" @click="$router.push('/foods')">返回列表</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'FoodDetail',
  
  data() {
    return {
      food: null,
      loading: true,
      activeTab: 'intro',
      isFavorite: false,
      favoriteLoading: false,
      reviews: [],
      reviewPage: 1,
      reviewPageSize: 10,
      reviewTotal: 0,
      reviewCount: 0,
      reviewForm: {
        rating: 5,
        content: ''
      },
      reviewLoading: false
    }
  },
  
  computed: {
    ...mapGetters(['isLoggedIn']),
    
    foodId() {
      return this.$route.params.id
    }
  },
  
  created() {
    this.loadFoodDetail()
  },
  
  methods: {
    async loadFoodDetail() {
      this.loading = true
      try {
        const res = await this.$api.food.getById(this.foodId)
        this.food = res.data
        this.isFavorite = res.data.isFavorite || false
        this.loadReviews()
        this.recordBrowseHistory()
      } catch (error) {
        console.error('加载美食详情失败:', error)
        this.food = null
      } finally {
        this.loading = false
      }
    },

    async recordBrowseHistory() {
      const foodId = this.foodId
      if (this.isLoggedIn) {
        try {
          const hasMerged = localStorage.getItem('food_browse_merged')
          if (!hasMerged) {
            const localHistory = this.getLocalBrowseHistory()
            if (localHistory.length > 0) {
              const foodIds = localHistory.map(item => item.foodId)
              await this.$api.browseHistory.merge(foodIds)
              localStorage.removeItem('food_browse_history')
            }
            localStorage.setItem('food_browse_merged', 'true')
          }
          await this.$api.browseHistory.add(foodId)
        } catch (error) {
          console.error('记录浏览历史失败:', error)
        }
      } else {
        this.addLocalBrowseHistory(foodId)
      }
    },

    getLocalBrowseHistory() {
      const historyStr = localStorage.getItem('food_browse_history')
      return historyStr ? JSON.parse(historyStr) : []
    },

    addLocalBrowseHistory(foodId) {
      let history = this.getLocalBrowseHistory()
      history = history.filter(item => item.foodId !== foodId)
      history.unshift({
        foodId: foodId,
        browseTime: new Date().toISOString()
      })
      if (history.length > 20) {
        history = history.slice(0, 20)
      }
      localStorage.setItem('food_browse_history', JSON.stringify(history))
    },
    
    async loadReviews() {
      try {
        const res = await this.$api.review.getByFoodId(this.foodId, {
          page: this.reviewPage,
          size: this.reviewPageSize
        })
        this.reviews = res.data.records || []
        this.reviewTotal = res.data.total || 0
        this.reviewCount = res.data.total || 0
      } catch (error) {
        console.error('加载评价失败:', error)
      }
    },
    
    async toggleFavorite() {
      if (!this.isLoggedIn) {
        this.$message.warning('请先登录')
        this.$router.push('/login')
        return
      }
      
      this.favoriteLoading = true
      try {
        if (this.isFavorite) {
          await this.$api.favorite.remove(this.foodId)
          this.food.favoriteCount = Math.max(0, (this.food.favoriteCount || 1) - 1)
          this.$message.success('已取消收藏')
        } else {
          await this.$api.favorite.add(this.foodId)
          this.food.favoriteCount = (this.food.favoriteCount || 0) + 1
          this.$message.success('收藏成功')
        }
        this.isFavorite = !this.isFavorite
      } catch (error) {
        console.error('操作收藏失败:', error)
      } finally {
        this.favoriteLoading = false
      }
    },
    
    handleShare() {
      const url = window.location.href
      if (navigator.clipboard) {
        navigator.clipboard.writeText(url).then(() => {
          this.$message.success('链接已复制到剪贴板')
        })
      } else {
        this.$message.info('请手动复制当前页面链接分享')
      }
    },
    
    async submitReview() {
      if (!this.reviewForm.content.trim()) {
        this.$message.warning('请输入评价内容')
        return
      }
      
      this.reviewLoading = true
      try {
        await this.$api.review.create({
          foodId: this.foodId,
          rating: this.reviewForm.rating,
          content: this.reviewForm.content
        })
        this.$message.success('评价成功')
        this.reviewForm = { rating: 5, content: '' }
        this.reviewPage = 1
        this.loadReviews()
        this.loadFoodDetail()
      } catch (error) {
        console.error('发表评价失败:', error)
      } finally {
        this.reviewLoading = false
      }
    },
    
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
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
.food-detail-page {
  padding-top: 24px;
  padding-bottom: 40px;
}

.breadcrumb {
  margin-bottom: 24px;
}

.food-main {
  display: flex;
  gap: 32px;
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  
  @media (max-width: 768px) {
    flex-direction: column;
    gap: 20px;
    padding: 16px;
  }
}

.food-image-wrapper {
  flex-shrink: 0;
  width: 400px;
  height: 300px;
  border-radius: 12px;
  overflow: hidden;
  background: #f5f7fa;
  
  @media (max-width: 992px) {
    width: 300px;
    height: 225px;
  }
  
  @media (max-width: 768px) {
    width: 100%;
    height: 200px;
  }
}

.food-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  
  i {
    font-size: 64px;
    color: #c0c4cc;
  }
}

.food-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.food-name {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  
  @media (max-width: 768px) {
    font-size: 22px;
  }
}

.food-meta {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.food-rating {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  
  .review-count {
    color: #909399;
    font-size: 14px;
  }
}

.food-stats {
  display: flex;
  gap: 20px;
  margin-bottom: 16px;
  color: #606266;
  font-size: 14px;
  
  span {
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

.food-price {
  font-size: 16px;
  color: #606266;
  margin-bottom: 20px;
  
  .price {
    font-size: 24px;
    font-weight: 600;
    color: #ff6b6b;
  }
}

.food-actions {
  display: flex;
  gap: 12px;
  margin-top: auto;
}

.food-details {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  
  @media (max-width: 768px) {
    padding: 16px;
  }
}

.detail-section {
  min-height: 100px;
  padding: 16px 0;
}

.description {
  color: #606266;
  line-height: 1.8;
  white-space: pre-wrap;
}

.ingredients-content,
.steps-content,
.tips-content {
  color: #606266;
  line-height: 2;
  white-space: pre-wrap;
}

.no-content {
  color: #909399;
  text-align: center;
  padding: 40px 0;
}

.reviews-section {
  padding: 16px 0;
}

.review-form {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 24px;
  
  h4 {
    margin-bottom: 16px;
    color: #303133;
  }
}

.login-tip {
  text-align: center;
  padding: 32px;
  background: #f5f7fa;
  border-radius: 12px;
  margin-bottom: 24px;
  
  p {
    margin-bottom: 16px;
    color: #909399;
  }
}

.review-list {
  .no-reviews {
    text-align: center;
    padding: 60px 20px;
    color: #909399;
    
    i {
      font-size: 48px;
      margin-bottom: 16px;
    }
  }
}

.review-item {
  padding: 20px 0;
  border-bottom: 1px solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
}

.review-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.review-user {
  flex: 1;
  
  .username {
    display: block;
    font-weight: 500;
    color: #303133;
    margin-bottom: 4px;
  }
  
  ::v-deep .el-rate__icon {
    font-size: 14px;
  }
}

.review-time {
  color: #909399;
  font-size: 12px;
}

.review-content {
  color: #606266;
  line-height: 1.6;
  margin-left: 52px;
}

.not-found {
  text-align: center;
  padding: 100px 20px;
  color: #909399;
  
  i {
    font-size: 64px;
    margin-bottom: 16px;
  }
  
  p {
    margin-bottom: 24px;
    font-size: 16px;
  }
}
</style>
