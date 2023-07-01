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

alter table tutorheroes_order.`order` modify bid_id bigint unsigned not null default 0 comment '需求竞价的id';
alter table tutorheroes_order.`order` add column discount_amount decimal(8,2) unsigned not null default 0 comment '优惠金额';

alter table tutorheroes_order.custom_offer add column demand_id bigint unsigned not null default 0 comment '需求id';
alter table tutorheroes_order.custom_offer add column tutor_Id bigint unsigned not null comment 'tutor id';

DROP TABLE IF EXISTS tutorheroes_order.`undo_log`;
CREATE TABLE tutorheroes_order.`undo_log` (
                            `id` bigint NOT NULL AUTO_INCREMENT,
                            `branch_id` bigint NOT NULL,
                            `xid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                            `context` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                            `rollback_info` longblob NOT NULL,
                            `log_status` int NOT NULL,
                            `log_created` datetime NOT NULL,
                            `log_modified` datetime NOT NULL,
                            PRIMARY KEY (`id`) USING BTREE,
                            UNIQUE KEY `ux_undo_log` (`xid`,`branch_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=397 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
