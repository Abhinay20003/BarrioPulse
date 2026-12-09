
import { useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'

import { createOffering } from '../../api/offeringApi'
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

function CreateOfferingPage() {
  const navigate = useNavigate()

  const [classType, setClassType] = useState('')
  const [days, setDays] = useState<string[]>([])
  const [timeWindows, setTimeWindows] = useState<string[]>([])
  const [priceBand, setPriceBand] = useState('')
  const [language, setLanguage] = useState('')
  const [communityArea, setCommunityArea] = useState('')
  const [zip, setZip] = useState('')
  const [capacity, setCapacity] = useState('')

  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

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
    setSuccess('')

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

    setLoading(true)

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

      await createOffering(offeringData)

      setSuccess('Your wellness offering was created successfully!')

      setClassType('')
      setDays([])
      setTimeWindows([])
      setPriceBand('')
      setLanguage('')
      setCommunityArea('')
      setZip('')
      setCapacity('')
    } catch (err: unknown) {
      const message =
        typeof err === 'object' &&
        err !== null &&
        'response' in err
          ? (
              err as {
                response?: {
                  data?: { message?: string }
                }
              }
            ).response?.data?.message
          : undefined

      setError(
        message || 'Unable to create offering. Please try again.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <main>
      <h1>Create Wellness Offering</h1>
      <p>Publish a new wellness class on BarrioPulse.</p>

      <form onSubmit={handleSubmit}>
        <div>
          <label htmlFor="classType">Class Type *</label>
          <input
            id="classType"
            type="text"
            value={classType}
            onChange={(event) => setClassType(event.target.value)}
            placeholder="Example: Yoga, Zumba, Meditation"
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
            placeholder="Example: English, Spanish"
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
            placeholder="Enter your neighborhood"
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
            placeholder="Example: 78401"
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
            placeholder="Maximum participants"
          />
        </div>

        {error && <p role="alert">{error}</p>}
        {success && <p role="status">{success}</p>}

        <button type="submit" disabled={loading}>
          {loading ? 'Creating...' : 'Create Offering'}
        </button>

        <button
          type="button"
          onClick={() => navigate('/dashboard')}
          disabled={loading}
        >
          Cancel
        </button>
      </form>
    </main>
  )
}

export default CreateOfferingPage
