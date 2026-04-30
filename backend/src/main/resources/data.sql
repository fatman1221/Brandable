delete from forum_reply;
delete from forum_post_favorite;
delete from forum_post_like;
delete from review;
delete from merchant_favorite;
delete from reservation;
delete from forum_post;
delete from forum_section;
delete from announcement;
delete from banner;
delete from merchant;
delete from service_type;
delete from exam_student;
delete from exam;
delete from grade;
delete from course_teacher;
delete from student_course;
delete from user_course_schedule;
delete from course_schedule;
delete from classroom;
delete from course;

insert into service_type(id, type_name, sort_no) values
(1, '餐饮', 1),
(2, '零售', 2),
(3, '生活服务', 3),
(4, '学习服务', 4);

insert into merchant(id, name, type_id, phone, address, business_hours, status, sort_no) values
(1, '青年轻食工坊', 1, '13000000001', '青年街 A1', '09:00-21:00', 'UP', 1),
(2, '校园打印中心', 3, '13000000002', '青年街 B2', '08:30-20:00', 'UP', 2),
(3, '青街便利店', 2, '13000000003', '青年街 A3', '07:00-23:00', 'UP', 3),
(4, '北门咖啡实验室', 1, '13000000004', '青年街 C1', '10:00-22:00', 'UP', 4),
(5, '青街烘焙屋', 1, '13000000005', '青年街 C3', '09:00-21:30', 'UP', 5),
(6, '文创与办公店', 2, '13000000006', '青年街 B1', '09:00-20:30', 'UP', 6),
(7, '自习资料服务站', 4, '13000000007', '青年街 D2', '08:00-22:00', 'UP', 7),
(8, '校园数码维修', 3, '13000000008', '青年街 A5', '10:00-21:00', 'UP', 8);


insert into banner(id, title, image_url, link_url, sort_no, enabled) values
(1, '青年街春季活动', 'https://images.unsplash.com/photo-1491553895911-0055eca6402d?auto=format&fit=crop&w=1200&q=80', '#', 1, 1),
(2, '学习空间开放周', 'https://images.unsplash.com/photo-1523240795612-9a054b0db644?auto=format&fit=crop&w=1200&q=80', '#', 2, 1),
(3, '夜跑社团招新', 'https://images.unsplash.com/photo-1517963879433-6ad2b056d712?auto=format&fit=crop&w=1200&q=80', '#', 3, 1);

insert into announcement(id, title, content, start_time, end_time, status) values
(1, '平台新版本上线', '新增论坛互动、首页轮播和商户推荐。', now(), date_add(now(), interval 30 day), 'ACTIVE'),
(2, '期中考试周提醒', '请同学们及时查看考试安排与教室变更通知。', now(), date_add(now(), interval 20 day), 'ACTIVE'),
(3, '青年街商户反馈通道', '欢迎在论坛“服务反馈”版块留言。', now(), date_add(now(), interval 30 day), 'ACTIVE');

insert into forum_section(id, name) values
(1, '全部'),
(2, '美食'),
(3, '失物'),
(4, '互助问答'),
(5, '吐槽'),
(6, '交友'),
(7, '租房转租');

insert into course(id, course_no, course_name, credit, teacher_id, term, status) values
(1, 'CS101', '数据库系统', 3.0, 2, '2025-2026-2', 'OPEN'),
(2, 'CS102', 'Web 开发技术', 2.5, 2, '2025-2026-2', 'OPEN'),
(3, 'ME201', '机械设计基础', 3.0, 6, '2025-2026-2', 'OPEN'),
(4, 'MG301', '运营管理', 2.0, 7, '2025-2026-2', 'OPEN');

insert into classroom(id, building, room_no, capacity, room_type) values
(1, '一教', 'A101', 80, 'MULTIMEDIA'),
(2, '一教', 'A102', 60, 'NORMAL'),
(3, '二教', 'B301', 100, 'MULTIMEDIA'),
(4, '二教', 'B105', 60, 'NORMAL');

insert into course_schedule(id, course_id, classroom_id, weekday, lesson_slot, week_range, term) values
(1, 1, 1, 1, '1-2', '1-16', '2025-2026-2'),
(2, 2, 3, 3, '3-4', '1-16', '2025-2026-2'),
(3, 3, 2, 2, '5-6', '1-16', '2025-2026-2'),
(4, 4, 4, 4, '7-8', '1-16', '2025-2026-2');

insert into student_course(id, student_id, course_id, term) values
(1, 1, 1, '2025-2026-2'),
(2, 1, 2, '2025-2026-2'),
(3, 4, 3, '2025-2026-2'),
(4, 5, 4, '2025-2026-2');

insert into course_teacher(id, teacher_id, course_id, term) values
(1, 2, 1, '2025-2026-2'),
(2, 2, 2, '2025-2026-2'),
(3, 6, 3, '2025-2026-2'),
(4, 7, 4, '2025-2026-2');

insert into grade(id, student_id, course_id, term, score, gpa, published, created_by, created_at, updated_at) values
(1, 1, 1, '2025-2026-2', 88.0, 3.8, 1, 2, now(), now()),
(2, 1, 2, '2025-2026-2', 92.0, 4.0, 1, 2, now(), now()),
(3, 4, 3, '2025-2026-2', 85.0, 3.5, 1, 6, now(), now()),
(4, 5, 4, '2025-2026-2', 90.0, 3.9, 1, 7, now(), now());

insert into exam(id, course_id, exam_name, exam_time, classroom_id, invigilator_id) values
(1, 1, '数据库系统期末考试', '2026-01-20 09:00:00', 1, 2),
(2, 2, 'Web 开发技术期末考试', '2026-01-22 14:00:00', 3, 2);

insert into exam_student(id, exam_id, student_id, seat_no) values
(1, 1, 1, 'A-08'),
(2, 2, 1, 'B-16'),
(3, 1, 4, 'A-15');

insert into forum_post(id, section_id, user_id, title, content, is_top, is_featured, status, created_at) values
(1, 2, 1, '青年街哪家轻食值得冲？', '想找性价比高且健康一点的晚餐。', 0, 0, 'NORMAL', now()),
(2, 4, 2, '空教室共享贴', '周三 3-4 节二教 B301 适合小组讨论。', 1, 0, 'NORMAL', now()),
(3, 3, 4, '寻物：黑色雨伞', '昨晚在一教 A101 丢失，捡到请联系。', 0, 0, 'NORMAL', now()),
(4, 7, 5, '求合租青年街附近', '预算 1200 左右，女生优先。', 0, 0, 'NORMAL', now());

insert into forum_reply(id, post_id, user_id, content, status, created_at) values
(1, 1, 2, 'A1 那家轻食套餐不错，晚饭高峰记得提前去。', 'NORMAL', now()),
(2, 1, 1, '收到，今天就去试试。', 'NORMAL', now());

insert into forum_post_like(id, post_id, user_id, created_at) values
(1, 1, 1, now()),
(2, 2, 1, now());

insert into forum_post_favorite(id, post_id, user_id, created_at) values
(1, 2, 1, now());

insert into reservation(id, user_id, merchant_id, reserve_time, people_count, remark, status, created_at) values
(1, 1, 1, '2026-03-10 18:30', 2, '靠窗优先', 'CONFIRMED', now()),
(2, 1, 2, '2026-03-12 14:00', 1, '打印论文', 'PENDING', now());

insert into review(id, user_id, merchant_id, rating, content, status, created_at) values
(1, 1, 1, 5, '轻食口味不错，出餐很快。', 'NORMAL', now()),
(2, 1, 2, 4, '服务态度好，晚高峰排队稍久。', 'NORMAL', now());
