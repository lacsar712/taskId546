<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-left">
        <div class="login-brand">
          <i class="el-icon-food"></i>
          <h1>美食管理系统</h1>
        </div>
        <p class="login-slogan">发现美食，分享快乐</p>
      </div>
      
      <div class="login-right">
        <div class="login-form-wrapper">
          <h2 class="form-title">欢迎登录</h2>
          <p class="form-subtitle">请输入您的账号信息</p>
          
          <el-form
            ref="loginForm"
            :model="form"
            :rules="rules"
            class="login-form"
            @submit.native.prevent="handleLogin"
          >
            <el-form-item prop="username">
              <el-input
                v-model="form.username"
                placeholder="用户名"
                prefix-icon="el-icon-user"
                size="large"
              />
            </el-form-item>
            
            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="密码"
                prefix-icon="el-icon-lock"
                size="large"
                show-password
              />
            </el-form-item>
            
            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="loading"
                class="login-btn"
                native-type="submit"
              >
                {{ loading ? '登录中...' : '登录' }}
              </el-button>
            </el-form-item>
          </el-form>
          
          <div class="login-footer">
            <span>还没有账号？</span>
            <router-link to="/register">立即注册</router-link>
          </div>
          
          <div class="demo-accounts">
            <p class="demo-title">演示账号</p>
            <div class="demo-list">
              <div class="demo-item" @click="fillAccount('admin', '123456')">
                <span class="demo-role">管理员</span>
                <span class="demo-info">admin / 123456</span>
              </div>
              <div class="demo-item" @click="fillAccount('user', '123456')">
                <span class="demo-role">普通用户</span>
                <span class="demo-info">user / 123456</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Login',
  
  data() {
    return {
      form: {
        username: '',
        password: ''
      },
      rules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 50, message: '用户名长度在3-50之间', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 50, message: '密码长度在6-50之间', trigger: 'blur' }
        ]
      },
      loading: false
    }
  },
  
  methods: {
    fillAccount(username, password) {
      this.form.username = username
      this.form.password = password
    },
    
    handleLogin() {
      this.$refs.loginForm.validate(async valid => {
        if (!valid) return
        
        this.loading = true
        try {
          const res = await this.$api.auth.login(this.form)
          
          this.$store.dispatch('login', {
            token: res.data.token,
            user: res.data.user
          })
          
          this.$message.success('登录成功')
          
          const redirect = this.$route.query.redirect || '/'
          this.$router.push(redirect)
        } catch (error) {
          console.error('登录失败:', error)
        } finally {
          this.loading = false
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-container {
  display: flex;
  width: 100%;
  max-width: 900px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  overflow: hidden;
  
  @media (max-width: 768px) {
    flex-direction: column;
    max-width: 400px;
  }
}

.login-left {
  flex: 1;
  background: linear-gradient(135deg, #ff6b6b 0%, #ff9a8b 100%);
  padding: 60px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  color: #fff;
  
  @media (max-width: 768px) {
    padding: 40px 20px;
  }
}

.login-brand {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
  
  i {
    font-size: 64px;
    margin-bottom: 16px;
    
    @media (max-width: 768px) {
      font-size: 48px;
    }
  }
  
  h1 {
    font-size: 28px;
    font-weight: 600;
    
    @media (max-width: 768px) {
      font-size: 22px;
    }
  }
}

.login-slogan {
  font-size: 16px;
  opacity: 0.9;
}

.login-right {
  flex: 1;
  padding: 60px 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  
  @media (max-width: 768px) {
    padding: 40px 24px;
  }
}

.login-form-wrapper {
  width: 100%;
  max-width: 320px;
}

.form-title {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  
  @media (max-width: 768px) {
    font-size: 24px;
  }
}

.form-subtitle {
  font-size: 14px;
  color: #909399;
  margin-bottom: 32px;
}

.login-form {
  .el-form-item {
    margin-bottom: 24px;
  }
  
  ::v-deep .el-input__inner {
    height: 48px;
    border-radius: 8px;
    
    @media (max-width: 768px) {
      height: 44px;
    }
  }
}

.login-btn {
  width: 100%;
  height: 48px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  
  @media (max-width: 768px) {
    height: 44px;
  }
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 14px;
  color: #909399;
  
  a {
    color: #ff6b6b;
    text-decoration: none;
    font-weight: 500;
    margin-left: 4px;
    
    &:hover {
      text-decoration: underline;
    }
  }
}

.demo-accounts {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px dashed #e4e7ed;
}

.demo-title {
  font-size: 12px;
  color: #909399;
  margin-bottom: 12px;
  text-align: center;
}

.demo-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.demo-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 16px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover {
    background: #fff5f5;
  }
}

.demo-role {
  font-size: 12px;
  color: #ff6b6b;
  font-weight: 500;
}

.demo-info {
  font-size: 12px;
  color: #606266;
  font-family: monospace;
}
</style>
