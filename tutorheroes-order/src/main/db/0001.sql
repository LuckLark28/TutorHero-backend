create database if not exists tutorheroes_order default charset utf8mb4 collate utf8mb4_unicode_ci;

create table if not exists tutorheroes_order.custom_offer (
    id bigint not null comment '主键',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0  comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',

    service_goods_id bigint not null comment '服务商品id',
    target_user_id bigint not null comment '目标用户id',
    time_to_deliver bigint not null comment '交付时间',
#     valid_until bigint not null comment '有效期',
    price decimal(8,2) not null comment '价格',
    description VARCHAR(128) not null default '' comment '描述',
    # 这个其实一个冗余字段，因为可以从 serviceGoodsId 得到
    business_type tinyint not null default 0 comment '业务类型',

    status tinyint not null default 0 comment '0 -> 有效, 1 -> 被接受, 2 -> 超时失效',

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;


create table if not exists tutorheroes_order.custom_offer_extra_field (
    id bigint not null comment '主键',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0  comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',

    custom_offer_id bigint not null comment '定制服务id',
    field_key varchar(32) not null comment '字段名',
    field_value varchar(32) not null comment '字段值',

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;
