<template>
  <div class="food-list-page page-container">
    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-left">
        <el-select
          v-model="filters.categoryId"
          placeholder="全部分类"
          clearable
          @change="handleFilterChange"
        >
          <el-option
            v-for="cat in categories"
            :key="cat.id"
            :label="cat.name"
            :value="cat.id"
          />
        </el-select>
        
        <el-input
          v-model="filters.keyword"
          placeholder="搜索美食..."
          prefix-icon="el-icon-search"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleSearch"
          @clear="handleSearch"
        />
        <el-button type="primary" icon="el-icon-search" @click="handleSearch">搜索</el-button>
      </div>
      
      <div class="filter-right">
        <span class="total-count">共 {{ total }} 道美食</span>
      </div>
    </div>
    
    <!-- 美食列表 -->
    <div class="food-grid" v-loading="loading">
      <food-card
        v-for="food in foodList"
        :key="food.id"
        :food="food"
        @click="goToDetail(food.id)"
      />
    </div>
    
    <!-- 空状态 -->
    <div v-if="!loading && foodList.length === 0" class="empty-container">
      <i class="el-icon-food empty-icon"></i>
      <p class="empty-text">暂无美食数据</p>
      <el-button type="primary" plain @click="resetFilters">重置筛选</el-button>
    </div>
    
    <!-- 分页 -->
    <div class="pagination-container" v-if="total > 0">
      <el-pagination
        background
        layout="prev, pager, next, jumper"
        :total="total"
        :page-size="pageSize"
        :current-page.sync="currentPage"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'
import FoodCard from '@/components/FoodCard.vue'

export default {
  name: 'FoodList',
  
  components: {
    FoodCard
  },
  
  data() {
    return {
      foodList: [],
      loading: false,
      currentPage: 1,
      pageSize: 12,
      total: 0,
      filters: {
        categoryId: null,
        keyword: ''
      }
    }
  },
  
  computed: {
    ...mapState(['categories'])
  },
  
  watch: {
    '$route.query': {
      handler(query) {
        if (query.categoryId) {
          this.filters.categoryId = Number(query.categoryId)
        }
        if (query.keyword) {
          this.filters.keyword = query.keyword
        }
        this.currentPage = 1
        this.loadFoodList()
      },
      immediate: true
    }
  },
  
  created() {
    this.loadCategories()
  },
  
  methods: {
    async loadCategories() {
      if (this.categories.length === 0) {
        try {
          const res = await this.$api.category.getAll()
          this.$store.dispatch('setCategories', res.data || [])
        } catch (error) {
          console.error('加载分类失败:', error)
        }
      }
    },
    
    async loadFoodList() {
      this.loading = true
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize
        }
        
        if (this.filters.categoryId) {
          params.categoryId = this.filters.categoryId
        }
        if (this.filters.keyword) {
          params.keyword = this.filters.keyword
        }
        
        const res = await this.$api.food.getList(params)
        this.foodList = res.data.records || []
        this.total = res.data.total || 0
      } catch (error) {
        console.error('加载美食列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    handleFilterChange() {
      this.currentPage = 1
      this.updateRoute()
      this.loadFoodList()
    },
    
    handleSearch() {
      this.currentPage = 1
      this.updateRoute()
      this.loadFoodList()
    },
    
    handlePageChange(page) {
      this.currentPage = page
      this.loadFoodList()
      window.scrollTo({ top: 0, behavior: 'smooth' })
    },
    
    updateRoute() {
      const query = {}
      if (this.filters.categoryId) {
        query.categoryId = this.filters.categoryId
      }
      if (this.filters.keyword) {
        query.keyword = this.filters.keyword
      }
      this.$router.replace({ query })
    },
    
    resetFilters() {
      this.filters = {
        categoryId: null,
        keyword: ''
      }
      this.currentPage = 1
      this.$router.replace({ query: {} })
      this.loadFoodList()
    },
    
    goToDetail(id) {
      this.$router.push(`/foods/${id}`)
    }
  }
}
</script>

<style lang="scss" scoped>
.food-list-page {
  padding-top: 24px;
  padding-bottom: 40px;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 24px;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.filter-left {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  
  @media (max-width: 576px) {
    width: 100%;
    
    .el-select, .el-input {
      width: 100% !important;
    }
    
    .el-button {
      width: 100%;
    }
  }
}

.filter-right {
  .total-count {
    color: #909399;
    font-size: 14px;
  }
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
