import { useState } from 'react'
import { bookingService } from '../../services/bookingService'
import { useAuth } from '../../contexts/AuthContext'
import toast from 'react-hot-toast'

const CreateBookingForm = ({ onSubmit, onCancel }) => {
  const { user } = useAuth()
  const [formData, setFormData] = useState({
    tableNumber: '',
    timeSlot: '',
    peopleCount: 1,
  })
  const [loading, setLoading] = useState(false)

  const getMinDateTime = () => {
    const now = new Date()
    now.setMinutes(now.getMinutes() - now.getTimezoneOffset())
    return now.toISOString().slice(0, 16)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    
    if (!formData.tableNumber || !formData.timeSlot || !formData.peopleCount) {
      toast.error('Please fill all required fields')
      return
    }

    const selectedTime = new Date(formData.timeSlot)
    const now = new Date()
    if (selectedTime <= now) {
      toast.error('Please select a future time slot')
      return
    }

    setLoading(true)
    
    try {
      const bookingData = {
        tableNumber: formData.tableNumber,
        timeSlot: formData.timeSlot,
        peopleCount: parseInt(formData.peopleCount),
        userId: user.id
      }

      await bookingService.createBooking(bookingData)
      toast.success('Booking created successfully!')
      onSubmit && onSubmit()
      
      setFormData({
        tableNumber: '',
        timeSlot: '',
        peopleCount: 1,
      })
    } catch (error) {
      console.error('Error creating booking:', error)
      toast.error(error.response?.data?.message || 'Failed to create booking')
    } finally {
      setLoading(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-6">
      <div>
        <label className="block text-sm font-medium text-gray-700 mb-2">
          Select Table
        </label>
        <div className="grid grid-cols-3 gap-2">
          {['T1', 'T2', 'T3', 'T4', 'T5', 'T6'].map((table) => (
            <button
              key={table}
              type="button"
              onClick={() => setFormData({ ...formData, tableNumber: table })}
              className={`p-3 rounded-lg border-2 transition-colors ${
                formData.tableNumber === table
                  ? 'border-blue-500 bg-blue-50 text-blue-700'
                  : 'border-gray-200 hover:border-gray-300'
              }`}
            >
              <div className="text-center">
                <div className="font-semibold">{table}</div>
                <div className="text-xs text-gray-500">Table</div>
              </div>
            </button>
          ))}
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div>
          <label className="block text-sm font-medium text-gray-700">
            Date & Time
          </label>
          <input
            type="datetime-local"
            required
            min={getMinDateTime()}
            value={formData.timeSlot}
            onChange={(e) => setFormData({ ...formData, timeSlot: e.target.value })}
            className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700">
            Number of People
          </label>
          <input
            type="number"
            required
            min="1"
            max="10"
            value={formData.peopleCount}
            onChange={(e) => setFormData({ ...formData, peopleCount: e.target.value })}
            className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500"
          />
        </div>
      </div>

      <div className="flex justify-end space-x-3 pt-4 border-t">
        <button
          type="button"
          onClick={onCancel}
          className="px-4 py-2 border border-gray-300 rounded-md shadow-sm text-sm font-medium text-gray-700 bg-white hover:bg-gray-50"
        >
          Cancel
        </button>
        <button
          type="submit"
          disabled={loading || !formData.tableNumber || !formData.timeSlot}
          className="px-4 py-2 border border-transparent rounded-md shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400"
        >
          {loading ? 'Creating...' : 'Create Booking'}
        </button>
      </div>
    </form>
  )
}

export default CreateBookingForm