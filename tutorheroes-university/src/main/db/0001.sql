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

INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (1, 20230616090755, 0, 0, '理科', 'Science', '理科相关', 1, 0);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (2, 20230616090755, 0, 0, '工科', 'Engineering', '工科相关', 1, 0);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (3, 20230616090755, 0, 0, '商科', 'Business', '商科', 1, 0);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (4, 20230616090755, 0, 0, '人文&社科', 'Social Science', '人文 & 社科', 1, 0);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (5, 20230616090755, 0, 0, '艺术', 'Linguistics', '艺术相关', 1, 0);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (28, 20230616090755, 0, 0, '数学', '', '', 2, 1);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (29, 20230616090755, 0, 0, '物理', '', '', 2, 1);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (30, 20230616090755, 0, 0, '化学', '', '', 2, 1);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (31, 20230616090755, 0, 0, '生物学', '', '', 2, 1);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (32, 20230616090756, 0, 0, '医学', '', '', 2, 1);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (33, 20230616090756, 0, 0, '天文学', '', '', 2, 1);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (34, 20230616090756, 0, 0, '地理学', '', '', 2, 1);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (35, 20230616090756, 0, 0, '海洋学', '', '', 2, 1);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (36, 20230616090756, 0, 0, '大气学', '', '', 2, 1);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (37, 20230616090756, 0, 0, '地球物理学', '', '', 2, 1);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (38, 20230616090756, 0, 0, '地质学', '', '', 2, 1);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (39, 20230616090756, 0, 0, '力学', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (40, 20230616090756, 0, 0, '机械工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (41, 20230616090757, 0, 0, '光学工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (42, 20230616090757, 0, 0, '仪器科学与技术', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (43, 20230616090757, 0, 0, '材料科学与工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (44, 20230616090757, 0, 0, '冶金工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (45, 20230616090757, 0, 0, '动力工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (46, 20230616090757, 0, 0, '电气工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (47, 20230616090757, 0, 0, '信息与通信工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (48, 20230616090757, 0, 0, '计算机科学与技术', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (49, 20230616090757, 0, 0, '建筑学', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (50, 20230616090758, 0, 0, '土木工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (51, 20230616090758, 0, 0, '水利工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (52, 20230616090758, 0, 0, '测绘科学与技术', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (53, 20230616090758, 0, 0, '化学工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (54, 20230616090758, 0, 0, '地质资源与地质工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (55, 20230616090758, 0, 0, '矿业工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (56, 20230616090758, 0, 0, '石油与天然气工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (57, 20230616090758, 0, 0, '纺织科学与工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (58, 20230616090759, 0, 0, '轻工技术与工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (59, 20230616090759, 0, 0, '交通运输工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (60, 20230616090759, 0, 0, '船舶与海洋工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (61, 20230616090759, 0, 0, '航空航天工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (62, 20230616090759, 0, 0, '农业工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (63, 20230616090759, 0, 0, '林业工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (64, 20230616090759, 0, 0, '环境科学与工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (65, 20230616090759, 0, 0, '生物医学工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (66, 20230616090759, 0, 0, '食品科学与工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (67, 20230616090800, 0, 0, '生物工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (68, 20230616090800, 0, 0, '软件工程', '', '', 2, 2);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (69, 20230616090800, 0, 0, '经济学', '', '', 2, 3);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (70, 20230616090800, 0, 0, '金融学', '', '', 2, 3);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (71, 20230616090800, 0, 0, '会计学', '', '', 2, 3);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (72, 20230616090800, 0, 0, '国际贸易', '', '', 2, 3);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (73, 20230616090800, 0, 0, '工商管理', '', '', 2, 3);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (74, 20230616090800, 0, 0, '电子商务', '', '', 2, 3);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (75, 20230616090800, 0, 0, '人力资源管理', '', '', 2, 3);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (76, 20230616090801, 0, 0, '酒店管理', '', '', 2, 3);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (77, 20230616090801, 0, 0, '物流管理', '', '', 2, 3);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (78, 20230616090801, 0, 0, '市场营销', '', '', 2, 3);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (79, 20230616090801, 0, 0, '商业管理', '', '', 2, 3);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (80, 20230616090801, 0, 0, '税务/税收', '', '', 2, 3);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (81, 20230616090801, 0, 0, '教育学', '', '', 2, 4);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (82, 20230616090801, 0, 0, '公共政策', '', '', 2, 4);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (83, 20230616090801, 0, 0, '国际关系', '', '', 2, 4);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (84, 20230616090801, 0, 0, '人类学', '', '', 2, 4);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (85, 20230616090802, 0, 0, '法学', '', '', 2, 4);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (86, 20230616090802, 0, 0, '心理学', '', '', 2, 4);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (87, 20230616090802, 0, 0, '政治学', '', '', 2, 4);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (88, 20230616090802, 0, 0, '社会学', '', '', 2, 4);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (89, 20230616090802, 0, 0, '文学', '', '', 2, 5);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (90, 20230616090802, 0, 0, '哲学', '', '', 2, 5);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (91, 20230616090802, 0, 0, '历史学', '', '', 2, 5);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (92, 20230616090802, 0, 0, '语言学', '', '', 2, 5);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (93, 20230616090802, 0, 0, '艺术学理论', '', '', 2, 5);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (94, 20230616090803, 0, 0, '平面设计', '', '', 2, 5);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (95, 20230616090803, 0, 0, '工业设计', '', '', 2, 5);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (96, 20230616090803, 0, 0, '建筑设计', '', '', 2, 5);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (97, 20230616090803, 0, 0, '景观设计', '', '', 2, 5);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (98, 20230616090803, 0, 0, '服装设计', '', '', 2, 5);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (99, 20230616090803, 0, 0, '珠宝设计', '', '', 2, 5);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (100, 20230616090803, 0, 0, '室内设计', '', '', 2, 5);
INSERT INTO tutorheroes_university.course_category (id, time_created, time_updated, time_deleted, chinese_name, english_name, description, level, parent_id) VALUES (101, 20230617221339, 0, 0, '统计', '', '', 2, 1);
