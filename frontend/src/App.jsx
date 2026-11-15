import { Navigate, Route, Routes } from 'react-router-dom'
import Layout from './components/Layout'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Students from './pages/Students'
import Faculty from './pages/Faculty'
import Courses from './pages/Courses'
import Resources from './pages/Resources'
import Activities from './pages/Activities'
import Bookings from './pages/Bookings'
import AdminDashboard from './pages/AdminDashboard'
import ResourceRequests from './pages/ResourceRequests'
import ApprovalPending from './pages/ApprovalPending'
import { useAuth } from './context/AuthContext'

function AdminOnly({ children }) {
 const { user } = useAuth()
 return user?.role === 'ADMIN' ? children : <Navigate to="/resources" replace />
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/admin/login" element={<Login admin />} />
      <Route path="/approval" element={<ApprovalPending />} />
      <Route element={<Layout />}>
        <Route path="/admin" element={<AdminOnly><AdminDashboard /></AdminOnly>} />
        <Route path="/dashboard" element={<AdminOnly><Dashboard /></AdminOnly>} />
        <Route path="/students" element={<AdminOnly><Students /></AdminOnly>} />
        <Route path="/faculty" element={<AdminOnly><Faculty /></AdminOnly>} />
        <Route path="/courses" element={<AdminOnly><Courses /></AdminOnly>} />
        <Route path="/resources" element={<Resources />} />
        <Route path="/activities" element={<AdminOnly><Activities /></AdminOnly>} />
        <Route path="/bookings" element={<AdminOnly><Bookings /></AdminOnly>} />
        <Route path="/requests" element={<ResourceRequests />} />
      </Route>
      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  )
}
