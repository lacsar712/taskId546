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
          <i class="el-icon-edit"></i>
          <span class="stat-value">{{ user.role === 'ADMIN' ? '管理员' : '普通用户' }}</span>
          <span class="stat-label">角色身份</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapState } from 'vuex'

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
      favoriteCount: 0
    }
  },
  
  computed: {
    ...mapState(['user'])
  },
  
  created() {
    this.initForm()
    this.loadFavoriteCount()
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
.stats-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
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
</style>
