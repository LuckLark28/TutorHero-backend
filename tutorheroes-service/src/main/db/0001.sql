create database if not exists tutorheroes_service default charset utf8mb4 collate utf8mb4_unicode_ci;

create table if not exists tutorheroes_service.service_goods (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    tutor_id bigint unsigned not null comment '导师id',
    title varchar(80) not null default '' comment '标题',
    description TEXT not null default '' comment '描述',

    course_category_id bigint unsigned not null default 0 comment '课程分类id',
    images varchar(1024) not null default '' comment '图片',
    video varchar(1024) not null default '' comment '视频',
    search_tags varchar(64) not null default '' comment '搜索标签',
    business_type tinyint unsigned not null default 0 comment '业务类型',
    status tinyint unsigned not null default 0 comment '状态',
    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

alter table tutorheroes_service.service_goods modify description TEXT comment '描述';

create index idx_service_goods_tutor_id on tutorheroes_service.service_goods (tutor_id, time_deleted);
create index idx_service_goods_course_category_id on tutorheroes_service.service_goods (course_category_id, time_deleted, status);
create index idx_service_goods_business_type on tutorheroes_service.service_goods (business_type, time_deleted, status);

create table if not exists tutorheroes_service.service_price_package (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    service_goods_id bigint unsigned not null comment '服务商品id',
    detail varchar(32) not null default '' comment '详情',
    delivery_time integer unsigned not null default 0 comment '交付时间',
    price decimal(8, 2) unsigned not null default 0 comment '价格',
    type tinyint unsigned not null default 0 comment '套餐类型',
    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_service_price_package_service_goods_id on tutorheroes_service.service_price_package (service_goods_id, time_deleted);

create table if not exists tutorheroes_service.price_package_field (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    price_package_id bigint unsigned not null comment '套餐id',
    field_code varchar(32) not null comment '字段编码',
    field_value varchar(32) not null comment '字段值',
    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_price_package_field_price_package_id on tutorheroes_service.price_package_field (price_package_id, time_deleted);

create table if not exists tutorheroes_service.service_rate_statistics (
    id bigint unsigned not null comment 'ServiceGoods id',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    tutor_id bigint unsigned not null comment '导师id',
    total_rate_count bigint not null default 0 comment '总评价数',
    one_star_count bigint not null default 0 comment '一星评价数',
    two_star_count bigint not null default 0 comment '二星评价数',
    three_star_count bigint not null default 0 comment '三星评价数',
    four_star_count bigint not null default 0 comment '四星评价数',
    five_star_count bigint not null default 0 comment '五星评价数',

    breakdown1_total bigint not null default 0 comment '细项1总数',
    breakdown2_total bigint not null default 0 comment '细项2总数',
    breakdown3_total bigint not null default 0 comment '细项3总数',

    business_type tinyint unsigned not null comment '业务类型',

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_service_rate_statistics_tutor_id on tutorheroes_service.service_rate_statistics (tutor_id, time_deleted);
create index idx_service_rate_statistics_business_type on tutorheroes_service.service_rate_statistics (business_type, time_deleted);