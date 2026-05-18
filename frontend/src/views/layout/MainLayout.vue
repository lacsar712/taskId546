<template>
  <div class="main-layout">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/')">
          <i class="el-icon-food"></i>
          <span>美食管理系统</span>
        </div>
        
        <nav class="nav-menu">
          <router-link to="/" class="nav-item">首页</router-link>
          <router-link to="/foods" class="nav-item">美食列表</router-link>
          <template v-if="isLoggedIn">
            <router-link to="/favorites" class="nav-item">我的收藏</router-link>
            <router-link to="/browse-history" class="nav-item">最近浏览</router-link>
            <router-link to="/manage/foods" class="nav-item">美食管理</router-link>
            <router-link v-if="isAdmin" to="/manage/categories" class="nav-item">分类管理</router-link>
          </template>
        </nav>
        
        <div class="user-area">
          <template v-if="isLoggedIn">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="32" :src="user.avatar" icon="el-icon-user-solid"></el-avatar>
                <span class="username">{{ nickname }}</span>
                <i class="el-icon-arrow-down"></i>
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="profile">
                  <i class="el-icon-user"></i> 个人中心
                </el-dropdown-item>
                <el-dropdown-item command="favorites">
                  <i class="el-icon-star-off"></i> 我的收藏
                </el-dropdown-item>
                <el-dropdown-item command="browseHistory">
                  <i class="el-icon-time"></i> 最近浏览
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <i class="el-icon-switch-button"></i> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="text" @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" size="small" round @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
        
        <!-- 移动端菜单按钮 -->
        <div class="mobile-menu-btn" @click="mobileMenuVisible = true">
          <i class="el-icon-menu"></i>
        </div>
      </div>
    </header>
    
    <!-- 移动端侧边菜单 -->
    <el-drawer
      :visible.sync="mobileMenuVisible"
      direction="ltr"
      size="70%"
      :show-close="false"
    >
      <div class="mobile-menu">
        <div class="mobile-menu-header">
          <i class="el-icon-food"></i>
          <span>美食管理系统</span>
        </div>
        <div class="mobile-menu-items">
          <router-link to="/" class="mobile-menu-item" @click.native="mobileMenuVisible = false">
            <i class="el-icon-s-home"></i> 首页
          </router-link>
          <router-link to="/foods" class="mobile-menu-item" @click.native="mobileMenuVisible = false">
            <i class="el-icon-food"></i> 美食列表
          </router-link>
          <template v-if="isLoggedIn">
            <router-link to="/favorites" class="mobile-menu-item" @click.native="mobileMenuVisible = false">
              <i class="el-icon-star-on"></i> 我的收藏
            </router-link>
            <router-link to="/browse-history" class="mobile-menu-item" @click.native="mobileMenuVisible = false">
              <i class="el-icon-time"></i> 最近浏览
            </router-link>
            <router-link to="/manage/foods" class="mobile-menu-item" @click.native="mobileMenuVisible = false">
              <i class="el-icon-edit"></i> 美食管理
            </router-link>
            <router-link v-if="isAdmin" to="/manage/categories" class="mobile-menu-item" @click.native="mobileMenuVisible = false">
              <i class="el-icon-folder"></i> 分类管理
            </router-link>
          </template>
        </div>
        <div class="mobile-menu-footer" v-if="isLoggedIn">
          <el-button type="danger" plain @click="handleLogout">退出登录</el-button>
        </div>
        <div class="mobile-menu-footer" v-else>
          <el-button type="primary" @click="$router.push('/login'); mobileMenuVisible = false">登录</el-button>
          <el-button @click="$router.push('/register'); mobileMenuVisible = false">注册</el-button>
        </div>
      </div>
    </el-drawer>
    
    <!-- 主内容区 -->
    <main class="main-content">
      <router-view />
    </main>
    
    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-content">
        <p>&copy; 2024 美食管理系统. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script>
import { mapGetters, mapState } from 'vuex'

export default {
  name: 'MainLayout',
  
  data() {
    return {
      mobileMenuVisible: false
    }
  },
  
  computed: {
    ...mapState(['user']),
    ...mapGetters(['isLoggedIn', 'isAdmin', 'nickname'])
  },
  
  methods: {
    handleCommand(command) {
      switch (command) {
        case 'profile':
          this.$router.push('/profile')
          break
        case 'favorites':
          this.$router.push('/favorites')
          break
        case 'browseHistory':
          this.$router.push('/browse-history')
          break
        case 'logout':
          this.handleLogout()
          break
      }
    },
    
    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$store.dispatch('logout')
        this.$router.push('/')
        this.$message.success('已退出登录')
        this.mobileMenuVisible = false
      }).catch(() => {})
    }
  }
}
</script>

<style lang="scss" scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 64px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  z-index: 1000;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  font-size: 20px;
  font-weight: 600;
  color: #ff6b6b;
  cursor: pointer;
  
  i {
    font-size: 28px;
    margin-right: 8px;
  }
}

.nav-menu {
  flex: 1;
  display: flex;
  justify-content: center;
  gap: 32px;
  
  @media (max-width: 768px) {
    display: none;
  }
}

.nav-item {
  color: #606266;
  text-decoration: none;
  font-size: 15px;
  padding: 8px 0;
  border-bottom: 2px solid transparent;
  transition: all 0.3s;
  
  &:hover, &.router-link-active {
    color: #ff6b6b;
    border-bottom-color: #ff6b6b;
  }
}

.user-area {
  display: flex;
  align-items: center;
  gap: 12px;
  
  @media (max-width: 768px) {
    display: none;
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  
  .username {
    color: #303133;
    max-width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.mobile-menu-btn {
  display: none;
  font-size: 24px;
  cursor: pointer;
  color: #606266;
  margin-left: auto;
  
  @media (max-width: 768px) {
    display: block;
  }
}

.mobile-menu {
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.mobile-menu-header {
  display: flex;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: #ff6b6b;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
  
  i {
    font-size: 24px;
    margin-right: 8px;
  }
}

.mobile-menu-items {
  flex: 1;
  padding: 20px 0;
}

.mobile-menu-item {
  display: flex;
  align-items: center;
  padding: 14px 0;
  color: #606266;
  text-decoration: none;
  font-size: 15px;
  border-bottom: 1px solid #f5f5f5;
  
  i {
    margin-right: 12px;
    font-size: 18px;
  }
  
  &.router-link-active {
    color: #ff6b6b;
  }
}

.mobile-menu-footer {
  padding-top: 20px;
  border-top: 1px solid #eee;
  display: flex;
  gap: 12px;
  
  .el-button {
    flex: 1;
  }
}

.main-content {
  flex: 1;
  margin-top: 64px;
  min-height: calc(100vh - 64px - 60px);
}

.footer {
  background: #303133;
  padding: 20px;
  text-align: center;
}

.footer-content {
  color: #909399;
  font-size: 14px;
}
</style>
