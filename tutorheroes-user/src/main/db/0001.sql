create table user (
    id bigint not null auto_increment comment '主键',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0  comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',

    user_uuid varchar(32) not null unique comment '用户uuid',
    email varchar(255) not null default '' comment '邮箱',
    phone varchar(255) not null default '' comment '手机号',
    open_id varchar(255) not null default '' comment '微信open_id',
    union_id varchar(255) not null default '' comment '微信union_id',
    wechat_nickname varchar(255) default null comment '微信昵称',
    wechat_avatar varchar(1024) default null comment '微信头像',

    nickname varchar(32) not null default '' comment '昵称',
    avatar varchar(1024) not null default '' comment '头像',

    `name` varchar(32) not null default '' comment '姓名',

    invite_code varchar(32) not null default '' comment '邀请码',
    source_from varchar(32) not null default '' comment '来源',
    inviter_uuid varchar(32) not null default '' comment '邀请人uuid',

    is_tutor tinyint not null default 0 comment '是否是导师 0 否 1 是',

    status tinyint not null default 1 comment '用户状态',
    primary key (id)
) comment '用户表';