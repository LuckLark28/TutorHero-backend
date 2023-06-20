create database if not exists tutorheroes_order default charset utf8mb4 collate utf8mb4_unicode_ci;

create table if not exists tutorheroes_order.custom_offer (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    service_goods_id bigint unsigned not null comment '服务商品id',
    target_user_id bigint unsigned not null comment '目标用户id',
    time_to_deliver bigint unsigned not null comment '交付时间',

    price decimal(8,2) unsigned not null comment '价格',
    description VARCHAR(128) not null default '' comment '描述',
    # 这个其实一个冗余字段，因为可以从 serviceGoodsId 得到
    business_type tinyint not null default 0 comment '业务类型',

    status tinyint not null default 0 comment '0 -> 有效, 1 -> 被接受, 2 -> 超时失效',

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_custom_offer_target_user_id on tutorheroes_order.custom_offer (target_user_id, time_deleted);

create table if not exists tutorheroes_order.custom_offer_extra_field (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    custom_offer_id bigint unsigned not null comment 'offer id',
    field_key varchar(32) not null comment '字段名',
    field_value varchar(32) not null comment '字段值',

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_custom_offer_extra_field_custom_offer_id on tutorheroes_order.custom_offer_extra_field (custom_offer_id, time_deleted);

create table if not exists tutorheroes_order.`order` (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    bid_id bigint unsigned not null default 0 comment '需求id',
    offer_id bigint unsigned not null default 0 comment '定制offer id',
    service_goods_id bigint unsigned not null comment '服务商品id',
    customer_id bigint unsigned not null comment '客户id',
    tutor_id bigint unsigned not null comment '导师id',
    time_to_deliver bigint unsigned not null comment '交付时间',
    status tinyint not null default 0 comment '订单状态',
    price decimal(10, 2) unsigned not null comment '价格',
    service_fee decimal(10, 2) unsigned not null comment '服务费',
    time_closed bigint unsigned not null default 0 comment '关闭时间',

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_order_customer_id on tutorheroes_order.`order` (customer_id, time_deleted, status);
create index idx_order_tutor_id on tutorheroes_order.`order` (tutor_id, time_deleted, status);

# create table if not exists tutorheroes_order.order_refund (
#     id bigint unsigned not null comment '订单 id',
#     time_created bigint unsigned not null comment '创建时间',
#     time_updated bigint unsigned not null default 0  comment '更新时间',
#     time_deleted bigint unsigned not null default 0 comment '删除时间',
#
#     refund_amount decimal(10, 2) unsigned not null default 0 comment '退款金额',
#     refund_reason varchar(128) not null default '' comment '退款原因',
#     refund_remark varchar(128) not null default '' comment '退款备注',
#
#     primary key (id)
# ) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table if not exists tutorheroes_order.order_rate (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    order_id bigint unsigned unique not null comment '订单id',
    service_goods_id bigint unsigned not null comment '服务商品id',
    customer_id bigint unsigned not null comment '客户id',
    tutor_id bigint unsigned not null comment '导师id',
    content varchar(128) not null default '' comment '评价内容',
    score tinyint unsigned not null comment '评分',
    breakdown_score varchar(16) not null comment '评分细项',
    images varchar(1024) not null default '' comment '评价图片',

    rate_type tinyint not null default 0 comment '评价类型',

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index idx_order_rate_service_goods_id on tutorheroes_order.order_rate (service_goods_id, time_deleted);
create index idx_order_rate_order_id on tutorheroes_order.order_rate (order_id, time_deleted);
