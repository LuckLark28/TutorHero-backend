create database if not exists tutorheroes_business charset = utf8mb4 collate = utf8mb4_unicode_ci;

create table if not exists tutorheroes_business.user_chat (
    id bigint unsigned not null comment '雪花 id',
    time_created bigint unsigned default 0 not null comment '创建时间',
    time_updated bigint unsigned default 0 not null comment '更新时间',
    time_deleted bigint unsigned default 0 not null comment '删除时间',

    average_reply_time int unsigned not null default 0 comment '平均回复时间',
    last_login_time bigint unsigned not null default 0 comment '最后登录时间',
    last_login_ip varchar(32) not null default '' comment '最后登录 ip',
    timezone_offset int not null default 0 comment '时区偏移量',

    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci;
