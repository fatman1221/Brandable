package com.brandable.backend.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface PlatformQueryMapper {
    List<Map<String, Object>> studentGrades(@Param("studentId") Long studentId, @Param("term") String term);

    List<Map<String, Object>> studentExams(@Param("studentId") Long studentId, @Param("term") String term);

    List<Map<String, Object>> studentSchedules(@Param("studentId") Long studentId);
    List<Map<String, Object>> availableCoursesForStudent(@Param("studentId") Long studentId, @Param("keyword") String keyword);
    Integer studentCourseExists(@Param("studentId") Long studentId, @Param("courseId") Long courseId, @Param("term") String term);
    int insertStudentCourse(@Param("studentId") Long studentId, @Param("courseId") Long courseId, @Param("term") String term);

    List<Map<String, Object>> emptyClassrooms(@Param("weekday") Integer weekday, @Param("lessonSlot") String lessonSlot);

    List<Map<String, Object>> teacherSchedules(@Param("teacherId") Long teacherId, @Param("term") String term);
    List<Map<String, Object>> teacherScheduleOptions(@Param("teacherId") Long teacherId, @Param("term") String term);
    int insertTeacherSchedule(@Param("teacherId") Long teacherId, @Param("courseId") Long courseId, @Param("classroomId") Long classroomId,
                              @Param("weekday") Integer weekday, @Param("lessonSlot") String lessonSlot, @Param("weekRange") String weekRange,
                              @Param("term") String term);
    int updateTeacherSchedule(@Param("teacherId") Long teacherId, @Param("id") Long id, @Param("classroomId") Long classroomId,
                              @Param("weekday") Integer weekday, @Param("lessonSlot") String lessonSlot, @Param("weekRange") String weekRange);
    int deleteTeacherSchedule(@Param("teacherId") Long teacherId, @Param("id") Long id);

    List<Map<String, Object>> teacherCourses(@Param("teacherId") Long teacherId, @Param("term") String term);

    List<Map<String, Object>> teacherGrades(@Param("teacherId") Long teacherId, @Param("courseId") Long courseId, @Param("term") String term);

    List<Map<String, Object>> teacherCourseStudents(@Param("teacherId") Long teacherId, @Param("courseId") Long courseId, @Param("term") String term);
    int insertTeacherCourseStudent(@Param("teacherId") Long teacherId, @Param("courseId") Long courseId, @Param("term") String term, @Param("studentId") Long studentId);
    int deleteTeacherCourseStudent(@Param("teacherId") Long teacherId, @Param("courseId") Long courseId, @Param("term") String term, @Param("studentId") Long studentId);
    List<Map<String, Object>> searchStudents(@Param("keyword") String keyword);

    Integer teacherCourseCount(@Param("teacherId") Long teacherId, @Param("courseId") Long courseId, @Param("term") String term);

    Integer gradeCount(@Param("studentId") Long studentId, @Param("courseId") Long courseId, @Param("term") String term);

    int updateGrade(@Param("studentId") Long studentId, @Param("courseId") Long courseId, @Param("term") String term,
                    @Param("score") Double score, @Param("gpa") Double gpa);

    int insertGrade(@Param("teacherId") Long teacherId, @Param("studentId") Long studentId, @Param("courseId") Long courseId,
                    @Param("term") String term, @Param("score") Double score, @Param("gpa") Double gpa);

    List<Map<String, Object>> teacherExams(@Param("teacherId") Long teacherId, @Param("term") String term);

    List<String> terms();

    List<Map<String, Object>> merchants();

    List<Map<String, Object>> homeBanners();

    List<Map<String, Object>> homeAnnouncements();

    List<Map<String, Object>> forumPosts();

    List<Map<String, Object>> forumSections();

    List<Map<String, Object>> forumPostsPaged(@Param("sectionId") Long sectionId, @Param("keyword") String keyword,
                                              @Param("offset") Integer offset, @Param("pageSize") Integer pageSize,
                                              @Param("userId") Long userId);

    Integer forumPostsPagedCount(@Param("sectionId") Long sectionId, @Param("keyword") String keyword);

    Map<String, Object> forumPostDetail(@Param("id") Long id);

    List<Map<String, Object>> forumReplies(@Param("postId") Long postId);

    int createForumPost(@Param("sectionId") Long sectionId, @Param("userId") Long userId,
                        @Param("title") String title, @Param("content") String content);

    int createForumReply(@Param("postId") Long postId, @Param("userId") Long userId, @Param("content") String content);

    Integer forumPostLikeExists(@Param("postId") Long postId, @Param("userId") Long userId);

    int createForumLike(@Param("postId") Long postId, @Param("userId") Long userId);

    int deleteForumLike(@Param("postId") Long postId, @Param("userId") Long userId);

    Integer forumPostFavoriteExists(@Param("postId") Long postId, @Param("userId") Long userId);

    int createForumFavorite(@Param("postId") Long postId, @Param("userId") Long userId);

    int deleteForumFavorite(@Param("postId") Long postId, @Param("userId") Long userId);

    List<Map<String, Object>> myForumPosts(@Param("userId") Long userId);

    List<Map<String, Object>> myForumReplies(@Param("userId") Long userId);

    List<Map<String, Object>> myForumNotifications(@Param("userId") Long userId);
    int markForumNotificationsRead(@Param("userId") Long userId);

    int createReservation(@Param("userId") Long userId, @Param("merchantId") Long merchantId,
                          @Param("reserveTime") String reserveTime, @Param("peopleCount") Integer peopleCount,
                          @Param("remark") String remark);

    List<Map<String, Object>> myReservations(@Param("userId") Long userId);
    int markReservationNotificationsRead(@Param("userId") Long userId);

    int createReview(@Param("userId") Long userId, @Param("merchantId") Long merchantId,
                     @Param("rating") Integer rating, @Param("content") String content);

    List<Map<String, Object>> merchantReviews(@Param("merchantId") Long merchantId);
    List<Map<String, Object>> merchantReservations(@Param("merchantId") Long merchantId);

    Integer merchantFavoriteExists(@Param("userId") Long userId, @Param("merchantId") Long merchantId);

    int createMerchantFavorite(@Param("userId") Long userId, @Param("merchantId") Long merchantId);

    int deleteMerchantFavorite(@Param("userId") Long userId, @Param("merchantId") Long merchantId);

    List<Map<String, Object>> myFavoriteMerchants(@Param("userId") Long userId);

    Integer countMyForumNotifications(@Param("userId") Long userId);

    Integer countMyFavoriteMerchants(@Param("userId") Long userId);

    Integer countMyPendingReservations(@Param("userId") Long userId);

    Integer countUpcomingStudentExams14(@Param("studentId") Long studentId);

    Integer countTodayStudentCourses(@Param("studentId") Long studentId, @Param("weekday") Integer weekday);

    Integer countUpcomingTeacherExams14(@Param("teacherId") Long teacherId);

    Integer countTodayTeacherSchedules(@Param("teacherId") Long teacherId, @Param("weekday") Integer weekday);

    Integer countPendingAdminRegistrations();

    List<Map<String, Object>> adminUsers();

    int insertAdminUser(@Param("username") String username, @Param("fullName") String fullName,
                        @Param("passwordHash") String passwordHash, @Param("roleCode") String roleCode,
                        @Param("department") String department, @Param("merchantId") Long merchantId,
                        @Param("status") String status);

    int updateAdminUser(@Param("id") Long id, @Param("fullName") String fullName,
                        @Param("roleCode") String roleCode, @Param("department") String department, @Param("merchantId") Long merchantId,
                        @Param("status") String status);

    List<Map<String, Object>> adminCourses();

    int insertAdminCourse(@Param("courseNo") String courseNo, @Param("courseName") String courseName,
                          @Param("credit") BigDecimal credit, @Param("teacherId") Long teacherId,
                          @Param("term") String term, @Param("status") String status);

    int updateAdminCourse(@Param("id") Long id, @Param("courseNo") String courseNo, @Param("courseName") String courseName,
                          @Param("credit") BigDecimal credit, @Param("teacherId") Long teacherId,
                          @Param("term") String term, @Param("status") String status);
    int deleteCourseTeachersByCourse(@Param("courseId") Long courseId);
    int insertCourseTeacher(@Param("teacherId") Long teacherId, @Param("courseId") Long courseId, @Param("term") String term);

    List<Map<String, Object>> adminSchedules();
    int updateAdminSchedule(@Param("id") Long id, @Param("classroomId") Long classroomId,
                            @Param("weekday") Integer weekday, @Param("lessonSlot") String lessonSlot,
                            @Param("weekRange") String weekRange, @Param("term") String term);

    List<Map<String, Object>> adminMerchants();

    int insertAdminMerchant(@Param("name") String name, @Param("typeId") Long typeId, @Param("phone") String phone,
                            @Param("address") String address, @Param("businessHours") String businessHours,
                            @Param("status") String status, @Param("sortNo") Integer sortNo);

    int updateAdminMerchant(@Param("id") Long id, @Param("name") String name, @Param("typeId") Long typeId,
                            @Param("phone") String phone, @Param("address") String address,
                            @Param("businessHours") String businessHours, @Param("status") String status,
                            @Param("sortNo") Integer sortNo);

    List<Map<String, Object>> adminForumPosts();

    int updateForumPostStatus(@Param("id") Long id, @Param("status") String status);

    List<Map<String, Object>> pendingAdminRegistrations();

    int updateUserStatus(@Param("id") Long id, @Param("status") String status);
}
