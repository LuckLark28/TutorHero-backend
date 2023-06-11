create database if not exists tutorheroes_payment character set utf8 collate utf8_general_ci;

create table if not exists tutorheroes_payment.payment (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    user_id bigint unsigned not null comment '用户id',
    order_id bigint unsigned not null comment '订单id',
    payment_type tinyint unsigned not null default 0 comment '支付类型',
    payment_id bigint unsigned not null comment '对应支付表的对应支付id',
    total_amount decimal(10,2) unsigned not null comment '支付总金额',
    receipt_amount decimal(10,2) unsigned not null comment '实收金额',
    invoice_amount decimal(10,2) unsigned not null default 0 comment '开票金额',
    primary key (id)
) engine=InnoDB default charset=utf8;
create index idx_user_id on tutorheroes_payment.payment (user_id);

create table if not exists tutorheroes_payment.alipay_payment (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    order_id bigint unsigned not null comment '订单id',
    trade_no varchar(64) not null comment '支付宝交易号',
    buyer_id bigint not null default 0 comment '买家支付宝用户号',
    seller_id bigint not null default 0 comment '卖家支付宝用户号',
    total_amount decimal(10,2) unsigned not null comment '订单总金额',
    receipt_amount decimal(10,2) unsigned not null comment '实收金额',
    invoice_amount decimal(10,2) unsigned default 0 not null comment '开票金额',
    buyer_pay_amount decimal(10,2) unsigned default 0 not null comment '付款金额',
    gmt_payment bigint unsigned not null comment '交易支付时间',
    fund_bill_list varchar(512) not null comment '支付成功的各个渠道金额信息',
    primary key (id)
) engine=InnoDB default charset=utf8;

alter table tutorheroes_payment.payment modify column invoice_amount decimal(10,2) not null default 0 comment '开票金额';

create table if not exists tutorheroes_payment.wx_payment (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    order_id bigint unsigned not null comment '订单id',
    transaction_id varchar(32) not null comment '微信支付订单号',
    bank_type varchar(16) not null default '' default '' comment '付款银行',
    open_id varchar(128) not null comment '用户open_id',
    total DECIMAL(10, 2) unsigned not null comment '订单金额',
    payer_total DECIMAL(10, 2) unsigned not null comment '用户实际支付金额',
    success_time bigint unsigned not null comment '支付成功时间',

    primary key (id)
) engine=InnoDB default charset=utf8;
