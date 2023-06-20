create database if not exists `tutorheroes_demand` default charset utf8mb4 collate utf8mb4_unicode_ci;

CREATE TABLE `demand` (
  `id` bigint unsigned NOT NULL COMMENT '自增id',
  `user_id` bigint unsigned NOT NULL COMMENT '发起需求的用户',
  `type` tinyint unsigned NOT NULL DEFAULT '1' COMMENT '1.留学申请 2.课程辅导 3.作业辅导 4.考前复习 5.其他付费咨询',
  `course_category_id` bigint unsigned NOT NULL DEFAULT '1' COMMENT '专业方向 -> University 服务里面的 CourseCategory 字段',
  `description` varchar(500) CHARACTER SET utf8mb3 NOT NULL DEFAULT '' COMMENT '文字描述',
  `file_url` varchar(1024) CHARACTER SET utf8mb3 NOT NULL DEFAULT '' COMMENT '上传文件，存储URL，然后逗号分割',
  `university_id` bigint unsigned NOT NULL COMMENT '就读学校',
  `course_code` varchar(16) CHARACTER SET utf8mb3 NOT NULL DEFAULT '' COMMENT '课程编号',
  `deadline` bigint unsigned NOT NULL DEFAULT '0' COMMENT 'deadline',
  `budget_currency` tinyint unsigned NOT NULL DEFAULT '0' COMMENT '预算-货币 0. CNY 1. USD 2. GBP etc',
  `budget_money` decimal(8,2) unsigned NOT NULL DEFAULT '0.00' COMMENT '预算-金额',
  `status` tinyint unsigned NOT NULL DEFAULT '0' COMMENT '需求是否已经完成，0.等待竞价 1.已成交 2.已失效',
  `time_created` bigint unsigned NOT NULL DEFAULT '0' COMMENT '创建时间',
  `time_updated` bigint unsigned NOT NULL DEFAULT '0' COMMENT '更新时间',
  `time_deleted` bigint unsigned NOT NULL DEFAULT '0' COMMENT '删除时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci COMMENT='学业需求表';

CREATE TABLE `bid` (
  `id` bigint unsigned NOT NULL COMMENT '主键id',
  `tutor_id` bigint unsigned NOT NULL COMMENT '竞标的tutor',
  `demand_id` bigint unsigned NOT NULL COMMENT '竞标的需求',
  `bidding_price` decimal(8,2) unsigned NOT NULL DEFAULT '0.00' COMMENT 'tutor竞价,单位元',
  `bidding_note` varchar(100) CHARACTER SET utf8mb3 NOT NULL DEFAULT '' COMMENT '竞价备注',
  `delivery_date` bigint unsigned NOT NULL DEFAULT '0' COMMENT '交付时间',
  `time_created` bigint unsigned NOT NULL DEFAULT '0' COMMENT '创建时间',
  `time_updated` bigint unsigned NOT NULL DEFAULT '0' COMMENT '更新时间',
  `time_deleted` bigint unsigned NOT NULL DEFAULT '0' COMMENT '删除时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci COMMENT='投标表';