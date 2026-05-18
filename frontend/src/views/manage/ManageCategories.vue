<template>
  <div class="manage-categories-page page-container">
    <div class="page-header">
      <h1 class="page-title">分类管理</h1>
      <el-button type="primary" icon="el-icon-plus" @click="handleAdd">添加分类</el-button>
    </div>
    
    <el-table
      :data="categories"
      v-loading="loading"
      stripe
      style="width: 100%"
    >
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="图标" width="80">
        <template slot-scope="scope">
          <i :class="scope.row.icon || 'el-icon-food'" style="font-size: 24px; color: #ff6b6b"></i>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="名称" min-width="150" />
      <el-table-column prop="description" label="描述" min-width="200" />
      <el-table-column prop="foodCount" label="美食数量" width="100" />
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template slot-scope="scope">
          <el-button type="text" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="text" class="danger-btn" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 添加/编辑弹窗 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="categoryForm"
        :model="categoryForm"
        :rules="categoryRules"
        label-width="80px"
      >
        <el-form-item label="名称" prop="name">
          <el-input v-model="categoryForm.name" placeholder="请输入分类名称" />
        </el-form-item>
        
        <el-form-item label="描述">
          <el-input
            v-model="categoryForm.description"
            type="textarea"
            :rows="2"
            placeholder="请输入描述"
          />
        </el-form-item>
        
        <el-form-item label="图标">
          <el-input v-model="categoryForm.icon" placeholder="Element UI图标类名，如 el-icon-food" />
        </el-form-item>
        
        <el-form-item label="排序">
          <el-input-number v-model="categoryForm.sortOrder" :min="0" />
        </el-form-item>
        
        <el-form-item label="状态">
          <el-switch
            v-model="categoryForm.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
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
export default {
  name: 'ManageCategories',
  
  data() {
    return {
      categories: [],
      loading: false,
      dialogVisible: false,
      dialogTitle: '添加分类',
      editingId: null,
      categoryForm: {
        name: '',
        description: '',
        icon: '',
        sortOrder: 0,
        status: 1
      },
      categoryRules: {
        name: [
          { required: true, message: '请输入分类名称', trigger: 'blur' }
        ]
      },
      saveLoading: false
    }
  },
  
  created() {
    this.loadCategories()
  },
  
  methods: {
    async loadCategories() {
      this.loading = true
      try {
        const res = await this.$api.category.getAll()
        this.categories = res.data || []
        this.$store.dispatch('setCategories', this.categories)
      } catch (error) {
        console.error('加载分类失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    handleAdd() {
      this.dialogTitle = '添加分类'
      this.editingId = null
      this.categoryForm = {
        name: '',
        description: '',
        icon: '',
        sortOrder: 0,
        status: 1
      }
      this.dialogVisible = true
    },
    
    handleEdit(row) {
      this.dialogTitle = '编辑分类'
      this.editingId = row.id
      this.categoryForm = {
        name: row.name,
        description: row.description || '',
        icon: row.icon || '',
        sortOrder: row.sortOrder || 0,
        status: row.status
      }
      this.dialogVisible = true
    },
    
    handleDelete(row) {
      if (row.foodCount > 0) {
        this.$message.warning('该分类下有美食，无法删除')
        return
      }
      
      this.$confirm(`确定要删除"${row.name}"分类吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await this.$api.category.delete(row.id)
          this.$message.success('删除成功')
          this.loadCategories()
        } catch (error) {
          console.error('删除失败:', error)
        }
      }).catch(() => {})
    },
    
    handleSave() {
      this.$refs.categoryForm.validate(async valid => {
        if (!valid) return
        
        this.saveLoading = true
        try {
          if (this.editingId) {
            await this.$api.category.update(this.editingId, this.categoryForm)
            this.$message.success('更新成功')
          } else {
            await this.$api.category.create(this.categoryForm)
            this.$message.success('添加成功')
          }
          this.dialogVisible = false
          this.loadCategories()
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
.manage-categories-page {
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

.el-table {
  background: #fff;
  border-radius: 8px;
}

.danger-btn {
  color: #f56c6c !important;
}
</style>
