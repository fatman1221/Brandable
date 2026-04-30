create table if not exists sys_user (
    id bigint primary key auto_increment,
    username varchar(64) not null unique,
    full_name varchar(64) not null,
    password_hash varchar(128) not null,
    role_code varchar(32) not null,
    department varchar(64),
    class_name varchar(64),
    student_no varchar(32),
    merchant_id bigint,
    status varchar(16) not null default 'ENABLED',
    created_at datetime not null,
    updated_at datetime not null
);

create table if not exists course (
    id bigint primary key auto_increment,
    course_no varchar(32) not null,
    course_name varchar(128) not null,
    credit decimal(4,1) default 0,
    teacher_id bigint,
    term varchar(32) not null,
    status varchar(16) not null default 'OPEN'
);

create table if not exists classroom (
    id bigint primary key auto_increment,
    building varchar(32) not null,
    room_no varchar(32) not null,
    capacity int default 0,
    room_type varchar(32) default 'NORMAL'
);

create table if not exists course_schedule (
    id bigint primary key auto_increment,
    course_id bigint not null,
    classroom_id bigint,
    weekday int not null,
    lesson_slot varchar(16) not null,
    week_range varchar(32) not null,
    term varchar(32) not null
);

create table if not exists user_course_schedule (
    id bigint primary key auto_increment,
    teacher_id bigint not null,
    course_id bigint not null,
    classroom_id bigint,
    weekday int not null,
    lesson_slot varchar(16) not null,
    week_range varchar(32) not null,
    term varchar(32) not null
);

create table if not exists student_course (
    id bigint primary key auto_increment,
    student_id bigint not null,
    course_id bigint not null,
    term varchar(32) not null
);

create table if not exists course_teacher (
    id bigint primary key auto_increment,
    teacher_id bigint not null,
    course_id bigint not null,
    term varchar(32) not null
);

create table if not exists grade (
    id bigint primary key auto_increment,
    student_id bigint not null,
    course_id bigint not null,
    term varchar(32) not null,
    score decimal(5,2),
    gpa decimal(3,2),
    published tinyint not null default 0,
    created_by bigint,
    created_at datetime not null,
    updated_at datetime not null,
    unique key uk_grade(student_id, course_id, term)
);

create table if not exists exam (
    id bigint primary key auto_increment,
    course_id bigint not null,
    exam_name varchar(128) not null,
    exam_time datetime not null,
    classroom_id bigint,
    invigilator_id bigint
);

create table if not exists exam_student (
    id bigint primary key auto_increment,
    exam_id bigint not null,
    student_id bigint not null,
    seat_no varchar(16)
);

create table if not exists service_type (
    id bigint primary key auto_increment,
    type_name varchar(64) not null,
    sort_no int default 0
);

create table if not exists merchant (
    id bigint primary key auto_increment,
    name varchar(128) not null,
    type_id bigint,
    phone varchar(32),
    address varchar(255),
    business_hours varchar(64),
    status varchar(16) not null default 'UP',
    sort_no int default 0
);

create table if not exists forum_section (
    id bigint primary key auto_increment,
    name varchar(64) not null
);

create table if not exists forum_post (
    id bigint primary key auto_increment,
    section_id bigint not null,
    user_id bigint not null,
    title varchar(255) not null,
    content text not null,
    is_top tinyint not null default 0,
    is_featured tinyint not null default 0,
    status varchar(16) not null default 'NORMAL',
    created_at datetime not null
);

create table if not exists forum_reply (
    id bigint primary key auto_increment,
    post_id bigint not null,
    user_id bigint not null,
    content text not null,
    status varchar(16) not null default 'NORMAL',
    created_at datetime not null,
    notification_read tinyint not null default 0
);

create table if not exists forum_post_like (
    id bigint primary key auto_increment,
    post_id bigint not null,
    user_id bigint not null,
    created_at datetime not null,
    unique key uk_forum_like(post_id, user_id)
);

create table if not exists forum_post_favorite (
    id bigint primary key auto_increment,
    post_id bigint not null,
    user_id bigint not null,
    created_at datetime not null,
    unique key uk_forum_favorite(post_id, user_id)
);

create table if not exists reservation (
    id bigint primary key auto_increment,
    user_id bigint not null,
    merchant_id bigint not null,
    reserve_time varchar(64) not null,
    people_count int not null,
    remark varchar(255),
    status varchar(16) not null default 'PENDING',
    created_at datetime not null,
    notification_read tinyint not null default 0
);

create table if not exists review (
    id bigint primary key auto_increment,
    user_id bigint not null,
    merchant_id bigint not null,
    rating int not null,
    content text not null,
    status varchar(16) not null default 'NORMAL',
    created_at datetime not null
);

create table if not exists merchant_favorite (
    id bigint primary key auto_increment,
    user_id bigint not null,
    merchant_id bigint not null,
    created_at datetime not null,
    unique key uk_merchant_favorite(user_id, merchant_id)
);

create table if not exists banner (
    id bigint primary key auto_increment,
    title varchar(128) not null,
    image_url varchar(255) not null,
    link_url varchar(255),
    sort_no int default 0,
    enabled tinyint not null default 1
);

create table if not exists announcement (
    id bigint primary key auto_increment,
    title varchar(128) not null,
    content text not null,
    start_time datetime,
    end_time datetime,
    status varchar(16) not null default 'ACTIVE'
);
