-- 驾校学员管理系统数据库表结构

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `schema` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `schema`;

-- 管理员表
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(50) NOT NULL COMMENT '密码',
  `name` varchar(50) DEFAULT NULL COMMENT '姓名',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `role` varchar(20) DEFAULT '管理员' COMMENT '角色',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员表';

-- 插入默认管理员数据
INSERT INTO `admin` (`username`, `password`, `name`, `role`, `phone`) VALUES
('admin', 'admin', '系统管理员', '管理员', '13800138000');

-- 教练表
DROP TABLE IF EXISTS `coach`;
CREATE TABLE `coach` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(50) NOT NULL COMMENT '密码',
  `name` varchar(50) DEFAULT NULL COMMENT '姓名',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `role` varchar(20) DEFAULT '教练' COMMENT '角色',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  `license_no` varchar(50) DEFAULT NULL COMMENT '教练证号',
  `car_type` varchar(20) DEFAULT NULL COMMENT '教学车型',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教练表';

-- 插入示例教练数据
INSERT INTO `coach` (`username`, `password`, `name`, `role`, `phone`, `license_no`, `car_type`) VALUES
('coach1', '123456', '张教练', '教练', '13900139001', 'JL20240001', 'C1'),
('coach2', '123456', '李教练', '教练', '13900139002', 'JL20240002', 'C2'),
('coach3', '123456', '王教练', '教练', '13900139003', 'JL20240003', 'C1'),
('coach4', '123456', '赵教练', '教练', '13900139004', 'JL20240004', 'B2'),
('coach5', '123456', '刘教练', '教练', '13900139005', 'JL20240005', 'C1');

-- 学员表
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(50) NOT NULL COMMENT '密码',
  `name` varchar(50) DEFAULT NULL COMMENT '姓名',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `role` varchar(20) DEFAULT '学员' COMMENT '角色',
  `phone` varchar(20) DEFAULT NULL COMMENT '电话',
  `id_card` varchar(18) DEFAULT NULL COMMENT '身份证号',
  `car_type` varchar(20) DEFAULT NULL COMMENT '报名车型',
  `progress` varchar(20) DEFAULT '科目一' COMMENT '学习进度',
  `coach_id` int DEFAULT NULL COMMENT '教练ID',
  `subject2_fail_count` int DEFAULT 0 COMMENT '科目二挂科次数',
  `subject3_fail_count` int DEFAULT 0 COMMENT '科目三挂科次数',
  `subject3_pass_date` date DEFAULT NULL COMMENT '科目三通过日期',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_coach_id` (`coach_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学员表';

-- 插入示例学员数据
INSERT INTO `student` (`username`, `password`, `name`, `role`, `phone`, `id_card`, `car_type`, `progress`, `coach_id`, `subject2_fail_count`, `subject3_fail_count`, `subject3_pass_date`) VALUES
('student1', '123456', '王小明', '学员', '13700137001', '110101199001011234', 'C1', '科目三', 1, 0, 0, NULL),
('student2', '123456', '刘小红', '学员', '13700137002', '110101199002021234', 'C2', '科目二', 2, 0, 0, NULL),
('student3', '123456', '陈小强', '学员', '13700137003', '110101199003031234', 'C1', '科目四', 1, 0, 0, '2024-03-10'),
('student4', '123456', '张伟', '学员', '13700137004', '110101199004041234', 'C1', '科目一', 1, 0, 0, NULL),
('student5', '123456', '李娜', '学员', '13700137005', '110101199005051234', 'C2', '科目二', 2, 1, 0, NULL),
('student6', '123456', '杨洋', '学员', '13700137006', '110101199006061234', 'C1', '科目二', 3, 0, 0, NULL),
('student7', '123456', '周杰', '学员', '13700137007', '110101199007071234', 'C1', '科目一', 3, 0, 0, NULL),
('student8', '123456', '吴倩', '学员', '13700137008', '110101199008081234', 'C1', '科目三', 1, 0, 1, NULL),
('student9', '123456', '郑强', '学员', '13700137009', '110101199009091234', 'C2', '科目一', 2, 0, 0, NULL),
('student10', '123456', '孙丽', '学员', '13700137010', '110101199010101234', 'C1', '已毕业', 3, 0, 0, '2024-03-05'),
('student11', '123456', '马超', '学员', '13700137011', '110101199011111234', 'B2', '科目二', 4, 0, 0, NULL),
('student12', '123456', '赵敏', '学员', '13700137012', '110101199012121234', 'C1', '科目二', 5, 0, 0, NULL);

