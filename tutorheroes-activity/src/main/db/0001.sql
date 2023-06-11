create database if not exists tutorheroes_activity default charset utf8mb4 collate utf8mb4_unicode_ci;

create table if not exists tutorheroes_activity.activity (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    order_id bigint unsigned not null comment '订单id',
    title varchar(32) not null default '' comment '标题',
    content varchar(512) not null default '' comment '内容',
    attachments varchar(1024) not null default '' comment '附件的地址',
    type tinyint unsigned not null comment '类型',
    message_sender_id bigint unsigned not null comment '发送者id',

  primary key (id)
) engine=innodb default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_activity_order_id on tutorheroes_activity.activity (order_id, time_deleted, type);
