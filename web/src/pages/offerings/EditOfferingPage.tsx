
import { useEffect, useState, type FormEvent } from 'react'
import { useNavigate, useParams } from 'react-router-dom'

import {
  getOfferingById,
  updateOffering,
} from '../../api/offeringApi'

import type { OfferingRequest } from '../../types/offering'

const availableDays = [
  'Monday',
  'Tuesday',
  'Wednesday',
  'Thursday',
  'Friday',
  'Saturday',
  'Sunday',
]

const availableTimeWindows = [
  'Morning',
  'Afternoon',
  'Evening',
]

function EditOfferingPage() {
  const navigate = useNavigate()
  const { id } = useParams<{ id: string }>()

  const [classType, setClassType] = useState('')
  const [days, setDays] = useState<string[]>([])
  const [timeWindows, setTimeWindows] = useState<string[]>([])
  const [priceBand, setPriceBand] = useState('')
  const [language, setLanguage] = useState('')
  const [communityArea, setCommunityArea] = useState('')
  const [zip, setZip] = useState('')
  const [capacity, setCapacity] = useState('')

  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  // Load the existing offering
  useEffect(() => {
    const fetchOffering = async () => {
      if (!id) {
        setError('Invalid offering ID.')
        setLoading(false)
        return
      }

      try {
        const offering = await getOfferingById(id)

        setClassType(offering.classType)
        setDays(offering.days || [])
        setTimeWindows(offering.timeWindows || [])
        setPriceBand(offering.priceBand || '')
        setLanguage(offering.language || '')
        setCommunityArea(offering.communityArea || '')
        setZip(offering.zip || '')
        setCapacity(
          offering.capacity != null
            ? String(offering.capacity)
            : ''
        )
      } catch {
        setError('Unable to load this offering.')
      } finally {
        setLoading(false)
      }
    }

    fetchOffering()
  }, [id])

  const toggleSelection = (
    value: string,
    selectedValues: string[],
    setSelectedValues: (values: string[]) => void
  ) => {
    if (selectedValues.includes(value)) {
      setSelectedValues(
        selectedValues.filter((item) => item !== value)
      )
    } else {
      setSelectedValues([...selectedValues, value])
    }
  }

  const handleSubmit = async (
    event: FormEvent<HTMLFormElement>
  ) => {
    event.preventDefault()

    setError('')

    if (!id) {
      setError('Invalid offering ID.')
      return
    }

    if (days.length === 0) {
      setError('Please select at least one available day.')
      return
    }

    if (timeWindows.length === 0) {
      setError('Please select at least one time window.')
      return
    }

    if (zip.trim() && !/^\d{5}$/.test(zip.trim())) {
      setError('ZIP code must contain exactly 5 digits.')
      return
    }

    if (
      capacity &&
      (!Number.isInteger(Number(capacity)) ||
        Number(capacity) < 1 ||
        Number(capacity) > 10000)
    ) {
      setError('Capacity must be between 1 and 10000.')
      return
    }

    setSaving(true)

    try {
      const offeringData: OfferingRequest = {
        classType: classType.trim(),
        days,
        timeWindows,
        ...(priceBand && { priceBand }),
        ...(language.trim() && { language: language.trim() }),
        ...(communityArea.trim() && {
          communityArea: communityArea.trim(),
        }),
        ...(zip.trim() && { zip: zip.trim() }),
        ...(capacity && { capacity: Number(capacity) }),
      }

      await updateOffering(id, offeringData)

      navigate('/dashboard/offerings', {
        state: {
          success: 'Offering updated successfully!',
        },
      })
    } catch {
      setError('Unable to update offering. Please try again.')
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return (
      <main className="offerings-page">
        <p>Loading offering details...</p>
      </main>
    )
  }

  if (error && !classType) {
    return (
      <main className="offerings-page">
        <h1>Edit Offering</h1>
        <p role="alert">{error}</p>
        <button
          onClick={() => navigate('/dashboard/offerings')}
        >
          Back to My Offerings
        </button>
      </main>
    )
  }

  return (
    <main className="offerings-page">
      <section className="offerings-heading">
        <div>
          <p className="eyebrow">OFFERING MANAGEMENT</p>
          <h1>Edit Wellness Offering</h1>
          <p>Update your wellness class information.</p>
        </div>
      </section>

      <form onSubmit={handleSubmit}>
        <div>
          <label htmlFor="classType">Class Type *</label>
          <input
            id="classType"
            type="text"
            value={classType}
            onChange={(event) => setClassType(event.target.value)}
            maxLength={100}
            required
          />
        </div>

        <fieldset>
          <legend>Available Days *</legend>

          {availableDays.map((day) => (
            <label key={day}>
              <input
                type="checkbox"
                checked={days.includes(day)}
                onChange={() =>
                  toggleSelection(day, days, setDays)
                }
              />
              {day}
            </label>
          ))}
        </fieldset>

        <fieldset>
          <legend>Available Time Windows *</legend>

          {availableTimeWindows.map((time) => (
            <label key={time}>
              <input
                type="checkbox"
                checked={timeWindows.includes(time)}
                onChange={() =>
                  toggleSelection(
                    time,
                    timeWindows,
                    setTimeWindows
                  )
                }
              />
              {time}
            </label>
          ))}
        </fieldset>

        <div>
          <label htmlFor="priceBand">Price Range</label>
          <select
            id="priceBand"
            value={priceBand}
            onChange={(event) => setPriceBand(event.target.value)}
          >
            <option value="">Select price range</option>
            <option value="FREE">Free</option>
            <option value="LOW">Low Cost</option>
            <option value="MEDIUM">Moderate</option>
            <option value="HIGH">Premium</option>
          </select>
        </div>

        <div>
          <label htmlFor="language">Language</label>
          <input
            id="language"
            type="text"
            value={language}
            onChange={(event) => setLanguage(event.target.value)}
            maxLength={20}
          />
        </div>

        <div>
          <label htmlFor="communityArea">Community Area</label>
          <input
            id="communityArea"
            type="text"
            value={communityArea}
            onChange={(event) =>
              setCommunityArea(event.target.value)
            }
            maxLength={100}
          />
        </div>

        <div>
          <label htmlFor="zip">ZIP Code</label>
          <input
            id="zip"
            type="text"
            inputMode="numeric"
            value={zip}
            onChange={(event) => setZip(event.target.value)}
            maxLength={5}
          />
        </div>

        <div>
          <label htmlFor="capacity">Class Capacity</label>
          <input
            id="capacity"
            type="number"
            min="1"
            max="10000"
            value={capacity}
            onChange={(event) => setCapacity(event.target.value)}
          />
        </div>

        {error && <p role="alert">{error}</p>}

        <button type="submit" disabled={saving}>
          {saving ? 'Saving Changes...' : 'Save Changes'}
        </button>

        <button
          type="button"
          onClick={() => navigate('/dashboard/offerings')}
          disabled={saving}
        >
          Cancel
        </button>
      </form>
    </main>
  )
}

export default EditOfferingPage
