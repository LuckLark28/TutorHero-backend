create database if not exists `tutorheroes_user` default charset utf8mb4 collate utf8mb4_unicode_ci;

create table user (
    id bigint not null comment '主键',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0  comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',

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

    country varchar(32) not null default '' comment '国家',

    is_tutor tinyint unsigned not null default 0 comment '是否是导师 0 否 1 是',

    status tinyint unsigned not null default 1 comment '用户状态',
    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '用户表';

create table user_write_off_log (
    id bigint not null auto_increment comment '主键',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0  comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',

    user_id bigint not null default 0 comment '用户id',
    leave_reason_select VARCHAR(32) not null default '' comment '注销的选择原因',
    leave_reason VARCHAR(256) not null default '' comment '注销的文字原因',
    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '用户注销记录表';

create table notification_setting (
    id bigint not null comment '主键',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0  comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',

    chatroom_notification tinyint unsigned not null default 1 comment '聊天室通知',
    order_activity_notification tinyint unsigned not null default 1 comment '订单活动通知',
    order_status_update_notification tinyint unsigned not null default 1 comment '订单状态更新通知',
    rate_reminder_notification tinyint unsigned not null default 1 comment '订单评价提醒通知',
    tutor_comment_notification tinyint unsigned not null default 1 comment '订单导师评价通知',
    allow_real_time_message tinyint unsigned not null default 1 comment '允许实时消息',
    allow_audio tinyint unsigned not null default 1 comment '允许声音',

    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '用户通知设置表';

create table tutor (
    id bigint not null comment '主键 跟user id 唯一映射',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0  comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',

    name varchar(32) not null default '' comment '导师名称',
    biography varchar(1024) not null default '' comment '导师简介',
    ability_code varchar(32) not null default '' comment '导师能力code',
    languages varchar(64) not null default '' comment '导师会的语言，用逗号分割',
    level tinyint unsigned not null default 0 comment '导师等级',
    status tinyint unsigned not null default 1 comment '导师状态',

    primary key (id)

) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '导师表';

create table tutor_education (
    id bigint not null auto_increment comment '主键',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0  comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',

    tutor_id bigint not null comment '导师id',
    university_id bigint not null comment '学校',
    degree tinyint unsigned not null comment '学历',
    major varchar(64) not null default '' comment '专业',
    start_time bigint not null default 0 comment '开始年份',
    end_time bigint not null default 0 comment '结束年份',
    certificate VARCHAR(1024) not null default '' comment '证书的链接',
    verified tinyint unsigned not null default 0 comment '是否认证',
    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '导师学历背景表';


create table tutor_ability_map (
    id bigint not null auto_increment comment '主键',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0  comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',

    tutor_id bigint not null comment '导师id',
    course_category_id varchar(32) not null default '' comment '课程分类id',
    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '导师能力表';

create table tutorheroes_user.tutor_statistics (
    id bigint not null auto_increment comment '主键',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0  comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',

    custom_offer_count bigint not null default 0 comment '自定义报价次数',
    offer_accepted_count bigint not null default 0 comment '接受报价次数',
    bid_count bigint not null default 0 comment '投标次数',
    bid_accepted_count bigint not null default 0 comment '接受投标次数',
    deliver_on_time_count bigint not null default 0 comment '按时交付次数',
    deliver_delay_count bigint not null default 0 comment '延期交付次数',
    order_refund_count bigint not null default 0 comment '订单退单数',
    total_income decimal(10,2) not null default 0 comment '累计收入',
    level tinyint unsigned not null default 0 comment '导师等级',

    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '导师能力表';

insert into tutorheroes_user.tutor_statistics (id) values (1644496269906939904);