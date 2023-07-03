create table if not exists tutorheroes_business.chat_message (
    id bigint unsigned not null comment '雪花 id',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned default 0 not null comment '更新时间',
    time_deleted bigint unsigned default 0 not null comment '删除时间',

    from_user_id bigint unsigned not null comment '发送者 id',
    to_user_id bigint unsigned not null comment '接收者 id',
    content TEXT not null comment '消息内容',
    object_name varchar(32) not null comment '消息类型',
    channel_type varchar(16) not null comment '频道类型',
    msg_uid varchar(32) not null comment '消息唯一标识',
    read_status tinyint unsigned not null default 0 comment '已读状态',

    primary key (id),
    unique key (msg_uid)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '聊天消息表';

alter table tutorheroes_business.chat_message add column read_status tinyint unsigned not null default 0 comment '已读状态' ;
