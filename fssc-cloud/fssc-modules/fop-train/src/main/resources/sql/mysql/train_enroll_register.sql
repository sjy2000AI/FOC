-- 岗位资质报名记录表
-- 执行前请确认库名；建议在业务低峰执行

CREATE TABLE IF NOT EXISTS `train_enroll_register` (
  `id` bigint NOT NULL COMMENT '主键（雪花）',
  `user_name` varchar(64) NOT NULL COMMENT '考生姓名',
  `user_code` varchar(64) DEFAULT NULL COMMENT '员工编号',
  `dept_id` bigint DEFAULT NULL COMMENT '部门ID',
  `dept_name` varchar(200) DEFAULT NULL COMMENT '部门',
  `team_name` varchar(200) DEFAULT NULL COMMENT '组别',
  `certificate_name` varchar(64) NOT NULL COMMENT '岗位资质（字典 dict_value）',
  `post_type` varchar(32) NOT NULL COMMENT '岗位类型（字典 dict_value）',
  `plan_exam_date` date NOT NULL COMMENT '计划考试日期',
  `register_deadline` date NOT NULL COMMENT '报名截止日期',
  `register_date` date DEFAULT NULL COMMENT '报名提交日期',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `create_by` varchar(64) DEFAULT NULL COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT NULL COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_plan_exam_date` (`plan_exam_date`),
  KEY `idx_user_name` (`user_name`),
  KEY `idx_team_name` (`team_name`(64)),
  KEY `idx_cert` (`certificate_name`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='岗位资质报名记录';

/*
 * 菜单/权限（按需插入 sys_menu，以下为示例，父菜单 ID 请按实际「培训/报名」菜单调整）
 *
 * 按钮权限标识：
 *   train:enroll:register:list   报名记录-列表
 *   train:enroll:register:add    提交报名
 *   train:enroll:register:export 报名记录-导出
 */
