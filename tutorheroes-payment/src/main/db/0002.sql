alter table tutorheroes_payment.payment modify column order_id bigint unsigned not null default 0 comment '订单id';
alter table tutorheroes_payment.payment modify column payment_id bigint unsigned not null default 0 comment '对应支付表的对应支付id';
alter table tutorheroes_payment.payment modify column receipt_amount decimal(10,2) unsigned not null default 0 comment '实收金额';
alter table tutorheroes_payment.alipay_payment rename column order_id to out_trade_no;
alter table tutorheroes_payment.alipay_payment modify column out_trade_no varchar(64) not null comment 'trade_no';

create table tutorheroes_payment.discount_coupon (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    name varchar(16) not null comment '券的名称',
    description varchar(1024) not null default '' comment '券的详细介绍',
    rate integer unsigned not null default 0,
    maximum_amount integer unsigned not null default 0,

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table tutorheroes_payment.tutor_bonus_coupon (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    name varchar(16) not null comment '券的名称',
    description varchar(1024) not null default '' comment '券的详细介绍',
    rate integer unsigned not null default 0,
    maximum_amount integer unsigned not null default 0,

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table tutorheroes_payment.exempt_coupon (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    name varchar(16) not null comment '券的名称',
    description varchar(1024) not null default '' comment '券的详细介绍',
    exempt_type tinyint unsigned not null comment '减免类型',

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table tutorheroes_payment.coupon_user_map (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    user_id bigint unsigned not null default 0 comment '用户 id',
    coupon_id bigint unsigned not null comment '券 id',
    coupon_type tinyint unsigned not null comment '对应券表',
    time_used bigint unsigned not null default 0 comment '使用时间',
    order_id bigint unsigned not null default 0 comment '订单 id',
    time_expired bigint unsigned not null comment '过期时间',

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create index coupon_user_user_id on tutorheroes_payment.coupon_user_map (user_id, time_deleted);

create table tutorheroes_payment.wallet_account (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    balance decimal(10, 2) unsigned not null default 0 comment '余额',
    deposit decimal(8, 2) unsigned not null default 0 comment '押金',
    cooling_off decimal(10, 2) unsigned not null default 0 comment '冷静期金额',

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table tutorheroes_payment.top_up_order (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    user_id bigint unsigned not null default 0 comment '用户 id',
    amount decimal(10, 2) unsigned not null default 0 comment '充值金额',
    status tinyint unsigned not null default 0 comment '订单状态',

    primary key (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

INSERT INTO tutorheroes_payment.discount_coupon (id, time_created, time_updated, time_deleted, name, description, rate, maximum_amount) VALUES (1673652814233530370, 1687864900, 1687875633, 0, '9 折优惠券', '在支付订单时，可以对于订单金额（不包括服务费）的部分打九折优惠。优惠方式不可叠加。', 90, 1000);

DROP TABLE IF EXISTS tutorheroes_payment.`undo_log`;

CREATE TABLE tutorheroes_payment.`undo_log` (
                            `id` bigint NOT NULL AUTO_INCREMENT,
                            `branch_id` bigint NOT NULL,
                            `xid` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                            `context` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
                            `rollback_info` longblob NOT NULL,
                            `log_status` int NOT NULL,
                            `log_created` datetime NOT NULL,
                            `log_modified` datetime NOT NULL,
                            PRIMARY KEY (`id`) USING BTREE,
                            UNIQUE KEY `ux_undo_log` (`xid`,`branch_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=397 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

alter table tutorheroes_payment.payment add column payment_method tinyint unsigned not null default 0 comment '支付方式';