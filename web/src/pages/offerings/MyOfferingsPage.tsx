
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  CalendarDays,
  Clock,
  MapPin,
  Users,
  Languages,
  Plus,
  ArrowLeft,
  Pencil,
} from 'lucide-react'

import { getMyOfferings } from '../../api/offeringApi'
import type { Offering } from '../../types/offering'

function MyOfferingsPage() {
  const navigate = useNavigate()

  const [offerings, setOfferings] = useState<Offering[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const fetchOfferings = async () => {
      try {
        const data = await getMyOfferings()
        setOfferings(data)
      } catch {
        setError('Unable to load your offerings. Please try again.')
      } finally {
        setLoading(false)
      }
    }

    fetchOfferings()
  }, [])

  return (
    <main className="offerings-page">
      {/* Page Heading */}
      <section className="offerings-heading">
        <div>
          <p className="eyebrow">YOUR WORKSPACE</p>
          <h1>My Wellness Offerings</h1>
          <p>
            Manage your published wellness classes and
            community programs.
          </p>
        </div>

        <button
          onClick={() =>
            navigate('/dashboard/offerings/create')
          }
        >
          <Plus size={18} />
          Create Offering
        </button>
      </section>

      {/* Offering Statistics */}
      <section className="offerings-summary">
        <div>
          <span>Total Offerings</span>
          <strong>{offerings.length}</strong>
        </div>

        <div>
          <span>Active Offerings</span>
          <strong>
            {offerings.filter((item) => item.active).length}
          </strong>
        </div>
      </section>

      {/* Loading */}
      {loading && (
        <p className="offerings-message">
          Loading your offerings...
        </p>
      )}

      {/* Error */}
      {error && (
        <p className="offerings-error" role="alert">
          {error}
        </p>
      )}

      {/* Empty State */}
      {!loading && !error && offerings.length === 0 && (
        <div className="offerings-empty">
          <CalendarDays size={42} />
          <h2>No offerings yet</h2>
          <p>
            Publish your first wellness class to get started.
          </p>

          <button
            onClick={() =>
              navigate('/dashboard/offerings/create')
            }
          >
            Create Your First Offering
          </button>
        </div>
      )}

      {/* Offering Cards */}
      {!loading && !error && offerings.length > 0 && (
        <section className="offerings-grid">
          {offerings.map((offering) => (
            <article
              className="offering-card"
              key={offering.id}
            >
              <div className="offering-card-header">
                <div className="offering-class-icon">
                  <CalendarDays size={23} />
                </div>

                <span
                  className={`status-badge ${
                    offering.active
                      ? 'status-active'
                      : 'status-inactive'
                  }`}
                >
                  {offering.active ? 'Active' : 'Inactive'}
                </span>
              </div>

              <h2>{offering.classType}</h2>

              <div className="offering-details">
                <div>
                  <CalendarDays size={17} />
                  <span>{offering.days.join(', ')}</span>
                </div>

                <div>
                  <Clock size={17} />
                  <span>{offering.timeWindows.join(', ')}</span>
                </div>

                <div>
                  <MapPin size={17} />
                  <span>
                    {offering.communityArea || 'Location not specified'}
                    {offering.zip ? ` · ${offering.zip}` : ''}
                  </span>
                </div>

                <div>
                  <Languages size={17} />
                  <span>
                    {offering.language || 'Language not specified'}
                  </span>
                </div>

                <div>
                  <Users size={17} />
                  <span>
                    {offering.capacity ?? 'Not specified'} participants
                  </span>
                </div>
              </div>

              <div className="offering-card-footer">
                <div>
                  <span>Price range</span>
                  <strong>
                    {offering.priceBand || 'Not specified'}
                  </strong>
                </div>
              </div>

              {/* Card Actions */}
              <div className="offering-actions">
                <button
                  className="edit-offering-button"
                  onClick={() =>
                    navigate(
                      `/dashboard/offerings/${offering.id}/edit`
                    )
                  }
                >
                  <Pencil size={16} />
                  Edit Offering
                </button>
              </div>
            </article>
          ))}
        </section>
      )}

      {/* Back to Dashboard */}
      <button
        className="back-dashboard-button"
        onClick={() => navigate('/dashboard')}
      >
        <ArrowLeft size={17} />
        Back to Dashboard
      </button>
    </main>
  )
}

export default MyOfferingsPage
