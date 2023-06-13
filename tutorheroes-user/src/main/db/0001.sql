create database if not exists `tutorheroes_user` default charset utf8mb4 collate utf8mb4_unicode_ci;

create table tutorheroes_user.user (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    email varchar(255) not null default '' comment '邮箱',
    phone varchar(255) not null default '' comment '手机号',
    open_id varchar(255) not null default '' comment '微信open_id',
    union_id varchar(255) not null default '' comment '微信union_id',
    wechat_nickname varchar(255) not null default '' comment '微信昵称',
    wechat_avatar varchar(1024) not null default '' comment '微信头像',

    nickname varchar(32) not null default '' comment '昵称',
    avatar varchar(1024) not null default '' comment '头像',
    gender tinyint unsigned not null default 0 comment '性别',

    `name` varchar(32) not null default '' comment '姓名',

    source_from varchar(32) not null default '' comment '来源',

    is_tutor tinyint unsigned not null default 0 comment '是否是导师 0 否 1 是',

    status tinyint unsigned not null default 1 comment '用户状态',
    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '用户表';

create index idx_user_email on tutorheroes_user.user (email, time_deleted);
create index idx_user_phone on tutorheroes_user.user (phone, time_deleted);
create index idx_user_is_tutor on tutorheroes_user.user (is_tutor, time_deleted);

create table tutorheroes_user.user_write_off_log (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    leave_reason_select VARCHAR(32) not null default '' comment '注销的选择原因',
    leave_reason VARCHAR(256) not null default '' comment '注销的文字原因',
    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '用户注销记录表';

create table tutorheroes_user.notification_setting (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    chatroom_notification tinyint unsigned not null default 1 comment '聊天室通知',
    order_activity_notification tinyint unsigned not null default 1 comment '订单活动通知',
    order_status_update_notification tinyint unsigned not null default 1 comment '订单状态更新通知',
    rate_reminder_notification tinyint unsigned not null default 1 comment '订单评价提醒通知',
    tutor_comment_notification tinyint unsigned not null default 1 comment '订单导师评价通知',
    allow_real_time_message tinyint unsigned not null default 1 comment '允许实时消息',
    allow_audio tinyint unsigned not null default 1 comment '允许声音',

    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '用户通知设置表';

create table tutorheroes_user.tutor (
    id bigint unsigned not null comment 'user id 唯一映射',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    name varchar(32) not null default '' comment '导师名称',
    biography varchar(1024) not null default '' comment '导师简介',
    languages varchar(64) not null default '' comment '导师会的语言，用逗号分割',
    level tinyint unsigned not null default 0 comment '导师等级',
    status tinyint unsigned not null default 1 comment '导师状态',

    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '导师表';

create table tutorheroes_user.tutor_education (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    tutor_id bigint unsigned not null comment '导师id',
    university_id bigint unsigned not null comment '学校',
    degree tinyint unsigned not null comment '学历',
    major varchar(64) not null default '' comment '专业',
    start_time bigint unsigned not null default 0 comment '开始年份',
    end_time bigint unsigned not null default 0 comment '结束年份',
    certificate VARCHAR(1024) not null default '' comment '证书的链接',
    verified tinyint unsigned not null default 0 comment '是否认证',
    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '导师学历背景表';
create index idx_tutor_education_tutor_id on tutorheroes_user.tutor_education (tutor_id, time_deleted);

create table tutorheroes_user.tutor_ability_map (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    tutor_id bigint unsigned not null comment 'tutor id',
    course_category_id bigint unsigned not null comment '课程分类id',
    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '导师能力表';
create index idx_tutor_ability_map_tutor_id on tutorheroes_user.tutor_ability_map (tutor_id, time_deleted);

create table tutorheroes_user.tutor_statistics (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    custom_offer_count int unsigned not null default 0 comment '自定义报价次数',
    offer_accepted_count int unsigned not null default 0 comment '接受报价次数',
    bid_count int unsigned not null default 0 comment '投标次数',
    bid_accepted_count int unsigned not null default 0 comment '接受投标次数',
    deliver_on_time_count int unsigned not null default 0 comment '按时交付次数',
    deliver_delay_count int unsigned not null default 0 comment '延期交付次数',
    order_refund_count int unsigned not null default 0 comment '订单退单数',
    total_income decimal(10,2) unsigned not null default 0 comment '累计收入',
    level tinyint unsigned not null default 0 comment '导师等级',

    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '导师统计数据表';

INSERT INTO tutorheroes_user.user (id, time_created, time_updated, time_deleted, email, phone, open_id, union_id, wechat_nickname, wechat_avatar, nickname, avatar, name, invite_code, source_from, inviter_id, is_tutor, status) VALUES (1644496269906939904, 1684898810, 1686361365, 0, 'wangyg0042@163.com', '', '', '', null, null, 'sally', 'http://oss.tutorhero.top/FmhXe3x4C8I8543lBBe6RhL4VF-l', '', '', '', 0, 1, 1);
INSERT INTO tutorheroes_user.user (id, time_created, time_updated, time_deleted, email, phone, open_id, union_id, wechat_nickname, wechat_avatar, nickname, avatar, name, invite_code, source_from, inviter_id, is_tutor, status) VALUES (1655923304985841666, 1685687420, 0, 0, 'debug@tutorhero.top', '', '', '', '', '', 'ophelia', '', '', '', '', 0, 0, 1);

create table tutorheroes_user.user_invitation_log (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',
    inviter_id bigint unsigned not null comment '邀请人id',
    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment '用户邀请记录表';

create index idx_user_invitation_log_inviter_id on tutorheroes_user.user_invitation_log (inviter_id, time_deleted);

create table tutorheroes_user.tutor_invitation_log (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',
    inviter_id bigint unsigned not null comment '邀请人id',
    primary key (id)
) engine = InnoDB default charset = utf8mb4 collate = utf8mb4_unicode_ci comment 'tutor 邀请记录表';

create index idx_tutor_invitation_log_inviter_id on tutorheroes_user.tutor_invitation_log (inviter_id, time_deleted);
