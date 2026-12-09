
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  CalendarDays,
  PlusCircle,
  Activity,
  ArrowRight,
} from 'lucide-react'

import { useAuth } from '../../context/AuthContext'
import { getMyOfferings } from '../../api/offeringApi'
import type { Offering } from '../../types/offering'

function DashboardPage() {
  const navigate = useNavigate()
  const { instructor } = useAuth()

  const [offerings, setOfferings] = useState<Offering[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const fetchOfferings = async () => {
      try {
        const data = await getMyOfferings()
        setOfferings(data)
      } catch (error) {
        console.error('Failed to fetch offerings:', error)
      } finally {
        setLoading(false)
      }
    }

    fetchOfferings()
  }, [])

  const totalOfferings = offerings.length

  const activeOfferings = offerings.filter(
    (offering) => offering.active
  ).length

  return (
    <main className="dashboard-page">

      <section className="dashboard-welcome">
        <div>
          <p className="eyebrow">INSTRUCTOR WORKSPACE</p>
          <h1>Welcome back, {instructor?.firstName}!</h1>
          <p>
            Manage your wellness classes and grow your
            community with BarrioPulse.
          </p>
        </div>

        <button
          onClick={() =>
            navigate('/dashboard/offerings/create')
          }
        >
          <PlusCircle size={18} />
          Create Offering
        </button>
      </section>

      <section className="dashboard-stats">

        <div className="stat-card">
          <div className="stat-icon">
            <CalendarDays size={22} />
          </div>
          <div>
            <p>Total Offerings</p>
            <h2>{loading ? '...' : totalOfferings}</h2>
            <span>Your published classes</span>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon">
            <Activity size={22} />
          </div>
          <div>
            <p>Active Classes</p>
            <h2>{loading ? '...' : activeOfferings}</h2>
            <span>Currently available classes</span>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon">
            <PlusCircle size={22} />
          </div>
          <div>
            <p>Account Status</p>
            <h2>{instructor?.active ? 'Active' : 'Inactive'}</h2>
            <span>Instructor account</span>
          </div>
        </div>

      </section>

      <section className="dashboard-actions">
        <div className="section-heading">
          <div>
            <h2>Quick Actions</h2>
            <p>Manage your wellness offerings</p>
          </div>
        </div>

        <div className="action-grid">
          <button
            className="action-card"
            onClick={() =>
              navigate('/dashboard/offerings/create')
            }
          >
            <PlusCircle size={25} />
            <div>
              <strong>Create a new offering</strong>
              <span>Publish a wellness class</span>
            </div>
            <ArrowRight size={18} />
          </button>

          <button
            className="action-card"
            onClick={() =>
              navigate('/dashboard/offerings')
            }
          >
            <CalendarDays size={25} />
            <div>
              <strong>Manage my offerings</strong>
              <span>View your published classes</span>
            </div>
            <ArrowRight size={18} />
          </button>
        </div>
      </section>

      <section className="dashboard-profile">
        <h2>Instructor Profile</h2>

        <div className="profile-details">
          <div>
            <span>Name</span>
            <strong>
              {instructor?.firstName} {instructor?.lastName}
            </strong>
          </div>

          <div>
            <span>Email Address</span>
            <strong>{instructor?.email}</strong>
          </div>

          <div>
            <span>Organization</span>
            <strong>
              {instructor?.organizationName || 'ChiEAC'}
            </strong>
          </div>
        </div>
      </section>

    </main>
  )
}

export default DashboardPage
