create table if not exists tutorheroes_user.user_action (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    user_id bigint unsigned not null default 0 comment '用户id',
    path varchar(255) not null comment '请求路径',
    ip varchar(16) not null default '' comment 'ip地址',

    primary key (id)
) engine=innodb default charset=utf8mb4 comment='用户行为表';