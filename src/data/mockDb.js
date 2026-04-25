export const roles = {
  ADMIN: 'admin',
  TEACHER: 'teacher',
  STUDENT: 'student'
}

export const users = [
  {
    id: 1,
    username: 'admin',
    password: '123456',
    realName: '校级管理员',
    role: roles.ADMIN,
    classIds: []
  },
  {
    id: 2,
    username: 'teacher001',
    password: '123456',
    realName: '王老师',
    role: roles.TEACHER,
    classIds: [1, 2]
  },
  {
    id: 3,
    username: 'student001',
    password: '123456',
    realName: '张三',
    role: roles.STUDENT,
    classIds: [1]
  },
  {
    id: 4,
    username: 'student002',
    password: '123456',
    realName: '李四',
    role: roles.STUDENT,
    classIds: [1]
  },
  {
    id: 5,
    username: 'student003',
    password: '123456',
    realName: '王五',
    role: roles.STUDENT,
    classIds: [2]
  }
]

export const classes = [
  { id: 1, name: '计科 2201 班', teacherId: 2 },
  { id: 2, name: '计科 2202 班', teacherId: 2 }
]

export const assignments = [
  {
    id: 1,
    title: '数据结构作业一',
    content: '完成线性表章节习题并提交实验报告。',
    type: 'text',
    classId: 1,
    teacherId: 2,
    deadline: '2026-04-20 23:59:59',
    attachmentUrl: 'https://example.com/assignment1.docx',
    createdAt: '2026-04-10 10:00:00'
  }
]

export const submissions = [
  {
    id: 1,
    assignmentId: 1,
    studentId: 3,
    content: '我完成了线性表相关题目，实现了顺序表与链表的增删改查。',
    fileUrl: '',
    submittedAt: '2026-04-11 12:30:00',
    score: 88,
    feedback: '实现完整，复杂度分析可再加强。',
    plagiarismRate: 0.12,
    plagiarismReport: []
  }
]

export const notifications = [
  {
    id: 1,
    studentId: 3,
    title: '新作业发布',
    message: '数据结构作业一已发布，请按时完成。',
    createdAt: '2026-04-10 10:01:00'
  },
  {
    id: 2,
    studentId: 3,
    title: '作业成绩已公布',
    message: '数据结构作业一成绩：88 分。',
    createdAt: '2026-04-12 09:00:00'
  }
]
