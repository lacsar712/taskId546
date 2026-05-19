<template>
  <div class="home">
    <!-- 顶部横幅 -->
    <section class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">发现世界美食</h1>
        <p class="hero-subtitle">探索各地美味佳肴，分享您的美食体验</p>
        <div class="hero-search">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索美食..."
            prefix-icon="el-icon-search"
            size="large"
            @keyup.enter.native="handleSearch"
          >
            <el-button slot="append" type="primary" @click="handleSearch">搜索</el-button>
          </el-input>
        </div>
      </div>
    </section>
    
    <!-- 分类导航 -->
    <section class="category-section page-container">
      <div class="section-header">
        <h2 class="section-title">美食分类</h2>
        <router-link to="/foods" class="view-all">查看全部 <i class="el-icon-arrow-right"></i></router-link>
      </div>
      <div class="category-list" v-loading="loadingCategories">
        <div
          v-for="category in categories"
          :key="category.id"
          class="category-item"
          @click="goToCategory(category.id)"
        >
          <div class="category-icon">
            <i :class="category.icon || 'el-icon-food'"></i>
          </div>
          <div class="category-name">{{ category.name }}</div>
          <div class="category-count">{{ category.foodCount || 0 }}道美食</div>
        </div>
      </div>
    </section>
    
    <!-- 热门美食 -->
    <section class="food-section page-container">
      <div class="section-header">
        <h2 class="section-title">
          <i class="el-icon-hot-water"></i> 热门美食
        </h2>
        <router-link to="/foods" class="view-all">查看全部 <i class="el-icon-arrow-right"></i></router-link>
      </div>
      <div class="food-grid" v-loading="loadingHot">
        <food-card
          v-for="food in hotFoods"
          :key="food.id"
          :food="food"
          @click="goToDetail(food.id)"
        />
      </div>
      <div v-if="!loadingHot && hotFoods.length === 0" class="empty-container">
        <i class="el-icon-food empty-icon"></i>
        <p class="empty-text">暂无热门美食</p>
      </div>
    </section>
    
    <!-- 推荐美食 -->
    <section class="food-section page-container">
      <div class="section-header">
        <h2 class="section-title">
          <i class="el-icon-star-on"></i> 推荐美食
        </h2>
        <router-link to="/foods" class="view-all">查看全部 <i class="el-icon-arrow-right"></i></router-link>
      </div>
      <div class="food-grid" v-loading="loadingRecommend">
        <food-card
          v-for="food in recommendFoods"
          :key="food.id"
          :food="food"
          @click="goToDetail(food.id)"
        />
      </div>
      <div v-if="!loadingRecommend && recommendFoods.length === 0" class="empty-container">
        <i class="el-icon-food empty-icon"></i>
        <p class="empty-text">暂无推荐美食</p>
      </div>
    </section>

    <!-- 最近浏览 -->
    <section class="food-section page-container">
      <div class="section-header">
        <h2 class="section-title">
          <i class="el-icon-view"></i> 最近浏览
          <span class="section-subtitle">{{ isLoggedIn ? '（来自您的浏览记录）' : '（来自本地浏览）' }}</span>
        </h2>
        <router-link v-if="isLoggedIn" to="/profile" class="view-all">查看全部 <i class="el-icon-arrow-right"></i></router-link>
      </div>
      <div class="food-grid" v-loading="loadingRecent">
        <food-card
          v-for="food in recentFoods"
          :key="food.id"
          :food="food"
          @click="goToDetail(food.id)"
        />
      </div>
      <div v-if="!loadingRecent && recentFoods.length === 0" class="empty-container">
        <i class="el-icon-view empty-icon"></i>
        <p class="empty-text">暂无浏览记录，快去发现美食吧</p>
      </div>
    </section>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import FoodCard from '@/components/FoodCard.vue'
import { getBrowseHistory } from '@/utils/browseHistory'

