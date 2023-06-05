create database if not exists `tutorheroes_university` default charset utf8mb4 collate utf8mb4_unicode_ci;


create table if not exists tutorheroes_university.university (
    id bigint not null comment '自增id',
    time_created bigint not null default 0 comment '创建时间',
    time_updated bigint not null default 0 comment '更新时间',
    time_deleted bigint not null default 0 comment '删除时间',
    chinese_name varchar(32) unique not null comment '中文名',
    english_name varchar(32) unique not null comment '英文名',
    abbreviation varchar(32) not null comment '缩写',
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

create table if not exists tutorheroes_university.course_category (
                         id bigint not null auto_increment comment '主键',
                         time_created bigint not null default 0 comment '创建时间',
                         time_updated bigint not null default 0  comment '更新时间',
                         time_deleted bigint not null default 0 comment '删除时间',

                         chinese_name varchar(32) not null default '' comment '中文名称',
                         english_name varchar(32) not null default '' comment '英文名称',
                         description varchar(1024) not null default '' comment '课程类别描述',
                         level tinyint unsigned not null default 0 comment '层级',
                         parent_id INTEGER not null default 0 comment '父能力id',
                         primary key (id)
) comment '课程专业类别表';

insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level) values (1, '语言', 'Linguistics', '语言培训相关', 1);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level) values (2, '数学', 'Math', '数学相关', 1);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level) values (3, '理科', 'Science', '理科相关', 1);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level) values (4, '工科', 'Engineering', '工科相关', 1);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level) values (5, '商科', 'Business', '商科', 1);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level) values (6, '社科', 'Social Science', '人文 & 社科', 1);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level) values (7, '计算机', 'Computer Science', '计算机', 1);

insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '雅思', 'IELTS', '雅思相关的', 2, 1);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '托福', 'TOEFL', '托福相关的', 2, 1);

insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '代数', 'Algebra', '代数', 2, 2);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '微积分', 'Calculus', '微积分相关的', 2, 2);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '微分方程', 'Differential Equations', '微分方程相关的', 2, 2);

insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '机械', 'Mechanics', '机械相关的', 2, 3);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '物理', 'Physics', '物理相关的', 2, 3);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '化学', 'Chemistry', '化学相关的', 2, 3);

insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '土木工程', 'Civil Engineering', '土木工程相关的', 2, 4);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '化学工程', 'Chemical Engineering', '土木工程相关的', 2, 4);

insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '金融', 'Finance', '金融相关的', 2, 5);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '市场营销', 'Marketing', '市场营销相关的', 2, 5);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '管理学', 'Management', '市场营销相关的', 2, 5);

insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '历史', 'History', '历史相关的', 2, 6);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '政治', 'Politics', '政治相关的', 2, 6);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, '心理学', 'Psychology', '心理学相关的', 2, 6);

insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, 'Python', 'Python', 'python相关的', 2, 7);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, 'Java', 'Java', 'java相关的', 2, 7);
insert into tutorheroes_university.course_category (id, chinese_name, english_name, description, level, parent_id) values (null, 'C/C++', 'C/C++', 'C++相关的', 2, 7);


