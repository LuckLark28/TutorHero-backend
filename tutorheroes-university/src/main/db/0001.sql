create database if not exists `tutorheroes_university` default charset utf8mb4 collate utf8mb4_unicode_ci;

create table if not exists tutorheroes_university.university (
    id bigint unsigned not null comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0 comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',
    chinese_name varchar(32) unique not null comment '中文名',
    english_name varchar(128) unique not null comment '英文名',
    abbreviation varchar(32) not null default '' comment '缩写',
    website varchar(1024) not null default '' comment '学校官网',
    address varchar(1024) not null default '' comment '学校地址',
    logo varchar(1024) not null default '' comment '学校logo',
    introduction varchar(1024) not null default '' comment '学校简介',
    qs_rank Integer not null default 0 comment 'QS排名',

    city varchar(32) not null default '' comment '城市',
    province varchar(32) not null default '' comment '省份',
    country varchar(32) not null default '' comment '国家',
    email_domain varchar(64) not null default '' comment '邮箱后缀',

    primary key (id)
) comment '学校表';

INSERT INTO tutorheroes_university.university (id, time_created, time_updated, time_deleted, chinese_name, english_name, abbreviation, website, address, logo, introduction, qs_rank, city, province, country, email_domain) VALUES (1663809173914722305, 1685517993, 0, 0, '香港大学', 'University of Hong Kong', 'HKU', '', '', '', '', 20, '', '', '中国香港', '@hku.hk');
INSERT INTO tutorheroes_university.university (id, time_created, time_updated, time_deleted, chinese_name, english_name, abbreviation, website, address, logo, introduction, qs_rank, city, province, country, email_domain) VALUES (1663809173914722309, 1685517993, 0, 0, '新加坡国立大学', 'National University of Singapore', 'NUS', '', '', '', '', 11, '', '', '新加坡', '@nus.edu.sg');
INSERT INTO tutorheroes_university.university (id, time_created, time_updated, time_deleted, chinese_name, english_name, abbreviation, website, address, logo, introduction, qs_rank, city, province, country, email_domain) VALUES (1663809173914722312, 1685517993, 0, 0, '曼彻斯特大学', 'University of Manchester', 'UOM', '', '', '', '', 27, '', '', '英国', 'manchester.ac.uk');

create table if not exists tutorheroes_university.course_category (
    id bigint unsigned not null auto_increment comment '主键',
    time_created bigint unsigned not null comment '创建时间',
    time_updated bigint unsigned not null default 0  comment '更新时间',
    time_deleted bigint unsigned not null default 0 comment '删除时间',

    chinese_name varchar(32) not null comment '中文名称',
    english_name varchar(32) not null default '' comment '英文名称',
    description varchar(1024) not null default '' comment '课程类别描述',
    level tinyint unsigned not null default 1 comment '层级',
    parent_id INTEGER not null default 0 comment '父能力id',
    primary key (id)
) comment '课程专业类别表';

# insert into tutorheroes_university.course_category (id, time_created, chinese_name, english_name, description, level) values (1, now(), '数学', 'Math', '数学相关', 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, english_name, description, level) values (1, now(), '理科', 'Science', '理科相关', 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, english_name, description, level) values (2, now(), '工科', 'Engineering', '工科相关', 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, english_name, description, level) values (3, now(), '商科', 'Business', '商科', 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, english_name, description, level) values (4, now(), '人文&社科', 'Social Science', '人文 & 社科', 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, english_name, description, level) values (5, now(), '艺术', 'Linguistics', '艺术相关', 1);

insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '数学', 2, 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '物理', 2, 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '化学', 2, 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '生物学', 2, 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '医学', 2, 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '天文学', 2, 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '地理学', 2, 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '海洋学', 2, 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '大气学', 2, 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '地球物理学', 2, 1);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '地质学', 2, 1);

insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '力学', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '机械工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '光学工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '仪器科学与技术', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '材料科学与工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '冶金工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '动力工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '电气工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '信息与通信工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '计算机科学与技术', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '建筑学', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '土木工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '水利工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '测绘科学与技术', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '化学工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '地质资源与地质工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '矿业工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '石油与天然气工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '纺织科学与工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '轻工技术与工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '交通运输工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '船舶与海洋工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '航空航天工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '农业工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '林业工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '环境科学与工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '生物医学工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '食品科学与工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '生物工程', 2, 2);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '软件工程', 2, 2);


insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '经济学', 2, 3);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '金融学', 2, 3);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '会计学', 2, 3);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '国际贸易', 2, 3);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '工商管理', 2, 3);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '电子商务', 2, 3);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '人力资源管理', 2, 3);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '酒店管理', 2, 3);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '物流管理', 2, 3);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '市场营销', 2, 3);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '商业管理', 2, 3);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '税务/税收', 2, 3);


insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '教育学', 2, 4);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '公共政策', 2, 4);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '国际关系', 2, 4);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '人类学', 2, 4);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '法学', 2, 4);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '心理学', 2, 4);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '政治学', 2, 4);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '社会学', 2, 4);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '文学', 2, 5);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '哲学', 2, 5);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '历史学', 2, 5);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '语言学', 2, 5);

insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '艺术学理论', 2, 5);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '平面设计', 2, 5);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '工业设计', 2, 5);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '建筑设计', 2, 5);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '景观设计', 2, 5);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '服装设计', 2, 5);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '珠宝设计', 2, 5);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '室内设计', 2, 5);
insert into tutorheroes_university.course_category (id, time_created, chinese_name, level, parent_id) values (null, now(), '统计', 2, 1);
