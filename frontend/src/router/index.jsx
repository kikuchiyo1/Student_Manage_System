import { createBrowserRouter, Navigate } from 'react-router-dom'
import Login from '../pages/Login'
import MainLayout from '../layouts/MainLayout'

// 学生端页面
import StudentDashboard from '../pages/student/Dashboard'
import StudentCourses from '../pages/student/Courses'
import StudentSelections from '../pages/student/Selections'
import StudentScores from '../pages/student/Scores'
import AiRecommend from '../pages/student/AiRecommend'
import AiWarning from '../pages/student/AiWarning'
import AiEvaluate from '../pages/student/AiEvaluate'

// 教师端页面
import TeacherDashboard from '../pages/teacher/Dashboard'
import TeacherCourses from '../pages/teacher/Courses'
import TeacherRoster from '../pages/teacher/Roster'
import TeacherScoreInput from '../pages/teacher/ScoreInput'
import TeacherScores from '../pages/teacher/Scores'
import TeacherAiAnalysis from '../pages/teacher/AiAnalysis'
import TeacherAiWeakness from '../pages/teacher/AiWeakness'
import TeacherAiScoreCheck from '../pages/teacher/AiScoreCheck'

// 管理员端页面
import AdminDashboard from '../pages/admin/Dashboard'
import AdminStudents from '../pages/admin/Students'
import AdminTeachers from '../pages/admin/Teachers'
import AdminCourses from '../pages/admin/Courses'
import AdminClasses from '../pages/admin/Classes'
import AdminUsers from '../pages/admin/Users'
import AdminStatistics from '../pages/admin/Statistics'
import AdminAiStatistics from '../pages/admin/AiStatistics'
import AdminAiAnomaly from '../pages/admin/AiAnomaly'
import AdminAiPermission from '../pages/admin/AiPermission'
import AdminLogs from '../pages/admin/Logs'

const routes = [
  { path: '/login', element: <Login /> },

  // 管理员路由
  {
    path: '/admin',
    element: <MainLayout role="ADMIN" />,
    children: [
      { index: true, element: <Navigate to="/admin/dashboard" replace /> },
      { path: 'dashboard', element: <AdminDashboard /> },
      { path: 'students', element: <AdminStudents /> },
      { path: 'teachers', element: <AdminTeachers /> },
      { path: 'courses', element: <AdminCourses /> },
      { path: 'classes', element: <AdminClasses /> },
      { path: 'users', element: <AdminUsers /> },
      { path: 'statistics', element: <AdminStatistics /> },
      { path: 'ai-statistics', element: <AdminAiStatistics /> },
      { path: 'ai-anomaly', element: <AdminAiAnomaly /> },
      { path: 'ai-permission', element: <AdminAiPermission /> },
      { path: 'logs', element: <AdminLogs /> }
    ]
  },

  // 教师路由
  {
    path: '/teacher',
    element: <MainLayout role="TEACHER" />,
    children: [
      { index: true, element: <Navigate to="/teacher/dashboard" replace /> },
      { path: 'dashboard', element: <TeacherDashboard /> },
      { path: 'courses', element: <TeacherCourses /> },
      { path: 'roster', element: <TeacherRoster /> },
      { path: 'score', element: <TeacherScoreInput /> },
      { path: 'scores', element: <TeacherScores /> },
      { path: 'ai-analysis', element: <TeacherAiAnalysis /> },
      { path: 'ai-weakness', element: <TeacherAiWeakness /> },
      { path: 'ai-score-check', element: <TeacherAiScoreCheck /> }
    ]
  },

  // 学生路由
  {
    path: '/student',
    element: <MainLayout role="STUDENT" />,
    children: [
      { index: true, element: <Navigate to="/student/dashboard" replace /> },
      { path: 'dashboard', element: <StudentDashboard /> },
      { path: 'courses', element: <StudentCourses /> },
      { path: 'selections', element: <StudentSelections /> },
      { path: 'scores', element: <StudentScores /> },
      { path: 'ai-recommend', element: <AiRecommend /> },
      { path: 'ai-warning', element: <AiWarning /> },
      { path: 'ai-evaluate', element: <AiEvaluate /> }
    ]
  },

  { path: '/', element: <Navigate to="/login" replace /> },
  { path: '*', element: <Navigate to="/login" replace /> }
]

export default createBrowserRouter(routes)