-- 考试情况表
DROP TABLE IF EXISTS `exam`;
CREATE TABLE `exam` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `student_id` int NOT NULL COMMENT '学员ID',
  `student_name` varchar(50) DEFAULT NULL COMMENT '学员姓名',
  `exam_subject` varchar(20) NOT NULL COMMENT '考试科目',
  `exam_date` date DEFAULT NULL COMMENT '考试日期',
  `score` int DEFAULT NULL COMMENT '考试成绩',
  `status` varchar(20) DEFAULT '未考试' COMMENT '考试状态：未考试、通过、未通过',
  PRIMARY KEY (`id`),
  KEY `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考试情况表';

-- 插入示例考试数据
INSERT INTO `exam` (`student_id`, `student_name`, `exam_subject`, `exam_date`, `score`, `status`) VALUES
(1, '王小明', '科目一', '2024-01-15', 95, '通过'),
(1, '王小明', '科目二', '2024-02-20', 85, '通过'),
(1, '王小明', '科目三', '2024-03-15', 0, '未考试'),
(2, '刘小红', '科目一', '2024-01-20', 92, '通过'),
(2, '刘小红', '科目二', '2024-03-10', 0, '未考试'),
(3, '陈小强', '科目一', '2024-01-10', 98, '通过'),
(3, '陈小强', '科目二', '2024-02-15', 88, '通过'),
(3, '陈小强', '科目三', '2024-03-10', 90, '通过'),
(3, '陈小强', '科目四', '2024-03-20', 0, '未考试'),
(4, '张伟', '科目一', '2024-03-05', 78, '未通过'),
(4, '张伟', '科目一', '2024-03-18', 0, '未考试'),
(5, '李娜', '科目一', '2024-02-10', 93, '通过'),
(5, '李娜', '科目二', '2024-03-12', 0, '未考试'),
(6, '杨洋', '科目一', '2024-02-15', 89, '通过'),
(6, '杨洋', '科目二', '2024-03-15', 0, '未考试'),
(7, '周杰', '科目一', '2024-03-08', 0, '未考试'),
(8, '吴倩', '科目一', '2024-01-25', 96, '通过'),
(8, '吴倩', '科目二', '2024-02-28', 87, '通过'),
(8, '吴倩', '科目三', '2024-03-22', 0, '未考试'),
(9, '郑强', '科目一', '2024-03-01', 0, '未考试'),
(10, '孙丽', '科目一', '2024-01-05', 97, '通过'),
(10, '孙丽', '科目二', '2024-02-05', 91, '通过'),
(10, '孙丽', '科目三', '2024-03-05', 92, '通过'),
(10, '孙丽', '科目四', '2024-03-15', 95, '通过'),
(11, '马超', '科目一', '2024-02-20', 88, '通过'),
(11, '马超', '科目二', '2024-03-18', 0, '未考试'),
(12, '赵敏', '科目一', '2024-02-25', 94, '通过'),
(12, '赵敏', '科目二', '2024-03-20', 0, '未考试');

-- 预约练车表
DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `student_id` int NOT NULL COMMENT '学员ID',
  `student_name` varchar(50) DEFAULT NULL COMMENT '学员姓名',
  `coach_id` int NOT NULL COMMENT '教练ID',
  `coach_name` varchar(50) DEFAULT NULL COMMENT '教练姓名',
  `appointment_date` date NOT NULL COMMENT '预约日期',
  `appointment_time` varchar(20) NOT NULL COMMENT '预约时间段',
  `status` varchar(20) DEFAULT '待审核' COMMENT '预约状态：待审核、已通过、已拒绝、已完成、已取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_coach_id` (`coach_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预约练车表';

-- 插入示例预约数据
INSERT INTO `appointment` (`student_id`, `student_name`, `coach_id`, `coach_name`, `appointment_date`, `appointment_time`, `status`) VALUES
(1, '王小明', 1, '张教练', '2024-03-25', '09:00-11:00', '已通过'),
(1, '王小明', 1, '张教练', '2024-03-26', '14:00-16:00', '待审核'),
(2, '刘小红', 2, '李教练', '2024-03-25', '09:00-11:00', '已通过'),
(3, '陈小强', 1, '张教练', '2024-03-27', '09:00-11:00', '待审核'),
(4, '张伟', 1, '张教练', '2024-03-25', '14:00-16:00', '已通过'),
(5, '李娜', 2, '李教练', '2024-03-26', '09:00-11:00', '待审核'),
(6, '杨洋', 3, '王教练', '2024-03-25', '09:00-11:00', '已通过'),
(6, '杨洋', 3, '王教练', '2024-03-26', '16:00-18:00', '已完成'),
(7, '周杰', 3, '王教练', '2024-03-27', '14:00-16:00', '待审核'),
(8, '吴倩', 1, '张教练', '2024-03-28', '09:00-11:00', '待审核'),
(11, '马超', 4, '赵教练', '2024-03-25', '09:00-11:00', '已通过'),
(12, '赵敏', 5, '刘教练', '2024-03-26', '09:00-11:00', '已通过');

-- 更换教练反馈表
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `student_id` int NOT NULL COMMENT '学员ID',
  `student_name` varchar(50) DEFAULT NULL COMMENT '学员姓名',
  `current_coach_id` int DEFAULT NULL COMMENT '当前教练ID',
  `current_coach_name` varchar(50) DEFAULT NULL COMMENT '当前教练姓名',
  `reason` text COMMENT '更换原因',
  `status` varchar(20) DEFAULT '待处理' COMMENT '处理状态：待处理、已同意、已拒绝',
  `reply` text COMMENT '管理员回复',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='更换教练反馈表';

-- 插入示例反馈数据
INSERT INTO `feedback` (`student_id`, `student_name`, `current_coach_id`, `current_coach_name`, `reason`, `status`, `reply`) VALUES
(4, '张伟', 1, '张教练', '希望更换到离家更近的教练', '待处理', NULL),
(5, '李娜', 2, '李教练', '教练时间安排与我的时间冲突较多', '已同意', '已为您安排更换教练'),
(7, '周杰', 3, '王教练', '希望能换一个教学风格更适合我的教练', '待处理', NULL);

-- 教练考勤打卡表
DROP TABLE IF EXISTS `coach_attendance`;
CREATE TABLE `coach_attendance` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `coach_id` int NOT NULL COMMENT '教练ID',
  `coach_name` varchar(50) DEFAULT NULL COMMENT '教练姓名',
  `attendance_date` date NOT NULL COMMENT '考勤日期',
  `clock_in_time` time DEFAULT NULL COMMENT '上班打卡时间',
  `clock_out_time` time DEFAULT NULL COMMENT '下班打卡时间',
  `status` varchar(20) DEFAULT '正常' COMMENT '考勤状态：正常、迟到、早退、缺勤、请假',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_coach_id` (`coach_id`),
  KEY `idx_attendance_date` (`attendance_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教练考勤打卡表';

-- 插入示例考勤数据
INSERT INTO `coach_attendance` (`coach_id`, `coach_name`, `attendance_date`, `clock_in_time`, `clock_out_time`, `status`, `remark`) VALUES
(1, '张教练', '2024-03-25', '08:00:00', '18:00:00', '正常', NULL),
(1, '张教练', '2024-03-26', '08:05:00', '18:00:00', '迟到', '迟到5分钟'),
(2, '李教练', '2024-03-25', '08:00:00', '17:55:00', '早退', '早退5分钟'),
(2, '李教练', '2024-03-26', '08:00:00', '18:00:00', '正常', NULL),
(3, '王教练', '2024-03-25', '08:00:00', '18:00:00', '正常', NULL),
(3, '王教练', '2024-03-26', NULL, NULL, '请假', '家中有事'),
(4, '赵教练', '2024-03-25', '08:00:00', '18:00:00', '正常', NULL),
(5, '刘教练', '2024-03-25', '08:00:00', '18:00:00', '正常', NULL);

-- 教练车辆交接表
DROP TABLE IF EXISTS `vehicle_handover`;
CREATE TABLE `vehicle_handover` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `coach_id` int NOT NULL COMMENT '教练ID',
  `coach_name` varchar(50) DEFAULT NULL COMMENT '教练姓名',
  `vehicle_number` varchar(20) NOT NULL COMMENT '车牌号',
  `handover_date` date NOT NULL COMMENT '交接日期',
  `handover_type` varchar(20) NOT NULL COMMENT '交接类型：领车、缴车',
  `handover_time` time NOT NULL COMMENT '交接时间',
  `mileage` int DEFAULT NULL COMMENT '里程数（公里）',
  `fuel_level` varchar(20) DEFAULT NULL COMMENT '油量：满、3/4、1/2、1/4、空',
  `vehicle_condition` varchar(20) DEFAULT '正常' COMMENT '车况：正常、有损坏',
  `damage_description` text COMMENT '损坏描述',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_coach_id` (`coach_id`),
  KEY `idx_handover_date` (`handover_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教练车辆交接表';

-- 插入示例车辆交接数据
INSERT INTO `vehicle_handover` (`coach_id`, `coach_name`, `vehicle_number`, `handover_date`, `handover_type`, `handover_time`, `mileage`, `fuel_level`, `vehicle_condition`, `damage_description`, `remark`) VALUES
(1, '张教练', '京A12345', '2024-03-25', '领车', '08:00:00', 50000, '满', '正常', NULL, NULL),
(1, '张教练', '京A12345', '2024-03-25', '缴车', '18:00:00', 50120, '1/2', '正常', NULL, '今日行驶120公里'),
(2, '李教练', '京B67890', '2024-03-25', '领车', '08:00:00', 45000, '满', '正常', NULL, NULL),
(2, '李教练', '京B67890', '2024-03-25', '缴车', '17:55:00', 45100, '3/4', '正常', NULL, '今日行驶100公里'),
(3, '王教练', '京C11111', '2024-03-25', '领车', '08:00:00', 60000, '满', '正常', NULL, NULL),
(3, '王教练', '京C11111', '2024-03-25', '缴车', '18:00:00', 60150, '1/2', '有损坏', '右后视镜有轻微刮擦', '需要维修'),
(4, '赵教练', '京D22222', '2024-03-25', '领车', '08:00:00', 55000, '满', '正常', NULL, NULL),
(4, '赵教练', '京D22222', '2024-03-25', '缴车', '18:00:00', 55080, '3/4', '正常', NULL, '今日行驶80公里');

-- 课程安排表
DROP TABLE IF EXISTS `course_schedule`;
CREATE TABLE `course_schedule` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `coach_id` int NOT NULL COMMENT '教练ID',
  `coach_name` varchar(50) DEFAULT NULL COMMENT '教练姓名',
  `course_name` varchar(100) NOT NULL COMMENT '课程名称',
  `course_type` varchar(20) NOT NULL COMMENT '课程类型：科目二、科目三',
  `course_date` date NOT NULL COMMENT '课程日期',
  `start_time` time NOT NULL COMMENT '开始时间',
  `end_time` time NOT NULL COMMENT '结束时间',
  `location` varchar(100) DEFAULT NULL COMMENT '上课地点',
  `max_students` int DEFAULT 4 COMMENT '最大学员数',
  `enrolled_students` int DEFAULT 0 COMMENT '已报名人数',
  `course_content` text COMMENT '课程内容',
  `status` varchar(20) DEFAULT '可报名' COMMENT '状态：可报名、已满员、已结束、已取消',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_coach_id` (`coach_id`),
  KEY `idx_course_date` (`course_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程安排表';

-- 插入示例课程数据
INSERT INTO `course_schedule` (`coach_id`, `coach_name`, `course_name`, `course_type`, `course_date`, `start_time`, `end_time`, `location`, `max_students`, `enrolled_students`, `course_content`, `status`, `remark`) VALUES
(1, '张教练', '科目二倒车入库专项训练', '科目二', '2024-03-28', '09:00:00', '11:00:00', '训练场A区', 4, 3, '重点练习倒车入库技巧，包括看点位、打方向盘时机等', '可报名', '请准时到达'),
(1, '张教练', '科目二侧方停车训练', '科目二', '2024-03-29', '14:00:00', '16:00:00', '训练场A区', 4, 2, '侧方停车技巧讲解与实操', '可报名', NULL),
(2, '李教练', '科目二综合训练', '科目二', '2024-03-28', '09:00:00', '12:00:00', '训练场B区', 4, 4, '五项综合练习', '已满员', NULL),
(3, '王教练', '科目三路考实战', '科目三', '2024-03-30', '08:00:00', '11:00:00', '路考线路1', 3, 2, '实际道路驾驶训练，包括起步、变道、超车等', '可报名', '需提前熟悉路线'),
(3, '王教练', '科目三夜间驾驶', '科目三', '2024-03-30', '18:00:00', '20:00:00', '路考线路2', 3, 1, '夜间灯光使用及夜间驾驶技巧', '可报名', '天黑后进行'),
(4, '赵教练', '科目二曲线行驶训练', '科目二', '2024-03-29', '09:00:00', '11:00:00', '训练场C区', 4, 1, '曲线行驶和直角转弯专项练习', '可报名', NULL);

-- 课程报名表
DROP TABLE IF EXISTS `course_enrollment`;
CREATE TABLE `course_enrollment` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `course_id` int NOT NULL COMMENT '课程ID',
  `student_id` int NOT NULL COMMENT '学员ID',
  `student_name` varchar(50) DEFAULT NULL COMMENT '学员姓名',
  `coach_id` int NOT NULL COMMENT '教练ID',
  `coach_name` varchar(50) DEFAULT NULL COMMENT '教练姓名',
  `course_name` varchar(100) DEFAULT NULL COMMENT '课程名称',
  `course_date` date DEFAULT NULL COMMENT '课程日期',
  `start_time` time DEFAULT NULL COMMENT '开始时间',
  `end_time` time DEFAULT NULL COMMENT '结束时间',
  `status` varchar(20) DEFAULT '已报名' COMMENT '状态：已报名、已完成、已取消',
  `attendance` varchar(20) DEFAULT '未签到' COMMENT '出勤：未签到、已签到、缺勤',
  `performance_score` int DEFAULT NULL COMMENT '表现评分(1-5分)',
  `coach_comment` text COMMENT '教练评价',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_course_id` (`course_id`),
  KEY `idx_student_id` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程报名表';

-- 插入示例报名数据
INSERT INTO `course_enrollment` (`course_id`, `student_id`, `student_name`, `coach_id`, `coach_name`, `course_name`, `course_date`, `start_time`, `end_time`, `status`, `attendance`) VALUES
(1, 1, '王小明', 1, '张教练', '科目二倒车入库专项训练', '2024-03-28', '09:00:00', '11:00:00', '已报名', '未签到'),
(1, 4, '张伟', 1, '张教练', '科目二倒车入库专项训练', '2024-03-28', '09:00:00', '11:00:00', '已报名', '未签到'),
(1, 8, '吴倩', 1, '张教练', '科目二倒车入库专项训练', '2024-03-28', '09:00:00', '11:00:00', '已报名', '未签到'),
(2, 1, '王小明', 1, '张教练', '科目二侧方停车训练', '2024-03-29', '14:00:00', '16:00:00', '已报名', '未签到'),
(2, 4, '张伟', 1, '张教练', '科目二侧方停车训练', '2024-03-29', '14:00:00', '16:00:00', '已报名', '未签到'),
(3, 2, '刘小红', 2, '李教练', '科目二综合训练', '2024-03-28', '09:00:00', '12:00:00', '已报名', '未签到'),
(3, 5, '李娜', 2, '李教练', '科目二综合训练', '2024-03-28', '09:00:00', '12:00:00', '已报名', '未签到'),
(3, 6, '杨洋', 2, '李教练', '科目二综合训练', '2024-03-28', '09:00:00', '12:00:00', '已报名', '未签到'),
(3, 12, '赵敏', 2, '李教练', '科目二综合训练', '2024-03-28', '09:00:00', '12:00:00', '已报名', '未签到'),
(4, 1, '王小明', 3, '王教练', '科目三路考实战', '2024-03-30', '08:00:00', '11:00:00', '已报名', '未签到'),
(4, 8, '吴倩', 3, '王教练', '科目三路考实战', '2024-03-30', '08:00:00', '11:00:00', '已报名', '未签到'),
(5, 3, '陈小强', 3, '王教练', '科目三夜间驾驶', '2024-03-30', '18:00:00', '20:00:00', '已报名', '未签到'),
(6, 11, '马超', 4, '赵教练', '科目二曲线行驶训练', '2024-03-29', '09:00:00', '11:00:00', '已报名', '未签到');

-- 考试场次表
DROP TABLE IF EXISTS `exam_session`;
CREATE TABLE `exam_session` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `exam_subject` varchar(20) NOT NULL COMMENT '考试科目：科目一、科目二、科目三、科目四',
  `exam_location` varchar(100) NOT NULL COMMENT '考试地点（固定考点）',
  `exam_date` date NOT NULL COMMENT '考试日期',
  `total_quota` int DEFAULT 30 COMMENT '当天总名额',
  `booked_quota` int DEFAULT 0 COMMENT '已预约人数',
  `status` varchar(20) DEFAULT '可预约' COMMENT '状态：可预约、已满员、已结束',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注说明',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_exam_date` (`exam_date`),
  KEY `idx_exam_subject` (`exam_subject`),
  KEY `idx_exam_location` (`exam_location`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考试场次表';

-- 插入示例考试场次数据（固定考点）
INSERT INTO `exam_session` (`exam_subject`, `exam_location`, `exam_date`, `total_quota`, `booked_quota`, `status`, `remark`) VALUES
('科目一', '朝阳区考试中心1号考场', '2024-03-28', 30, 15, '可预约', '请提前30分钟到场'),
('科目一', '朝阳区考试中心1号考场', '2024-03-29', 30, 8, '可预约', '请提前30分钟到场'),
('科目一', '朝阳区考试中心1号考场', '2024-03-30', 30, 0, '可预约', '请提前30分钟到场'),
('科目二', '朝阳区考试中心训练场A', '2024-03-30', 20, 12, '可预约', '请携带身份证'),
('科目二', '朝阳区考试中心训练场A', '2024-03-31', 20, 5, '可预约', '请携带身份证'),
('科目二', '朝阳区考试中心训练场B', '2024-04-01', 20, 0, '可预约', '请携带身份证'),
('科目三', '朝阳区路考线路1', '2024-04-01', 15, 10, '可预约', '请提前1小时到场'),
('科目三', '朝阳区路考线路1', '2024-04-02', 15, 3, '可预约', '请提前1小时到场'),
('科目三', '朝阳区路考线路2', '2024-04-03', 15, 0, '可预约', '请提前1小时到场'),
('科目四', '朝阳区考试中心2号考场', '2024-04-03', 30, 10, '可预约', '请提前30分钟到场'),
('科目四', '朝阳区考试中心2号考场', '2024-04-04', 30, 5, '可预约', '请提前30分钟到场'),
('科目四', '朝阳区考试中心2号考场', '2024-04-05', 30, 0, '可预约', '请提前30分钟到场');

-- 考试预约表
DROP TABLE IF EXISTS `exam_booking`;
CREATE TABLE `exam_booking` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `student_id` int NOT NULL COMMENT '学员ID',
  `student_name` varchar(50) DEFAULT NULL COMMENT '学员姓名',
  `session_id` int NOT NULL COMMENT '考试场次ID',
  `exam_subject` varchar(20) NOT NULL COMMENT '考试科目',
  `exam_location` varchar(100) DEFAULT NULL COMMENT '考试地点',
  `exam_date` date NOT NULL COMMENT '考试日期',
  `status` varchar(20) DEFAULT '待审核' COMMENT '预约状态：待审核、已通过、已拒绝、已取消',
  `reject_reason` varchar(255) DEFAULT NULL COMMENT '拒绝原因',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_student_id` (`student_id`),
  KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='考试预约表';

-- 插入示例考试预约数据
INSERT INTO `exam_booking` (`student_id`, `student_name`, `session_id`, `exam_subject`, `exam_location`, `exam_date`, `status`) VALUES
(1, '王小明', 7, '科目三', '朝阳区路考线路1', '2024-04-01', '已通过'),
(3, '陈小强', 10, '科目四', '朝阳区考试中心2号考场', '2024-04-03', '待审核'),
(4, '张伟', 1, '科目一', '朝阳区考试中心1号考场', '2024-03-28', '已通过'),
(8, '吴倩', 7, '科目三', '朝阳区路考线路1', '2024-04-01', '待审核');

-- 消息通知表
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int NOT NULL COMMENT '接收用户ID',
  `user_name` varchar(50) DEFAULT NULL COMMENT '接收用户姓名',
  `user_role` varchar(20) DEFAULT NULL COMMENT '接收用户角色：学员、教练、管理员',
  `title` varchar(100) NOT NULL COMMENT '通知标题',
  `content` text NOT NULL COMMENT '通知内容',
  `type` varchar(20) DEFAULT '系统通知' COMMENT '通知类型：系统通知、课程通知、考试通知、预约通知',
  `related_id` int DEFAULT NULL COMMENT '关联ID（如课程ID、预约ID等）',
  `is_read` tinyint DEFAULT 0 COMMENT '是否已读：0-未读，1-已读',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_read` (`is_read`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知表';

-- 插入示例通知数据
INSERT INTO `notification` (`user_id`, `user_name`, `user_role`, `title`, `content`, `type`, `related_id`, `is_read`) VALUES
(1, '王小明', '学员', '课程通知', '您已被安排参加"科目二倒车入库专项训练"课程，时间：2024-03-28 09:00-11:00，地点：训练场A区，请准时参加。', '课程通知', 1, 0),
(1, '王小明', '学员', '课程通知', '您已被安排参加"科目二侧方停车训练"课程，时间：2024-03-29 14:00-16:00，地点：训练场A区，请准时参加。', '课程通知', 2, 0),
(4, '张伟', '学员', '课程通知', '您已被安排参加"科目二倒车入库专项训练"课程，时间：2024-03-28 09:00-11:00，地点：训练场A区，请准时参加。', '课程通知', 1, 1),
(8, '吴倩', '学员', '课程通知', '您已被安排参加"科目二倒车入库专项训练"课程，时间：2024-03-28 09:00-11:00，地点：训练场A区，请准时参加。', '课程通知', 1, 0);

-- 教练请假申请表
DROP TABLE IF EXISTS `leave_request`;
CREATE TABLE `leave_request` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `coach_id` int NOT NULL COMMENT '教练ID',
  `coach_name` varchar(50) DEFAULT NULL COMMENT '教练姓名',
  `leave_type` varchar(20) NOT NULL COMMENT '请假类型：事假、病假、年假、其他',
  `start_date` date NOT NULL COMMENT '开始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `days` int NOT NULL COMMENT '请假天数',
  `reason` text NOT NULL COMMENT '请假原因',
  `status` varchar(20) DEFAULT '待审核' COMMENT '审核状态：待审核、已通过、已拒绝',
  `approver_id` int DEFAULT NULL COMMENT '审批人ID',
  `approver_name` varchar(50) DEFAULT NULL COMMENT '审批人姓名',
  `approve_time` datetime DEFAULT NULL COMMENT '审批时间',
  `approve_remark` varchar(255) DEFAULT NULL COMMENT '审批备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_coach_id` (`coach_id`),
  KEY `idx_status` (`status`),
  KEY `idx_start_date` (`start_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教练请假申请表';

-- 插入示例请假申请数据
INSERT INTO `leave_request` (`coach_id`, `coach_name`, `leave_type`, `start_date`, `end_date`, `days`, `reason`, `status`) VALUES
(3, '王教练', '事假', '2024-03-26', '2024-03-26', 1, '家中有事', '已通过'),
(1, '张教练', '病假', '2024-03-30', '2024-03-31', 2, '身体不适，需要休息', '待审核'),
(2, '李教练', '年假', '2024-04-01', '2024-04-03', 3, '计划旅游', '待审核');

-- 驾校信息表
DROP TABLE IF EXISTS `school_info`;
CREATE TABLE `school_info` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `school_name` varchar(100) NOT NULL COMMENT '驾校名称',
  `school_code` varchar(50) DEFAULT NULL COMMENT '驾校代码',
  `legal_person` varchar(50) DEFAULT NULL COMMENT '法人代表',
  `contact_person` varchar(50) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) DEFAULT NULL COMMENT '电子邮箱',
  `address` varchar(255) DEFAULT NULL COMMENT '详细地址',
  `business_license` varchar(100) DEFAULT NULL COMMENT '营业执照号',
  `training_license` varchar(100) DEFAULT NULL COMMENT '培训许可证号',
  `established_date` date DEFAULT NULL COMMENT '成立日期',
  `training_area` int DEFAULT NULL COMMENT '训练场地面积（平方米）',
  `vehicle_count` int DEFAULT NULL COMMENT '教练车数量',
  `coach_count` int DEFAULT NULL COMMENT '教练人数',
  `student_capacity` int DEFAULT NULL COMMENT '学员容量',
  `introduction` text COMMENT '驾校简介',
  `business_hours` varchar(100) DEFAULT NULL COMMENT '营业时间',
  `website` varchar(255) DEFAULT NULL COMMENT '官方网站',
  `logo` varchar(255) DEFAULT NULL COMMENT '驾校Logo',
  `status` varchar(20) DEFAULT '正常' COMMENT '状态：正常、停业、注销',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='驾校信息表';

-- 插入默认驾校信息
INSERT INTO `school_info` (`school_name`, `school_code`, `legal_person`, `contact_person`, `contact_phone`, `email`, `address`, 
  `business_license`, `training_license`, `established_date`, `training_area`, `vehicle_count`, `coach_count`, `student_capacity`, 
  `introduction`, `business_hours`, `website`, `status`) VALUES
('阳光驾校', 'YGJX2024001', '张三', '李四', '010-12345678', 'contact@sunshine-driving.com', '北京市朝阳区某某街道123号',
  '91110000MA01234567', 'JX110000202400001', '2020-01-01', 5000, 20, 15, 500,
  '阳光驾校成立于2020年，是一家专业的机动车驾驶员培训学校。我们拥有先进的教学设施、专业的教练团队和完善的管理体系，致力于为学员提供优质的驾驶培训服务。',
  '周一至周日 08:00-18:00', 'http://www.sunshine-driving.com', '正常');

