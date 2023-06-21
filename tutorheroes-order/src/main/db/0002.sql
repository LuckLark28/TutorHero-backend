CREATE TABLE tutorheroes_order.`demand` (
    `id` bigint unsigned NOT NULL COMMENT '自增id',
    `time_created` bigint unsigned NOT NULL COMMENT '创建时间',
    `time_updated` bigint unsigned NOT NULL DEFAULT 0 COMMENT '更新时间',
    `time_deleted` bigint unsigned NOT NULL DEFAULT 0 COMMENT '删除时间',

    `user_id` bigint unsigned NOT NULL COMMENT '发起需求的用户',
    `business_type` tinyint unsigned NOT NULL COMMENT '1.留学申请 2.课程辅导 3.作业辅导 4.考前复习 5.其他付费咨询',
    `course_category_id` bigint unsigned NOT NULL COMMENT '专业方向 -> University 服务里面的 CourseCategory 字段',
    `description` varchar(512) CHARACTER SET utf8mb3 NOT NULL DEFAULT '' COMMENT '文字描述',
    `file_url` varchar(1024) CHARACTER SET utf8mb3 NOT NULL DEFAULT '' COMMENT '上传文件，存储URL，然后逗号分割',
    `university_id` bigint unsigned NOT NULL default 0 COMMENT '就读学校',
    `course_code` varchar(32) CHARACTER SET utf8mb3 NOT NULL DEFAULT '' COMMENT '课程编号',
    `deadline` bigint unsigned NOT NULL DEFAULT 0 COMMENT 'deadline',
    `budget` decimal(8,2) unsigned NOT NULL DEFAULT 0 COMMENT '预算-金额',
    `status` tinyint unsigned NOT NULL DEFAULT 0 COMMENT '需求状态',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci COMMENT='学业需求表';

create index demand_user_id on tutorheroes_order.demand(user_id, time_deleted);
create index demand_course_category_id on tutorheroes_order.demand(course_category_id, status, time_deleted);

CREATE TABLE tutorheroes_order.`bid` (
    `id` bigint unsigned NOT NULL COMMENT '主键id',
    `time_created` bigint unsigned NOT NULL COMMENT '创建时间',
    `time_updated` bigint unsigned NOT NULL DEFAULT 0 COMMENT '更新时间',
    `time_deleted` bigint unsigned NOT NULL DEFAULT 0 COMMENT '删除时间',

    `demand_id` bigint unsigned NOT NULL COMMENT '竞标的需求',
    `tutor_id` bigint unsigned NOT NULL COMMENT '竞标的tutor',
    `service_goods_id` bigint unsigned not null comment '对应服务商品',
    `bidding_price` decimal(8,2) unsigned NOT NULL COMMENT 'tutor竞价,单位元',
    `bidding_note` varchar(128) CHARACTER SET utf8mb3 NOT NULL COMMENT '竞价备注',
    `delivery_date` bigint unsigned NOT NULL COMMENT '交付时间',
    `status` tinyint unsigned NOT NULL DEFAULT 0 COMMENT '竞标状态',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_unicode_ci COMMENT='投标表';

create index bid_tutor_id on tutorheroes_order.bid(tutor_id, time_deleted);
create index bid_demand_id on tutorheroes_order.bid(demand_id, time_deleted);

alter table tutorheroes_order.`order` modify bid_id bigint unsigned not null default 0 comment '需求竞价的id';
