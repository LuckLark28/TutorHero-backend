create database if not exists tutorheroes_backstage default charset utf8mb4 collate utf8mb4_unicode_ci;

create table if not exists tutorheroes_backstage.account (
    id bigint not null comment '主键',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0  comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',

    email varchar(255) not null default '' comment '邮箱',
    phone varchar(255) not null default '' comment '手机号',
    `name` varchar(32) not null default '' comment '姓名',
    password varchar(256) not null default '' comment '密码',
    status tinyint unsigned not null default 1 comment '状态',

    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '系统用户表';
