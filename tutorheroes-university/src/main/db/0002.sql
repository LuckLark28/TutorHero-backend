create table if not exists tutorheroes_university.order_case (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0 comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    description varchar(1024) not null comment '描述',
    tutor_id bigint unsigned not null comment '导师id',
    business_type tinyint unsigned not null comment '业务类型',
    university_id bigint unsigned not null default 0 comment '大学id',
    course_category_id bigint unsigned not null default 0 comment '课程分类id',
    lot varchar(32) not null default '' comment '批次',
    status tinyint unsigned not null default 0 comment '状态',

    primary key (id)
) engine=innodb default charset=utf8mb4 comment '订单案例表';

create table if not exists tutorheroes_university.order_case_file (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0 comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    order_case_id bigint unsigned not null comment '订单案例id',
    path varchar(1024) not null comment '文件路径',

    primary key (id)
) engine=innodb default charset=utf8mb4 comment '订单案例文件表';