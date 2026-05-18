<template>
  <div class="food-card" @click="$emit('click')">
    <div class="food-image">
      <img v-if="food.image" :src="food.image" :alt="food.name" @error="handleImageError" />
      <div v-else class="image-placeholder">
        <i class="el-icon-picture-outline"></i>
      </div>
      <div class="food-badge" v-if="food.difficulty">
        {{ food.difficulty }}
      </div>
    </div>
    <div class="food-info">
      <h3 class="food-name">{{ food.name }}</h3>
      <p class="food-desc">{{ food.description || '暂无描述' }}</p>
      <div class="food-meta">
        <div class="food-rating" v-if="food.avgRating > 0">
          <el-rate
            :value="food.avgRating"
            disabled
            show-score
            :colors="['#ff6b6b', '#ff6b6b', '#ff6b6b']"
            score-template="{value}"
          />
        </div>
        <div class="food-stats">
          <span><i class="el-icon-view"></i> {{ food.viewCount || 0 }}</span>
          <span><i class="el-icon-star-on"></i> {{ food.favoriteCount || 0 }}</span>
        </div>
      </div>
      <div class="food-price" v-if="food.price">
        ¥{{ food.price }}
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'FoodCard',
  
  props: {
    food: {
      type: Object,
      required: true
    }
  },
  
  methods: {
    handleImageError(e) {
      e.target.style.display = 'none'
    }
  }
}
</script>

<style lang="scss" scoped>
.food-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  
  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 12px 32px rgba(0, 0, 0, 0.12);
    
    .food-image img {
      transform: scale(1.05);
    }
  }
}

.food-image {
  position: relative;
  height: 180px;
  overflow: hidden;
  background: #f5f7fa;
  
  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.5s ease;
  }
  
  @media (max-width: 576px) {
    height: 140px;
  }
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  
  i {
    font-size: 48px;
    color: #c0c4cc;
  }
}

.food-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  background: rgba(255, 107, 107, 0.9);
  color: #fff;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.food-info {
  padding: 16px;
  
  @media (max-width: 576px) {
    padding: 12px;
  }
}

.food-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  
  @media (max-width: 576px) {
    font-size: 14px;
  }
}

.food-desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.5;
  height: 39px;
  
  @media (max-width: 576px) {
    font-size: 12px;
    height: 36px;
  }
}

.food-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.food-rating {
  ::v-deep .el-rate {
    height: 20px;
    
    .el-rate__icon {
      font-size: 14px;
      margin-right: 2px;
    }
    
    .el-rate__text {
      font-size: 12px;
      color: #ff6b6b;
    }
  }
}

.food-stats {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #909399;
  
  span {
    display: flex;
    align-items: center;
    gap: 4px;
  }
}

.food-price {
  font-size: 18px;
  font-weight: 600;
  color: #ff6b6b;
  
  @media (max-width: 576px) {
    font-size: 16px;
  }
}
</style>
