create database if not exists `tutorheroes_university` default charset utf8mb4 collate utf8mb4_unicode_ci;


create table if not exists tutorheroes_university.university (
    id bigint not null comment '自增id',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0 comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',
    chinese_name varchar(32) unique not null comment '中文名',
    english_name varchar(32) unique not null comment '英文名',
    abbreviation varchar(32) not null comment '缩写',
    website varchar(1024) not null default '' comment '学校官网',
    address varchar(1024) not null default '' comment '学校地址',
    logo varchar(1024) not null default '' comment '学校logo',
    introduction varchar(1024) not null default '' comment '学校简介',
    level Integer not null default 0 comment 'QS排名',

    city varchar(32) not null default '' comment '城市',
    province varchar(32) not null default '' comment '省份',
    country varchar(32) not null default '' comment '国家',
    email_domain varchar(64) not null default '' comment '邮箱后缀',

    primary key (id)
) comment '学校表';