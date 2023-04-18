create database if not exists `tutorheroes_demand` default charset utf8mb4 collate utf8mb4_unicode_ci;

create table demand
(
    id                 bigint                      not null comment '自增id',
    user_id            bigint                      not null comment '发起需求的用户',
    type               tinyint          default 1  not null comment '1.留学申请 2.课程辅导 3.作业辅导 4.考前复习 5.其他付费咨询',
    course_category_id bigint unsigned  default 1  not null comment '专业方向 -> University 服务里面的 CourseCategory 字段',
    description        varchar(500)     default '' not null comment '文字描述',
    file_url           varchar(1024)    default '' comment '上传文件，存储URL，然后逗号分割',
    university_id      bigint                      not null comment '就读学校',
    course_code        varchar(16) comment '课程编号',
    deadline           bigint           default 0 comment 'deadline',
    budget_currency    tinyint unsigned default 1 comment '预算-货币 1. CNY 2. USD 3. GBP etc',
    budget_money       decimal(8, 2) comment '预算-金额',
    status             tinyint unsigned default 0 comment '需求是否已经完成，0.等待竞价 1.已成交 2.已失效',
    time_created       bigint           default 0  not null comment '创建时间',
    time_updated       bigint           default 0  not null comment '更新时间',
    time_deleted       bigint           default 0  not null comment '删除时间',
    primary key (id)
)
    comment '学业需求表';

create table tutor_bid_demand
(
    id            bigint                  not null comment '主键id',
    tutor_id      bigint                  not null comment '竞标的tutor',
    demand_id     bigint                  not null comment '竞标的需求',
    bidding_price decimal(8, 2)           not null comment 'tutor竞价,单位元',
    bidding_note  varchar(100) default '' not null comment '竞价备注',
    delivery_date bigint       default 0  not null comment '交付时间',
    time_created  bigint       default 0  not null comment '创建时间',
    time_updated  bigint       default 0  not null comment '更新时间',
    time_deleted  bigint       default 0  not null comment '删除时间',
    primary key (id)
);