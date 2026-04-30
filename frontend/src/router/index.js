import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import LoginView from '../views/common/LoginView.vue'
import RegisterView from '../views/common/RegisterView.vue'
import PublicHome from '../views/common/PublicHome.vue'
import PublicForum from '../views/common/PublicForum.vue'
import PublicMerchants from '../views/common/PublicMerchants.vue'
import StudentLayout from '../layouts/StudentLayout.vue'
import TeacherLayout from '../layouts/TeacherLayout.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import MerchantLayout from '../layouts/MerchantLayout.vue'
import StudentHome from '../views/student/StudentHome.vue'
import StudentGrades from '../views/student/StudentGrades.vue'
import StudentExams from '../views/student/StudentExams.vue'
import StudentSchedules from '../views/student/StudentSchedules.vue'
import StudentClassrooms from '../views/student/StudentClassrooms.vue'
import StudentForum from '../views/student/StudentForum.vue'
import StudentMerchants from '../views/student/StudentMerchants.vue'
import TeacherHome from '../views/teacher/TeacherHome.vue'
import TeacherSchedules from '../views/teacher/TeacherSchedules.vue'
import TeacherGrades from '../views/teacher/TeacherGrades.vue'
import TeacherExams from '../views/teacher/TeacherExams.vue'
import TeacherForum from '../views/teacher/TeacherForum.vue'
import TeacherMerchants from '../views/teacher/TeacherMerchants.vue'
import AdminHome from '../views/admin/AdminHome.vue'
import AdminUsers from '../views/admin/AdminUsers.vue'
import AdminCourses from '../views/admin/AdminCourses.vue'
import AdminSchedules from '../views/admin/AdminSchedules.vue'
import AdminMerchants from '../views/admin/AdminMerchants.vue'
import AdminForumPosts from '../views/admin/AdminForumPosts.vue'
import MerchantHome from '../views/merchant/MerchantHome.vue'

const roleHomePath = (role) => {
  if (role === 'merchant') return '/merchant-center'
  return `/${role || 'student'}`
}

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home-public', component: PublicHome, meta: { public: true } },
    { path: '/forum', name: 'forum-public', component: PublicForum, meta: { public: true } },
    { path: '/merchant', name: 'merchant-public', component: PublicMerchants, meta: { public: true } },
    { path: '/login', name: 'login', component: LoginView, meta: { public: true } },
    { path: '/register', name: 'register', component: RegisterView, meta: { public: true } },
    {
      path: '/student',
      component: StudentLayout,
      meta: { role: 'student' },
      children: [
        { path: '', component: StudentHome },
        { path: 'forum', component: StudentForum },
        { path: 'merchants', component: StudentMerchants },
        { path: 'grades', component: StudentGrades },
        { path: 'exams', component: StudentExams },
        { path: 'schedules', component: StudentSchedules },
        { path: 'classrooms', component: StudentClassrooms },
      ],
    },
    {
      path: '/teacher',
      component: TeacherLayout,
      meta: { role: 'teacher' },
      children: [
        { path: '', component: TeacherHome },
        { path: 'forum', component: TeacherForum },
        { path: 'merchants', component: TeacherMerchants },
        { path: 'schedules', component: TeacherSchedules },
        { path: 'grades', component: TeacherGrades },
        { path: 'exams', component: TeacherExams },
      ],
    },
    {
      path: '/admin',
      component: AdminLayout,
      meta: { role: 'admin' },
      children: [
        { path: '', component: AdminHome },
        { path: 'users', component: AdminUsers },
        { path: 'courses', component: AdminCourses },
        { path: 'schedules', component: AdminSchedules },
        { path: 'merchants', component: AdminMerchants },
        { path: 'forum-posts', component: AdminForumPosts },
      ],
    },
    {
      path: '/merchant-center',
      component: MerchantLayout,
      meta: { role: 'merchant' },
      children: [{ path: '', component: MerchantHome }],
    },
  ],
})

router.beforeEach(async (to, _from, next) => {
  const store = useAuthStore()

  if (to.matched.some((r) => r.meta?.public)) {
    if ((to.path === '/login' || to.path === '/register') && store.isAuthed && store.role) {
      next(roleHomePath(store.role))
      return
    }
    next()
    return
  }

  if (!store.isAuthed) {
    next('/login')
    return
  }

  if (!store.user) {
    try {
      await store.fetchProfile()
    } catch (e) {
      store.logout()
      next('/login')
      return
    }
  }

  const expectedRole = to.matched.find((r) => r.meta?.role)?.meta?.role
  if (expectedRole && expectedRole !== store.role) {
    next(roleHomePath(store.role))
    return
  }

  next()
})

export default router
