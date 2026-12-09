
import { Bell, Search } from 'lucide-react'
import { useAuth } from '../../context/AuthContext'

function Header() {
  const { instructor } = useAuth()

  return (
    <header className="app-header">
      <div className="header-search">
        <Search size={18} />
        <input
          type="search"
          placeholder="Search your workspace..."
          aria-label="Search workspace"
        />
      </div>

      <div className="header-actions">
        <button
          type="button"
          className="notification-button"
          aria-label="Notifications"
        >
          <Bell size={19} />
        </button>

        <div className="header-user">
          <div className="header-avatar">
            {instructor?.firstName?.charAt(0).toUpperCase()}
          </div>

          <div className="header-user-info">
            <strong>
              {instructor?.firstName} {instructor?.lastName}
            </strong>
            <span>Instructor</span>
          </div>
        </div>
      </div>
    </header>
  )
}

export default Header
