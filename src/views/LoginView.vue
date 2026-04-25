<template>
  <div class="login-page">
    <el-card class="login-card">
      <template #header>
        <div class="title-wrap">
          <h2>智能作业查重与管理系统</h2>
          <p>移动端与后台一体化演示系统</p>
        </div>
      </template>
      <el-form :model="form" label-width="80px">
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width: 100%">
            <el-option label="管理员" value="admin" />
            <el-option label="教师" value="teacher" />
            <el-option label="学生" value="student" />
          </el-select>
        </el-form-item>
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-button type="primary" style="width: 100%" @click="onLogin">登录系统</el-button>
      </el-form>
      <el-alert
        style="margin-top: 14px"
        type="info"
        :closable="false"
        title="测试账号：admin/teacher001/student001，统一密码：123456"
      />
    </el-card>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, roles } from '../services/systemService'
import { saveSession } from '../utils/auth'

const router = useRouter()
const form = reactive({
  role: roles.ADMIN,
  username: 'admin',
  password: '123456'
})

async function onLogin() {
  try {
    const result = await login(form.username, form.password, form.role)
    saveSession(result)
    ElMessage.success('登录成功')
    if (result.user.role === roles.ADMIN) router.push('/admin')
    if (result.user.role === roles.TEACHER) router.push('/teacher')
    if (result.user.role === roles.STUDENT) router.push('/student')
  } catch (error) {
    ElMessage.error(error.message)
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #2b5ce6, #4bb8ff);
}

.login-card {
  width: 480px;
}

.title-wrap h2 {
  margin: 0;
}

.title-wrap p {
  margin: 8px 0 0;
  color: #888;
}
</style>
