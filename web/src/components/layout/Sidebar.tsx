
import { NavLink, useNavigate } from 'react-router-dom'
import {
  LayoutDashboard,
  CalendarDays,
  PlusCircle,
  Leaf,
  LogOut,
} from 'lucide-react'

import { useAuth } from '../../context/AuthContext'

function Sidebar() {
  const navigate = useNavigate()
  const { instructor, logout } = useAuth()

  const handleLogout = () => {
    logout()
    navigate('/login', { replace: true })
  }

  const navLinkClass = ({ isActive }: { isActive: boolean }) =>
    `sidebar-link ${isActive ? 'active' : ''}`

  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <div className="brand-icon">
          <Leaf size={25} />
        </div>

        <div>
          <h2>BarrioPulse</h2>
          <span>Community Wellness</span>
        </div>
      </div>

      <div className="sidebar-section">
        <p className="sidebar-label">WORKSPACE</p>

        <nav className="sidebar-nav">
          <NavLink
            to="/dashboard"
            end
            className={navLinkClass}
          >
            <LayoutDashboard size={19} />
            <span>Dashboard</span>
          </NavLink>

          <NavLink
            to="/dashboard/offerings"
            end
            className={navLinkClass}
          >
            <CalendarDays size={19} />
            <span>My Offerings</span>
          </NavLink>

          <NavLink
            to="/dashboard/offerings/create"
            className={navLinkClass}
          >
            <PlusCircle size={19} />
            <span>Create Offering</span>
          </NavLink>
        </nav>
      </div>

      <div className="sidebar-bottom">
        <div className="sidebar-profile">
          <div className="profile-avatar">
            {instructor?.firstName?.charAt(0).toUpperCase()}
          </div>

          <div className="profile-info">
            <strong>
              {instructor?.firstName} {instructor?.lastName}
            </strong>
            <span>Instructor</span>
          </div>
        </div>

        <button
          className="sidebar-logout"
          onClick={handleLogout}
        >
          <LogOut size={18} />
          <span>Logout</span>
        </button>
      </div>
    </aside>
  )
}

export default Sidebar
