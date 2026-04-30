package com.brandable.backend.service;

import com.brandable.backend.mapper.PlatformQueryMapper;
import com.brandable.backend.security.UserPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PlatformQueryService {
    private final PlatformQueryMapper mapper;
    private final PasswordEncoder passwordEncoder;

    public PlatformQueryService(PlatformQueryMapper mapper, PasswordEncoder passwordEncoder) {
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Map<String, Object>> studentGrades(Long studentId, String term) {
        return mapper.studentGrades(studentId, term);
    }

    public List<Map<String, Object>> studentExams(Long studentId, String term) {
        return mapper.studentExams(studentId, term);
    }

    public List<Map<String, Object>> studentSchedules(Long studentId) {
        return mapper.studentSchedules(studentId);
    }
    public List<Map<String, Object>> availableCoursesForStudent(Long studentId, String keyword) {
        return mapper.availableCoursesForStudent(studentId, keyword);
    }
    public int studentJoinCourse(Long studentId, Long courseId, String term) {
        Integer exists = mapper.studentCourseExists(studentId, courseId, term);
        if (exists != null && exists > 0) return 0;
        return mapper.insertStudentCourse(studentId, courseId, term);
    }

    public List<Map<String, Object>> emptyClassrooms(Integer weekday, String lessonSlot) {
        return mapper.emptyClassrooms(weekday, lessonSlot);
    }

    public List<Map<String, Object>> teacherSchedules(Long teacherId, String term) {
        return mapper.teacherSchedules(teacherId, term);
    }
    public List<Map<String, Object>> teacherScheduleOptions(Long teacherId, String term) {
        return mapper.teacherScheduleOptions(teacherId, term);
    }
    public int createTeacherSchedule(Long teacherId, Long courseId, Long classroomId, Integer weekday, String lessonSlot, String weekRange, String term) {
        return mapper.insertTeacherSchedule(teacherId, courseId, classroomId, weekday, lessonSlot, weekRange, term);
    }
    public int updateTeacherSchedule(Long teacherId, Long id, Long classroomId, Integer weekday, String lessonSlot, String weekRange) {
        return mapper.updateTeacherSchedule(teacherId, id, classroomId, weekday, lessonSlot, weekRange);
    }
    public int deleteTeacherSchedule(Long teacherId, Long id) {
        return mapper.deleteTeacherSchedule(teacherId, id);
    }

    public List<Map<String, Object>> teacherCourses(Long teacherId, String term) {
        return mapper.teacherCourses(teacherId, term);
    }

    public List<Map<String, Object>> teacherGrades(Long teacherId, Long courseId, String term) {
        return mapper.teacherGrades(teacherId, courseId, term);
    }

    public List<Map<String, Object>> teacherCourseStudents(Long teacherId, Long courseId, String term) {
        return mapper.teacherCourseStudents(teacherId, courseId, term);
    }
    public int addTeacherCourseStudent(Long teacherId, Long courseId, String term, Long studentId) {
        return mapper.insertTeacherCourseStudent(teacherId, courseId, term, studentId);
    }
    public int removeTeacherCourseStudent(Long teacherId, Long courseId, String term, Long studentId) {
        return mapper.deleteTeacherCourseStudent(teacherId, courseId, term, studentId);
    }
    public List<Map<String, Object>> searchStudents(String keyword) {
        return mapper.searchStudents(keyword);
    }

    public int upsertGrade(Long teacherId, Long studentId, Long courseId, String term, Double score, Double gpa) {
        Integer exists = mapper.teacherCourseCount(teacherId, courseId, term);
        if (exists == null || exists == 0) {
            return 0;
        }
        Integer count = mapper.gradeCount(studentId, courseId, term);
        if (count != null && count > 0) {
            return mapper.updateGrade(studentId, courseId, term, score, gpa);
        }
        return mapper.insertGrade(teacherId, studentId, courseId, term, score, gpa);
    }

    public List<Map<String, Object>> teacherExams(Long teacherId, String term) {
        return mapper.teacherExams(teacherId, term);
    }

    public List<String> terms() {
        return mapper.terms();
    }

    public List<Map<String, Object>> merchants() {
        return mapper.merchants();
    }

    public Map<String, Object> homeOverview() {
        Map<String, Object> data = new HashMap<>();
        data.put("banners", mapper.homeBanners());
        data.put("announcements", mapper.homeAnnouncements());
        data.put("merchants", mapper.merchants().stream().limit(6).toList());
        data.put("forumPosts", mapper.forumPosts().stream().limit(8).toList());
        return data;
    }

    public List<Map<String, Object>> forumPosts() {
        return mapper.forumPosts();
    }

    public Map<String, Object> forumPostsPaged(Long userId, Long sectionId, String keyword, Integer page, Integer pageSize) {
        int p = page == null || page < 1 ? 1 : page;
        int ps = pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 50);
        int offset = (p - 1) * ps;
        List<Map<String, Object>> list = mapper.forumPostsPaged(sectionId, keyword, offset, ps, userId);
        Integer total = mapper.forumPostsPagedCount(sectionId, keyword);
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", total == null ? 0 : total);
        data.put("page", p);
        data.put("pageSize", ps);
        return data;
    }

    public List<Map<String, Object>> forumSections() {
        return mapper.forumSections();
    }

    public Map<String, Object> forumPostDetail(Long id) {
        return mapper.forumPostDetail(id);
    }

    public List<Map<String, Object>> forumReplies(Long postId) {
        return mapper.forumReplies(postId);
    }

    public int createForumPost(UserPrincipal user, Long sectionId, String title, String content) {
        return mapper.createForumPost(sectionId, user.getId(), title, content);
    }

    public int createForumReply(UserPrincipal user, Long postId, String content) {
        return mapper.createForumReply(postId, user.getId(), content);
    }

    public boolean toggleForumLike(UserPrincipal user, Long postId) {
        Integer exists = mapper.forumPostLikeExists(postId, user.getId());
        if (exists != null && exists > 0) {
            mapper.deleteForumLike(postId, user.getId());
            return false;
        }
        mapper.createForumLike(postId, user.getId());
        return true;
    }

    public boolean toggleForumFavorite(UserPrincipal user, Long postId) {
        Integer exists = mapper.forumPostFavoriteExists(postId, user.getId());
        if (exists != null && exists > 0) {
            mapper.deleteForumFavorite(postId, user.getId());
            return false;
        }
        mapper.createForumFavorite(postId, user.getId());
        return true;
    }

    public List<Map<String, Object>> myForumPosts(UserPrincipal user) {
        return mapper.myForumPosts(user.getId());
    }

    public List<Map<String, Object>> myForumReplies(UserPrincipal user) {
        return mapper.myForumReplies(user.getId());
    }

    public List<Map<String, Object>> myForumNotifications(UserPrincipal user) {
        return mapper.myForumNotifications(user.getId());
    }
    public int markForumNotificationsRead(UserPrincipal user) {
        return mapper.markForumNotificationsRead(user.getId());
    }

    public int createReservation(UserPrincipal user, Long merchantId, String reserveTime, Integer peopleCount, String remark) {
        return mapper.createReservation(user.getId(), merchantId, reserveTime, peopleCount, remark);
    }

    public List<Map<String, Object>> myReservations(UserPrincipal user) {
        return mapper.myReservations(user.getId());
    }
    public int markReservationNotificationsRead(UserPrincipal user) {
        return mapper.markReservationNotificationsRead(user.getId());
    }

    public int createReview(UserPrincipal user, Long merchantId, Integer rating, String content) {
        return mapper.createReview(user.getId(), merchantId, rating, content);
    }

    public List<Map<String, Object>> merchantReviews(Long merchantId) {
        return mapper.merchantReviews(merchantId);
    }
    public List<Map<String, Object>> merchantReservations(Long merchantId) {
        return mapper.merchantReservations(merchantId);
    }

    public boolean toggleMerchantFavorite(UserPrincipal user, Long merchantId) {
        Integer exists = mapper.merchantFavoriteExists(user.getId(), merchantId);
        if (exists != null && exists > 0) {
            mapper.deleteMerchantFavorite(user.getId(), merchantId);
            return false;
        }
        mapper.createMerchantFavorite(user.getId(), merchantId);
        return true;
    }

    public List<Map<String, Object>> myFavoriteMerchants(UserPrincipal user) {
        return mapper.myFavoriteMerchants(user.getId());
    }

    public List<Map<String, Object>> adminUsers() {
        return mapper.adminUsers();
    }

    public int createAdminUser(String username, String fullName, String roleCode, String department, Long merchantId, String status) {
        return mapper.insertAdminUser(username, fullName, passwordEncoder.encode("123456"), roleCode, department, merchantId, status);
    }

    public int updateAdminUser(Long id, String fullName, String roleCode, String department, Long merchantId, String status) {
        return mapper.updateAdminUser(id, fullName, roleCode, department, merchantId, status);
    }

    public List<Map<String, Object>> adminCourses() {
        return mapper.adminCourses();
    }

    public int createAdminCourse(String courseNo, String courseName, BigDecimal credit, Long teacherId, String term, String status) {
        int rows = mapper.insertAdminCourse(courseNo, courseName, credit, teacherId, term, status);
        List<Map<String, Object>> courses = mapper.adminCourses();
        Long id = courses.stream()
                .filter(c -> courseNo.equals(c.get("course_no")) && term.equals(c.get("term")))
                .map(c -> ((Number) c.get("id")).longValue())
                .findFirst().orElse(null);
        if (id != null) {
            mapper.insertCourseTeacher(teacherId, id, term);
        }
        return rows;
    }

    public int updateAdminCourse(Long id, String courseNo, String courseName, BigDecimal credit, Long teacherId, String term, String status) {
        int rows = mapper.updateAdminCourse(id, courseNo, courseName, credit, teacherId, term, status);
        mapper.deleteCourseTeachersByCourse(id);
        mapper.insertCourseTeacher(teacherId, id, term);
        return rows;
    }

    public List<Map<String, Object>> adminSchedules() {
        return mapper.adminSchedules();
    }
    public int updateAdminSchedule(Long id, Long classroomId, Integer weekday, String lessonSlot, String weekRange, String term) {
        return mapper.updateAdminSchedule(id, classroomId, weekday, lessonSlot, weekRange, term);
    }

    public List<Map<String, Object>> adminMerchants() {
        return mapper.adminMerchants();
    }

    public int createAdminMerchant(String name, Long typeId, String phone, String address, String businessHours, String status, Integer sortNo) {
        return mapper.insertAdminMerchant(name, typeId, phone, address, businessHours, status, sortNo);
    }

    public int updateAdminMerchant(Long id, String name, Long typeId, String phone, String address, String businessHours, String status, Integer sortNo) {
        return mapper.updateAdminMerchant(id, name, typeId, phone, address, businessHours, status, sortNo);
    }

    public List<Map<String, Object>> adminForumPosts() {
        return mapper.adminForumPosts();
    }

    public int updateForumPostStatus(Long id, String status) {
        return mapper.updateForumPostStatus(id, status);
    }

    public List<Map<String, Object>> pendingAdminRegistrations() {
        return mapper.pendingAdminRegistrations();
    }

    public int approveAdminRegistration(Long id) {
        return mapper.updateUserStatus(id, "ENABLED");
    }

    public int rejectAdminRegistration(Long id) {
        return mapper.updateUserStatus(id, "REJECTED");
    }

    public Map<String, Object> todoSummary(UserPrincipal user) {
        Map<String, Object> data = new HashMap<>();
        int weekday = LocalDate.now().getDayOfWeek().getValue();
        String role = user.getRole();
        data.put("role", role);
        data.put("forumNotifications", safeCount(mapper.countMyForumNotifications(user.getId())));
        data.put("favoriteMerchants", safeCount(mapper.countMyFavoriteMerchants(user.getId())));
        data.put("pendingReservations", safeCount(mapper.countMyPendingReservations(user.getId())));
        if ("student".equals(role)) {
            data.put("todayCourses", safeCount(mapper.countTodayStudentCourses(user.getId(), weekday)));
            data.put("upcomingExams14", safeCount(mapper.countUpcomingStudentExams14(user.getId())));
        } else if ("teacher".equals(role)) {
            data.put("todaySchedules", safeCount(mapper.countTodayTeacherSchedules(user.getId(), weekday)));
            data.put("upcomingExams14", safeCount(mapper.countUpcomingTeacherExams14(user.getId())));
        } else if ("admin".equals(role)) {
            data.put("pendingAdminRegistrations", safeCount(mapper.countPendingAdminRegistrations()));
        }
        return data;
    }

    private int safeCount(Integer count) {
        return count == null ? 0 : count;
    }
}