export default {
  name: 'Home',
  
  components: {
    FoodCard
  },
  
  data() {
    return {
      searchKeyword: '',
      categories: [],
      hotFoods: [],
      recommendFoods: [],
      recentFoods: [],
      loadingCategories: false,
      loadingHot: false,
      loadingRecommend: false,
      loadingRecent: false
    }
  },
  
  computed: {
    ...mapGetters(['isLoggedIn'])
  },
  
  created() {
    this.loadData()
  },
  
  methods: {
    async loadData() {
      this.loadCategories()
      this.loadHotFoods()
      this.loadRecommendFoods()
      this.loadRecentBrowse()
    },
    
    async loadCategories() {
      this.loadingCategories = true
      try {
        const res = await this.$api.category.getAll()
        this.categories = res.data || []
        this.$store.dispatch('setCategories', this.categories)
      } catch (error) {
        console.error('加载分类失败:', error)
      } finally {
        this.loadingCategories = false
      }
    },
    
    async loadHotFoods() {
      this.loadingHot = true
      try {
        const res = await this.$api.food.getHot()
        this.hotFoods = res.data || []
      } catch (error) {
        console.error('加载热门美食失败:', error)
      } finally {
        this.loadingHot = false
      }
    },
    
    async loadRecommendFoods() {
      this.loadingRecommend = true
      try {
        const res = await this.$api.food.getRecommend()
        this.recommendFoods = res.data || []
      } catch (error) {
        console.error('加载推荐美食失败:', error)
      } finally {
        this.loadingRecommend = false
      }
    },
    
    async loadRecentBrowse() {
      if (this.isLoggedIn) {
        this.loadingRecent = true
        try {
          const res = await getBrowseHistory(1, 8)
          if (res && res.data) {
            this.recentFoods = res.data.records || []
          } else {
            this.recentFoods = []
          }
        } catch (error) {
          console.error('加载最近浏览失败:', error)
          this.recentFoods = []
        } finally {
          this.loadingRecent = false
        }
      } else {
        this.recentFoods = this.getLocalRecentFoods()
      }
    },

    getLocalRecentFoods() {
      try {
        const raw = localStorage.getItem('food_browse_history')
        if (!raw) return []
        const list = JSON.parse(raw)
        if (!Array.isArray(list)) return []
        const ids = list.map(i => i.foodId).filter(Boolean).slice(0, 8)
        return ids.map(id => ({ id, name: '美食详情', __local: true }))
      } catch (e) {
        return []
      }
    },
    
    handleSearch() {
      if (this.searchKeyword.trim()) {
        this.$router.push({
          path: '/foods',
          query: { keyword: this.searchKeyword.trim() }
        })
      }
    },
    
    goToCategory(categoryId) {
      this.$router.push({
        path: '/foods',
        query: { categoryId }
      })
    },
    
    goToDetail(id) {
      this.$router.push(`/foods/${id}`)
    }
  }
}
</script>

<style lang="scss" scoped>
.hero-section {
  background: linear-gradient(135deg, #ff6b6b 0%, #ff9a8b 50%, #ffecd2 100%);
  padding: 80px 20px;
  text-align: center;
  
  @media (max-width: 768px) {
    padding: 60px 16px;
  }
}

.hero-content {
  max-width: 600px;
  margin: 0 auto;
}

.hero-title {
  font-size: 42px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 16px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  
  @media (max-width: 768px) {
    font-size: 28px;
  }
}

.hero-subtitle {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 32px;
  
  @media (max-width: 768px) {
    font-size: 14px;
    margin-bottom: 24px;
  }
}

.hero-search {
  max-width: 500px;
  margin: 0 auto;
  
  ::v-deep .el-input__inner {
    height: 50px;
    border-radius: 25px 0 0 25px;
    border: none;
    font-size: 16px;
    
    @media (max-width: 768px) {
      height: 44px;
      font-size: 14px;
    }
  }
  
  ::v-deep .el-input-group__append {
    border: none;
    background: #ff6b6b;
    border-radius: 0 25px 25px 0;
    
    .el-button {
      color: #fff;
      font-weight: 500;
      padding: 0 24px;
      
      @media (max-width: 768px) {
        padding: 0 16px;
      }
    }
  }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
  
  i {
    color: #ff6b6b;
  }

  .section-subtitle {
    font-size: 14px;
    font-weight: 500;
    color: #909399;
  }
  
  @media (max-width: 768px) {
    font-size: 18px;
  }
}

.view-all {
  color: #909399;
  text-decoration: none;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 4px;
  
  &:hover {
    color: #ff6b6b;
  }
}

.category-section {
  padding-top: 40px;
  padding-bottom: 20px;
}

.category-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 16px;
  
  @media (max-width: 576px) {
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
  }
}

.category-item {
  background: #fff;
  border-radius: 12px;
  padding: 20px 16px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 24px rgba(255, 107, 107, 0.15);
  }
  
  @media (max-width: 576px) {
    padding: 16px 8px;
  }
}

.category-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #fff5f5 0%, #ffe3e3 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 12px;
  
  i {
    font-size: 28px;
    color: #ff6b6b;
  }
  
  @media (max-width: 576px) {
    width: 44px;
    height: 44px;
    
    i {
      font-size: 22px;
    }
  }
}

.category-name {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  
  @media (max-width: 576px) {
    font-size: 13px;
  }
}

.category-count {
  font-size: 12px;
  color: #909399;
}

.food-section {
  padding-top: 20px;
  padding-bottom: 40px;
}

.food-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  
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
