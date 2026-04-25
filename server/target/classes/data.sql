INSERT INTO sys_user (id, username, password, real_name, role)
SELECT 1, 'admin', '123456', '校级管理员', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE id = 1);

INSERT INTO sys_user (id, username, password, real_name, role)
SELECT 2, 'teacher001', '123456', '王老师', 'TEACHER'
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE id = 2);

INSERT INTO sys_user (id, username, password, real_name, role)
SELECT 3, 'student001', '123456', '张三', 'STUDENT'
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE id = 3);

INSERT INTO sys_user (id, username, password, real_name, role)
SELECT 4, 'student002', '123456', '李四', 'STUDENT'
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE id = 4);

INSERT INTO sys_class (id, name, teacher_id)
SELECT 1, '计科2201班', 2
WHERE NOT EXISTS (SELECT 1 FROM sys_class WHERE id = 1);

INSERT INTO sys_class (id, name, teacher_id)
SELECT 2, '计科2202班', 2
WHERE NOT EXISTS (SELECT 1 FROM sys_class WHERE id = 2);

INSERT INTO user_class (id, user_id, class_id)
SELECT 1, 2, 1
WHERE NOT EXISTS (SELECT 1 FROM user_class WHERE id = 1);

INSERT INTO user_class (id, user_id, class_id)
SELECT 2, 2, 2
WHERE NOT EXISTS (SELECT 1 FROM user_class WHERE id = 2);

INSERT INTO user_class (id, user_id, class_id)
SELECT 3, 3, 1
WHERE NOT EXISTS (SELECT 1 FROM user_class WHERE id = 3);

INSERT INTO user_class (id, user_id, class_id)
SELECT 4, 4, 1
WHERE NOT EXISTS (SELECT 1 FROM user_class WHERE id = 4);

INSERT INTO assignment (id, title, content, type, class_id, teacher_id, deadline, attachment_url, created_at)
SELECT 1, '数据结构作业一', '完成线性表章节习题并提交报告', 'text', 1, 2, '2026-04-20 23:59:59', 'https://example.com/a1.docx', '2026-04-10 10:00:00'
WHERE NOT EXISTS (SELECT 1 FROM assignment WHERE id = 1);

INSERT INTO submission (id, assignment_id, student_id, content, file_url, submitted_at, score, feedback, plagiarism_rate, report_json)
SELECT 1, 1, 3, '我完成了线性表的顺序表与链表实现。', '', '2026-04-11 12:30:00', 88, '实现较完整', 0.12, '[]'
WHERE NOT EXISTS (SELECT 1 FROM submission WHERE id = 1);
