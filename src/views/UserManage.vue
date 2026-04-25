<template>
  <el-card shadow="never" class="box-card">
    <template #header>
      <div class="card-header">
        <el-button type="primary" @click="fetchData">刷新数据</el-button>
        <span style="color: #909399; font-size: 14px; margin-left: 15px;">
          (提示：如果后端未启动，将展示模拟数据)
        </span>
      </div>
    </template>

    <el-table :data="tableData" border style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="系统ID" width="100" align="center" />
      <el-table-column prop="username" label="登录账号(学号/工号)" align="center" />
      <el-table-column prop="realName" label="真实姓名" align="center" />
      <el-table-column prop="role" label="身份" align="center" width="150">
        <template #default="scope">
          <el-tag :type="scope.row.role === 1 ? 'warning' : 'success'">
            {{ scope.row.role === 1 ? '教师' : '学生' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="200">
        <template #default="scope">
          <el-button size="small" type="primary" link>编辑</el-button>
          <el-button size="small" type="danger" link>删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const loading = ref(false)

const fetchData = () => {
  loading.value = true
  // 尝试请求 Spring Boot 接口
  request.get('/api/admin/users').then(res => {
    tableData.value = typeof res === 'string' ? JSON.parse(res) : (res || [])
    ElMessage.success('成功获取真实后端数据！')
  }).catch(() => {
    // 请求失败则使用模拟数据
    tableData.value = [
      { id: 101, username: 'teacher_liu', realName: '刘老师', role: 1 },
      { id: 102, username: '222022603052002', realName: '田鸿祥', role: 2 }
    ]
    ElMessage.warning('后端未连接，已加载模拟数据')
  }).finally(() => {
    loading.value = false
  })
}

// 页面加载时自动获取数据
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.card-header { display: flex; align-items: center; }
</style>