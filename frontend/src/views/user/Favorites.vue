<template>
  <div class="favorites-page page-container">
    <div class="page-header">
      <h1 class="page-title">我的收藏</h1>
      <span class="favorite-count">共 {{ total }} 道美食</span>
    </div>
    
    <div class="food-grid" v-loading="loading">
      <food-card
        v-for="food in foodList"
        :key="food.id"
        :food="food"
        @click="goToDetail(food.id)"
      />
    </div>
    
    <div v-if="!loading && foodList.length === 0" class="empty-container">
      <i class="el-icon-star-off empty-icon"></i>
      <p class="empty-text">暂无收藏的美食</p>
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
import FoodCard from '@/components/FoodCard.vue'

export default {
  name: 'Favorites',
  
  components: {
    FoodCard
  },
  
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
    this.loadFavorites()
  },
  
  methods: {
    async loadFavorites() {
      this.loading = true
      try {
        const res = await this.$api.favorite.getList({
          page: this.currentPage,
          size: this.pageSize
        })
        this.foodList = res.data.records || []
        this.total = res.data.total || 0
      } catch (error) {
        console.error('加载收藏列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    handlePageChange(page) {
      this.currentPage = page
      this.loadFavorites()
      window.scrollTo({ top: 0, behavior: 'smooth' })
    },
    
    goToDetail(id) {
      this.$router.push(`/foods/${id}`)
    }
  }
}
</script>

<style lang="scss" scoped>
.favorites-page {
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

.favorite-count {
  color: #909399;
  font-size: 14px;
}

.food-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  min-height: 200px;
  
  @media (max-width: 1200px) {
    grid-template-columns: repeat(3, 1fr);
  }
  
  @media (max-width: 992px) {
    grid-template-columns: repeat(2, 1fr);
  }
  
  @media (max-width: 576px) {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
}
</style>
