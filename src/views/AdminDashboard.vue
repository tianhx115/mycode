<template>
  <div class="page">
    <div class="top">
      <h2>后台管理端</h2>
      <div>
        <el-button @click="showPwd = true">修改密码</el-button>
        <el-button type="danger" @click="logout">退出登录</el-button>
      </div>
    </div>

    <el-row :gutter="16" style="margin-bottom: 14px">
      <el-col :span="4"><el-statistic title="用户总数" :value="overview.totalUsers" /></el-col>
      <el-col :span="4"><el-statistic title="教师数" :value="overview.teacherCount" /></el-col>
      <el-col :span="4"><el-statistic title="学生数" :value="overview.studentCount" /></el-col>
      <el-col :span="4"><el-statistic title="班级数" :value="overview.classCount" /></el-col>
      <el-col :span="4"><el-statistic title="作业数" :value="overview.assignmentCount" /></el-col>
      <el-col :span="4"><el-statistic title="提交数" :value="overview.submissionCount" /></el-col>
    </el-row>

    <el-tabs>
      <el-tab-pane label="学生/教师用户管理">
        <el-card>
          <div class="action">
            <el-button type="primary" @click="openUserDialog()">新增用户</el-button>
          </div>
          <el-table :data="userList" border>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="username" label="账号" />
            <el-table-column prop="realName" label="姓名" />
            <el-table-column prop="role" label="角色">
              <template #default="{ row }">{{ roleLabel(row.role) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="140">
              <template #default="{ row }">
                <el-button link type="primary" @click="openUserDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="onDeleteUser(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
      <el-tab-pane label="班级管理">
        <el-card>
          <div class="action">
            <el-button type="primary" @click="openClassDialog()">新增班级</el-button>
          </div>
          <el-table :data="classList" border>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="name" label="班级名称" />
            <el-table-column prop="teacherName" label="任课教师" />
            <el-table-column label="操作" width="140">
              <template #default="{ row }">
                <el-button link type="primary" @click="openClassDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="onDeleteClass(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="userVisible" title="用户信息" width="520px">
      <el-form :model="userForm" label-width="90px">
        <el-form-item label="账号"><el-input v-model="userForm.username" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="userForm.realName" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="userForm.role" style="width: 100%">
            <el-option label="教师" :value="roles.TEACHER" />
            <el-option label="学生" :value="roles.STUDENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="密码"><el-input v-model="userForm.password" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userVisible = false">取消</el-button>
        <el-button type="primary" @click="onSaveUser">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="classVisible" title="班级信息" width="520px">
      <el-form :model="classForm" label-width="90px">
        <el-form-item label="班级名称"><el-input v-model="classForm.name" /></el-form-item>
        <el-form-item label="教师">
          <el-select v-model="classForm.teacherId" style="width: 100%">
            <el-option
              v-for="item in teacherOptions"
              :key="item.id"
              :label="item.realName"
              :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="classVisible = false">取消</el-button>
        <el-button type="primary" @click="onSaveClass">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showPwd" title="修改密码" width="420px">
      <el-form :model="pwdForm" label-width="80px">
        <el-form-item label="原密码"><el-input v-model="pwdForm.oldPwd" type="password" show-password /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="pwdForm.newPwd" type="password" show-password /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPwd = false">取消</el-button>
        <el-button type="primary" @click="onChangePwd">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { clearSession, getSession } from '../utils/auth'
import {
  changePassword,
  deleteClass,
  deleteUser,
  getAdminOverview,
  getClasses,
  getUsers,
  roleLabel,
  roles,
  saveClass,
  saveUser
} from '../services/systemService'

const router = useRouter()
const session = getSession()
const userVisible = ref(false)
const classVisible = ref(false)
const showPwd = ref(false)
const overview = reactive({
  totalUsers: 0,
  teacherCount: 0,
  studentCount: 0,
  classCount: 0,
  assignmentCount: 0,
  submissionCount: 0
})
const userList = ref([])
const classList = ref([])
const userForm = reactive({ id: null, username: '', realName: '', role: roles.STUDENT, password: '123456' })
const classForm = reactive({ id: null, name: '', teacherId: null })
const pwdForm = reactive({ oldPwd: '', newPwd: '' })
const teacherOptions = computed(() => userList.value.filter((u) => u.role === roles.TEACHER))

async function load() {
  Object.assign(overview, await getAdminOverview())
  userList.value = (await getUsers()).filter((u) => u.role !== roles.ADMIN)
  const rawClasses = await getClasses()
  const teacherMap = new Map(userList.value.filter((u) => u.role === roles.TEACHER).map((u) => [u.id, u.realName]))
  classList.value = rawClasses.map((item) => ({
    ...item,
    teacherName: teacherMap.get(item.teacherId) || '-'
  }))
}

function openUserDialog(row) {
  if (row) {
    Object.assign(userForm, { ...row, password: '' })
  } else {
    Object.assign(userForm, { id: null, username: '', realName: '', role: roles.STUDENT, password: '123456' })
  }
  userVisible.value = true
}

async function onSaveUser() {
  await saveUser({ ...userForm })
  userVisible.value = false
  ElMessage.success('保存成功')
  await load()
}

async function onDeleteUser(id) {
  await deleteUser(id)
  ElMessage.success('删除成功')
  await load()
}

function openClassDialog(row) {
  if (row) {
    Object.assign(classForm, row)
  } else {
    Object.assign(classForm, { id: null, name: '', teacherId: teacherOptions.value[0]?.id || null })
  }
  classVisible.value = true
}

async function onSaveClass() {
  await saveClass({ ...classForm })
  classVisible.value = false
  ElMessage.success('保存成功')
  await load()
}

async function onDeleteClass(id) {
  await deleteClass(id)
  ElMessage.success('删除成功')
  await load()
}

async function onChangePwd() {
  try {
    await changePassword(session.user.id, pwdForm.oldPwd, pwdForm.newPwd)
    showPwd.value = false
    ElMessage.success('密码修改成功')
  } catch (error) {
    ElMessage.error(error.message)
  }
}

function logout() {
  clearSession()
  router.push('/login')
}

load()
</script>

<style scoped>
.page {
  padding: 18px;
}

.top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.action {
  margin-bottom: 10px;
}
</style>
