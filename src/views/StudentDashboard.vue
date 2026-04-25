<template>
  <div class="page">
    <div class="top">
      <h2>学生端</h2>
      <div>
        <el-button @click="showPwd = true">修改密码</el-button>
        <el-button type="danger" @click="logout">退出登录</el-button>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :span="8">
        <el-card>
          <template #header>个人信息</template>
          <div>账号：{{ data.profile?.username }}</div>
          <div>姓名：{{ data.profile?.realName }}</div>
          <div>班级：{{ (data.profile?.classes || []).join('、') }}</div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card>
          <template #header>通知消息</template>
          <el-timeline>
            <el-timeline-item
              v-for="item in data.notifications"
              :key="item.id"
              :timestamp="item.createdAt">
              {{ item.title }}：{{ item.message }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 16px">
      <template #header>作业查看与提交</template>
      <el-table :data="data.assignments || []" border>
        <el-table-column prop="title" label="作业标题" />
        <el-table-column prop="deadline" label="截止时间" width="180" />
        <el-table-column prop="submitStatus" label="提交状态" width="100" />
        <el-table-column prop="score" label="成绩" width="80" />
        <el-table-column label="查重率" width="100">
          <template #default="{ row }">
            {{ row.plagiarismRate === null ? '-' : `${(row.plagiarismRate * 100).toFixed(2)}%` }}
          </template>
        </el-table-column>
        <el-table-column label="下载附件" width="120">
          <template #default="{ row }">
            <el-link v-if="row.attachmentUrl" :href="row.attachmentUrl" target="_blank">下载</el-link>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button link type="primary" @click="openSubmit(row)">提交作业</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="submitVisible" title="提交作业" width="620px">
      <el-form :model="submitForm" label-width="95px">
        <el-form-item label="作业标题">
          <el-input v-model="submitForm.title" disabled />
        </el-form-item>
        <el-form-item label="文本内容">
          <el-input
            v-model="submitForm.content"
            type="textarea"
            :rows="6"
            placeholder="文本作业请在此输入内容，提交即查重" />
        </el-form-item>
        <el-form-item label="文件链接">
          <el-input v-model="submitForm.fileUrl" placeholder="非文本作业可填写网盘链接" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="submitVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmit">确认提交</el-button>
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
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { clearSession, getSession } from '../utils/auth'
import { changePassword, getStudentDashboard, submitAssignment } from '../services/systemService'

const router = useRouter()
const session = getSession()
const submitVisible = ref(false)
const showPwd = ref(false)
const submitForm = reactive({ assignmentId: null, title: '', content: '', fileUrl: '' })
const pwdForm = reactive({ oldPwd: '', newPwd: '' })
const data = reactive({ profile: null, assignments: [], notifications: [] })

async function load() {
  Object.assign(data, await getStudentDashboard(session.user.id))
}

function openSubmit(row) {
  submitForm.assignmentId = row.id
  submitForm.title = row.title
  submitForm.content = ''
  submitForm.fileUrl = ''
  submitVisible.value = true
}

async function onSubmit() {
  await submitAssignment(session.user.id, submitForm.assignmentId, submitForm.content, submitForm.fileUrl)
  submitVisible.value = false
  ElMessage.success('提交成功，已执行查重')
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
</style>
