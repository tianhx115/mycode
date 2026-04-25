import request from '../utils/request'

const roleToBackend = {
  admin: 'ADMIN',
  teacher: 'TEACHER',
  student: 'STUDENT'
}

const roleFromBackend = {
  ADMIN: 'admin',
  TEACHER: 'teacher',
  STUDENT: 'student'
}

const roles = {
  ADMIN: 'admin',
  TEACHER: 'teacher',
  STUDENT: 'student'
}

function normalizeUser(user) {
  if (!user) return user
  return {
    ...user,
    role: roleFromBackend[user.role] || user.role
  }
}

export async function login(username, password, role) {
  const res = await request.post('/api/auth/login', {
    username,
    password,
    role: roleToBackend[role] || role
  })
  return { ...res, user: normalizeUser(res.user) }
}

export async function changePassword(userId, oldPassword, newPassword) {
  await request.post('/api/auth/change-password', { userId, oldPassword, newPassword })
}

export async function getAdminOverview() {
  return request.get('/api/admin/overview')
}

export async function getUsers(role) {
  const list = await request.get('/api/admin/users')
  const mapped = (list || []).map(normalizeUser)
  return role ? mapped.filter((item) => item.role === role) : mapped
}

export async function saveUser(payload) {
  return request.post('/api/admin/users', {
    ...payload,
    role: roleToBackend[payload.role] || payload.role
  })
}

export async function deleteUser(id) {
  return request.delete(`/api/admin/users/${id}`)
}

export async function getClasses() {
  return request.get('/api/admin/classes')
}

export async function saveClass(payload) {
  return request.post('/api/admin/classes', payload)
}

export async function deleteClass(id) {
  return request.delete(`/api/admin/classes/${id}`)
}

export async function getStudentDashboard(studentId) {
  const data = await request.get(`/api/student/dashboard/${studentId}`)
  const classList = await getClasses()
  const classNameMap = new Map(classList.map((item) => [item.id, item.name]))
  const profile = normalizeUser(data.profile)
  const submissions = data.submissions || []
  const assignments = (data.assignments || []).map((a) => {
    const sub = submissions.find((s) => s.assignmentId === a.id)
    return {
      ...a,
      submitStatus: sub ? '已提交' : '未提交',
      score: sub?.score ?? '-',
      feedback: sub?.feedback ?? '',
      plagiarismRate: sub?.plagiarismRate ?? null
    }
  })
  return {
    profile: {
      ...profile,
      classes: (profile.classIds || []).map((id) => classNameMap.get(id)).filter(Boolean)
    },
    assignments,
    notifications: data.notifications || []
  }
}

export async function submitAssignment(studentId, assignmentId, content, fileUrl) {
  return request.post('/api/student/submit', { studentId, assignmentId, content, fileUrl })
}

export async function getTeacherDashboard(teacherId) {
  const data = await request.get(`/api/teacher/dashboard/${teacherId}`)
  const users = await getUsers()
  const nameMap = new Map(users.map((item) => [item.id, item.realName]))
  const assignmentMap = new Map((data.assignments || []).map((item) => [item.id, item.title]))
  return {
    profile: normalizeUser(data.profile),
    classes: data.classes || [],
    assignments: data.assignments || [],
    submissions: (data.submissions || []).map((item) => ({
      ...item,
      assignmentTitle: assignmentMap.get(item.assignmentId) || '-',
      studentName: nameMap.get(item.studentId) || '-'
    }))
  }
}

export async function publishAssignment(teacherId, payload) {
  return request.post(`/api/teacher/publish/${teacherId}`, payload)
}

export async function gradeSubmission(submissionId, score, feedback) {
  return request.post('/api/teacher/grade', { submissionId, score, feedback })
}

export async function getLearningReport(teacherId) {
  const data = await getTeacherDashboard(teacherId)
  const assignments = data.assignments || []
  const submissions = data.submissions || []
  const users = await getUsers(roles.STUDENT)
  const classSizeMap = new Map()
  users.forEach((item) => {
    ;(item.classIds || []).forEach((classId) => {
      classSizeMap.set(classId, (classSizeMap.get(classId) || 0) + 1)
    })
  })
  return assignments.map((assignment) => {
    const currentSubs = submissions.filter((s) => s.assignmentId === assignment.id)
    const classStudentCount = classSizeMap.get(assignment.classId) || 0
    const completionRate = classStudentCount ? (currentSubs.length / classStudentCount) * 100 : 0
    const scores = currentSubs.map((s) => s.score).filter((s) => typeof s === 'number')
    const avgScore = scores.length ? scores.reduce((a, b) => a + b, 0) / scores.length : 0
    return {
      assignmentId: assignment.id,
      title: assignment.title,
      completionRate: Number(completionRate.toFixed(2)),
      avgScore: Number(avgScore.toFixed(2))
    }
  })
}

export function roleLabel(role) {
  if (role === roles.ADMIN) return '管理员'
  if (role === roles.TEACHER) return '教师'
  return '学生'
}

export { roles }
