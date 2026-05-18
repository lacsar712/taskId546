<template>
  <div class="manage-foods-page page-container">
    <div class="page-header">
      <h1 class="page-title">美食管理</h1>
      <el-button type="primary" icon="el-icon-plus" @click="handleAdd">添加美食</el-button>
    </div>
    
    <div class="filter-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索美食..."
        prefix-icon="el-icon-search"
        clearable
        style="width: 240px"
        @keyup.enter.native="loadFoods"
        @clear="loadFoods"
      />
      <el-button @click="loadFoods">搜索</el-button>
    </div>
    
    <el-table
      :data="foodList"
      v-loading="loading"
      stripe
      style="width: 100%"
    >
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="图片" width="100">
        <template slot-scope="scope">
          <el-image
            v-if="scope.row.image"
            :src="scope.row.image"
            fit="cover"
            style="width: 60px; height: 60px; border-radius: 8px"
          />
          <span v-else class="no-image">无图</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="名称" min-width="150" />
      <el-table-column prop="categoryName" label="分类" width="120" />
      <el-table-column prop="difficulty" label="难度" width="100" />
      <el-table-column label="评分" width="100">
        <template slot-scope="scope">
          <el-rate :value="scope.row.avgRating || 0" disabled :max="5" />
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览" width="80" />
      <el-table-column prop="favoriteCount" label="收藏" width="80" />
      <el-table-column label="操作" width="180" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="text" @click="handleView(scope.row)">查看</el-button>
          <el-button type="text" class="danger-btn" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination-container" v-if="total > 0">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="pageSize"
        :current-page.sync="currentPage"
        @current-change="loadFoods"
      />
    </div>
    
    <!-- 添加/编辑弹窗 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="foodForm"
        :model="foodForm"
        :rules="foodRules"
        label-width="100px"
      >
        <el-form-item label="美食名称" prop="name">
          <el-input v-model="foodForm.name" placeholder="请输入美食名称" />
        </el-form-item>
        
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="foodForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="cat in categories"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="图片URL">
          <el-input v-model="foodForm.image" placeholder="请输入图片URL" />
        </el-form-item>
        
        <el-form-item label="参考价格">
          <el-input-number v-model="foodForm.price" :min="0" :precision="2" placeholder="价格" />
        </el-form-item>
        
        <el-form-item label="烹饪时间">
          <el-input v-model="foodForm.cookingTime" placeholder="如：30分钟" />
        </el-form-item>
        
        <el-form-item label="难度">
          <el-select v-model="foodForm.difficulty" placeholder="请选择难度">
            <el-option label="简单" value="简单" />
            <el-option label="中等" value="中等" />
            <el-option label="困难" value="困难" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="简介">
          <el-input
            v-model="foodForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入简介"
          />
        </el-form-item>
        
        <el-form-item label="食材">
          <el-input
            v-model="foodForm.ingredients"
            type="textarea"
            :rows="3"
            placeholder="请输入食材清单"
          />
        </el-form-item>
        
        <el-form-item label="做法">
          <el-input
            v-model="foodForm.steps"
            type="textarea"
            :rows="5"
            placeholder="请输入烹饪步骤"
          />
        </el-form-item>
        
        <el-form-item label="小贴士">
          <el-input
            v-model="foodForm.tips"
            type="textarea"
            :rows="2"
            placeholder="请输入小贴士"
          />
        </el-form-item>
      </el-form>
      
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saveLoading">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { mapState } from 'vuex'

export default {
  name: 'ManageFoods',
  
  data() {
    return {
      foodList: [],
      loading: false,
      keyword: '',
      currentPage: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      dialogTitle: '添加美食',
      editingId: null,
      foodForm: {
        name: '',
        categoryId: null,
        description: '',
        image: '',
        price: null,
        cookingTime: '',
        difficulty: '',
        ingredients: '',
        steps: '',
        tips: ''
      },
      foodRules: {
        name: [
          { required: true, message: '请输入美食名称', trigger: 'blur' }
        ],
        categoryId: [
          { required: true, message: '请选择分类', trigger: 'change' }
        ]
      },
      saveLoading: false
    }
  },
  
  computed: {
    ...mapState(['categories'])
  },
  
  created() {
    this.loadCategories()
    this.loadFoods()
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
    
    async loadFoods() {
      this.loading = true
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize
        }
        if (this.keyword) {
          params.keyword = this.keyword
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
    
    handleAdd() {
      this.dialogTitle = '添加美食'
      this.editingId = null
      this.foodForm = {
        name: '',
        categoryId: null,
        description: '',
        image: '',
        price: null,
        cookingTime: '',
        difficulty: '',
        ingredients: '',
        steps: '',
        tips: ''
      }
      this.dialogVisible = true
    },
    
    handleEdit(row) {
      this.dialogTitle = '编辑美食'
      this.editingId = row.id
      this.foodForm = {
        name: row.name,
        categoryId: row.categoryId,
        description: row.description || '',
        image: row.image || '',
        price: row.price,
        cookingTime: row.cookingTime || '',
        difficulty: row.difficulty || '',
        ingredients: row.ingredients || '',
        steps: row.steps || '',
        tips: row.tips || ''
      }
      this.dialogVisible = true
    },
    
    handleView(row) {
      this.$router.push(`/foods/${row.id}`)
    },
    
    handleDelete(row) {
      this.$confirm(`确定要删除"${row.name}"吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await this.$api.food.delete(row.id)
          this.$message.success('删除成功')
          this.loadFoods()
        } catch (error) {
          console.error('删除失败:', error)
        }
      }).catch(() => {})
    },
    
    handleSave() {
      this.$refs.foodForm.validate(async valid => {
        if (!valid) return
        
        this.saveLoading = true
        try {
          if (this.editingId) {
            await this.$api.food.update(this.editingId, this.foodForm)
            this.$message.success('更新成功')
          } else {
            await this.$api.food.create(this.foodForm)
            this.$message.success('添加成功')
          }
          this.dialogVisible = false
          this.loadFoods()
        } catch (error) {
          console.error('保存失败:', error)
        } finally {
          this.saveLoading = false
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.manage-foods-page {
  padding-top: 24px;
  padding-bottom: 40px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.filter-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
}

.el-table {
  background: #fff;
  border-radius: 8px;
}

.no-image {
  color: #c0c4cc;
  font-size: 12px;
}

.danger-btn {
  color: #f56c6c !important;
}
</style>
