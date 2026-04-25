<template>
  <div class="page">
    <div class="top">
      <h2>教师端</h2>
      <div>
        <el-button @click="showPwd = true">修改密码</el-button>
        <el-button type="danger" @click="logout">退出登录</el-button>
      </div>
    </div>

    <el-tabs>
      <el-tab-pane label="个人信息">
        <el-card>
          <p>账号：{{ data.profile?.username }}</p>
          <p>姓名：{{ data.profile?.realName }}</p>
          <p>管理班级：{{ (data.profile?.classes || []).join('、') }}</p>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="作业发布">
        <el-card>
          <el-form :model="pubForm" inline>
            <el-form-item label="标题"><el-input v-model="pubForm.title" /></el-form-item>
            <el-form-item label="班级">
              <el-select v-model="pubForm.classId" style="width: 140px">
                <el-option v-for="item in data.classes" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="类型">
              <el-select v-model="pubForm.type" style="width: 120px">
                <el-option label="文本型" value="text" />
                <el-option label="非文本型" value="file" />
              </el-select>
            </el-form-item>
            <el-form-item label="截止"><el-input v-model="pubForm.deadline" /></el-form-item>
            <el-form-item><el-button type="primary" @click="onPublish">发布作业</el-button></el-form-item>
          </el-form>
          <el-input v-model="pubForm.content" type="textarea" :rows="3" placeholder="作业内容要求" />
          <el-input v-model="pubForm.attachmentUrl" style="margin-top: 8px" placeholder="附件下载链接" />
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="批改与查重">
        <el-card>
          <el-table :data="data.submissions" border>
            <el-table-column prop="assignmentTitle" label="作业" />
            <el-table-column prop="studentName" label="学生" width="100" />
            <el-table-column prop="submittedAt" label="提交时间" width="180" />
            <el-table-column label="查重率" width="100">
              <template #default="{ row }">{{ ((row.plagiarismRate || 0) * 100).toFixed(2) }}%</template>
            </el-table-column>
            <el-table-column label="疑似重复对象">
              <template #default="{ row }">
                <span v-if="row.plagiarismReport?.length">
                  {{ row.plagiarismReport[0].comparedStudent }}（{{ row.plagiarismReport[0].similarity }}%）
                </span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }"><el-button link type="primary" @click="openGrade(row)">评分</el-button></template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="学情分析">
        <el-card>
          <el-table :data="report" border>
            <el-table-column prop="title" label="作业" />
            <el-table-column label="完成率">
              <template #default="{ row }">
                <el-progress :percentage="row.completionRate" />
              </template>
            </el-table-column>
            <el-table-column prop="avgScore" label="平均分" width="100" />
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="gradeVisible" title="作业评分" width="420px">
      <el-form :model="gradeForm" label-width="80px">
        <el-form-item label="分数"><el-input-number v-model="gradeForm.score" :min="0" :max="100" /></el-form-item>
        <el-form-item label="评语"><el-input v-model="gradeForm.feedback" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="gradeVisible = false">取消</el-button>
        <el-button type="primary" @click="onGrade">确认</el-button>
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
import {
  changePassword,
  getLearningReport,
  getTeacherDashboard,
  gradeSubmission,
  publishAssignment
} from '../services/systemService'

const router = useRouter()
const session = getSession()
const data = reactive({ profile: null, classes: [], assignments: [], submissions: [] })
const report = ref([])
const gradeVisible = ref(false)
const showPwd = ref(false)
const gradeForm = reactive({ id: null, score: 60, feedback: '' })
const pwdForm = reactive({ oldPwd: '', newPwd: '' })
const pubForm = reactive({
  title: '',
  classId: 1,
  type: 'text',
  content: '',
  attachmentUrl: '',
  deadline: '2026-04-30 23:59:59'
})

async function load() {
  Object.assign(data, await getTeacherDashboard(session.user.id))
  report.value = await getLearningReport(session.user.id)
}

async function onPublish() {
  await publishAssignment(session.user.id, { ...pubForm })
  ElMessage.success('作业发布成功')
  await load()
}

function openGrade(row) {
  gradeForm.id = row.id
  gradeForm.score = row.score ?? 60
  gradeForm.feedback = row.feedback ?? ''
  gradeVisible.value = true
}

async function onGrade() {
  await gradeSubmission(gradeForm.id, gradeForm.score, gradeForm.feedback)
  gradeVisible.value = false
  ElMessage.success('批改成功')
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
