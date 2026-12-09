
import { Outlet } from 'react-router-dom'

import Sidebar from './Sidebar'
import Header from './Header'

function AppLayout() {
  return (
    <div className="app-layout">
      <Sidebar />

      <div className="app-main">
        <Header />

        <div className="app-content">
          <Outlet />
        </div>
      </div>
    </div>
  )
}

export default AppLayout
