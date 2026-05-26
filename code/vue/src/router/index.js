import {createRouter, createWebHistory} from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', component: () => import('@/views/Home.vue') },
    {
      path: '/admin',
      component: () => import('@/views/Admin.vue'),
      redirect: '/admin/home',
      children: [
        { path: 'home', component: () => import('@/views/admin/Home.vue')},
        { path: 'student', component: () => import('@/views/admin/Student.vue')},
        { path: 'coach', component: () => import('@/views/admin/Coach.vue')},
        { path: 'coachStudent', component: () => import('@/views/admin/CoachStudent.vue')},
        { path: 'appointmentManage', component: () => import('@/views/admin/AppointmentManage.vue')},
        { path: 'courseArrange', component: () => import('@/views/admin/CourseArrange.vue')},
        { path: 'exam', component: () => import('@/views/admin/Exam.vue')},
        { path: 'examSession', component: () => import('@/views/admin/ExamSession.vue')},
        { path: 'examBooking', component: () => import('@/views/admin/ExamBooking.vue')},
        { path: 'feedback', component: () => import('@/views/admin/Feedback.vue')},
        { path: 'leaveApproval', component: () => import('@/views/admin/LeaveApproval.vue')},
        { path: 'schoolInfo', component: () => import('@/views/admin/SchoolInfo.vue')},
        { path: 'adminInfo', component: () => import('@/views/admin/AdminInfo.vue')},
      ]
    },
    {
      path: '/coach',
      component: () => import('@/views/Coach.vue'),
      redirect: '/coach/home',
      children: [
        { path: 'home', component: () => import('@/views/coach/Home.vue')},
        { path: 'myStudent', component: () => import('@/views/coach/MyStudent.vue')},
        { path: 'appointment', component: () => import('@/views/coach/AppointmentManage.vue')},
        { path: 'courseManage', component: () => import('@/views/coach/CourseManage.vue')},
        { path: 'attendance', component: () => import('@/views/coach/Attendance.vue')},
        { path: 'leaveRequest', component: () => import('@/views/coach/LeaveRequest.vue')},
        { path: 'vehicleHandover', component: () => import('@/views/coach/VehicleHandover.vue')},
        { path: 'profile', component: () => import('@/views/coach/Profile.vue')},
      ]
    },
    {
      path: '/student',
      component: () => import('@/views/Student.vue'),
      redirect: '/student/home',
      children: [
        { path: 'home', component: () => import('@/views/student/Home.vue')},
        { path: 'coachList', component: () => import('@/views/student/CoachList.vue')},
        { path: 'myAppointment', component: () => import('@/views/student/MyAppointment.vue')},
        { path: 'courseList', component: () => import('@/views/student/CourseList.vue')},
        { path: 'myExam', component: () => import('@/views/student/MyExam.vue')},
        { path: 'examBooking', component: () => import('@/views/student/ExamBooking.vue')},
        { path: 'myFeedback', component: () => import('@/views/student/MyFeedback.vue')},
        { path: 'profile', component: () => import('@/views/student/Profile.vue')},
      ]
    },
    { path: '/login', component: () => import('@/views/Login.vue') }
  ]
})

export default router
