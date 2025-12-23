import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { ArrowLeft, Calendar } from 'lucide-react'
import { bookingService } from '../../services/bookingService'
import { useAuth } from '../../contexts/AuthContext'
import CreateBookingForm from '../../components/CreateBookingFormSimple'
import Navbar from '../../components/Navbar'
import toast from 'react-hot-toast'

export const BookTable = () => {
  const { user, isAuthenticated } = useAuth()
  const navigate = useNavigate()

  useEffect(() => {
    // Redirect to login if not authenticated
    if (!isAuthenticated) {
      toast.error('Please login to book a table')
      navigate('/login')
      return
    }
  }, [isAuthenticated, navigate])

  const handleBookingSubmit = async (bookingData) => {
    try {
      // Convert the booking data to match backend API format
      const bookingDate = new Date(bookingData.bookingDate)

      // Map time slot to actual time
      let hours = 0
      switch (bookingData.bookingTimeSlot) {
        case 'MORNING':
          hours = 10 // 10 AM
          break
        case 'AFTERNOON':
          hours = 14 // 2 PM
          break
        case 'EVENING':
          hours = 19 // 7 PM
          break
        default:
          hours = 12
      }

      bookingDate.setHours(hours, 0, 0, 0)

      const apiBookingData = {
        tableNumber: bookingData.tableNumber,
        peopleCount: bookingData.numberOfGuests,
        timeSlot: bookingDate.toISOString(),
        specialRequests: bookingData.specialRequests || '',
        customerName: bookingData.customerName,
        customerEmail: bookingData.customerEmail,
        customerPhone: bookingData.customerPhone
      }

      await bookingService.createBooking(apiBookingData)

      toast.success('Table booked successfully!')
      navigate('/dashboard/customer/bookings')
    } catch (error) {
      console.error('Booking error:', error)
      toast.error(error.response?.data?.message || 'Failed to book table. Please try again.')
    }
  }

  const handleCancel = () => {
    navigate(-1)
  }

  if (!isAuthenticated || !user) {
    return (
      <div className="flex items-center justify-center min-h-screen bg-gray-50">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-coffee-caramel"></div>
      </div>
    )
  }

  return (
    <>
      <Navbar />
      <div className="min-h-screen bg-gradient-to-br from-coffee-cream via-white to-coffee-latte/20 dark:from-coffee-dark-roast dark:via-coffee-espresso dark:to-coffee-mocha py-12 px-4 sm:px-6 lg:px-8">
        <div className="max-w-3xl mx-auto">
          {/* Header */}
          <div className="mb-8 animate-fadeInUp">
            <button
              onClick={() => navigate(-1)}
              className="flex items-center space-x-2 text-coffee-medium-roast dark:text-coffee-latte hover:text-coffee-caramel dark:hover:text-coffee-cream transition-colors mb-4"
            >
              <ArrowLeft className="h-5 w-5" />
              <span>Back</span>
            </button>

            <div className="flex items-center space-x-3 mb-2">
              <div className="p-3 bg-coffee-caramel/20 dark:bg-coffee-mocha/30 rounded-full">
                <Calendar className="h-8 w-8 text-coffee-caramel dark:text-coffee-cream" />
              </div>
              <div>
                <h1 className="text-4xl font-bold text-coffee-dark-roast dark:text-coffee-cream">
                  Book a Table
                </h1>
                <p className="text-coffee-cinnamon dark:text-coffee-latte mt-1">
                  Reserve your spot at Coffee Beat
                </p>
              </div>
            </div>
          </div>

          {/* Booking Form Card */}
          <div className="card-coffee p-8 shadow-xl animate-fadeInUp" style={{ animationDelay: '0.1s' }}>
            <div className="mb-6">
              <h2 className="text-2xl font-semibold text-coffee-espresso dark:text-coffee-cream mb-2">
                Reservation Details
              </h2>
              <p className="text-coffee-cinnamon dark:text-coffee-latte text-sm">
                Fill in the details below to reserve your table
              </p>
            </div>

            {/* Reuse CreateBookingForm Component */}
            <CreateBookingForm
              onSubmit={handleBookingSubmit}
              onCancel={handleCancel}
            />
          </div>

          {/* Info Cards */}
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mt-8">
            <div className="card-coffee p-4 text-center hover:scale-105 transition-transform animate-fadeInUp" style={{ animationDelay: '0.2s' }}>
              <div className="text-coffee-caramel dark:text-coffee-cream text-2xl font-bold mb-1">
                8 AM - 10 PM
              </div>
              <div className="text-coffee-cinnamon dark:text-coffee-latte text-sm">
                Operating Hours
              </div>
            </div>

            <div className="card-coffee p-4 text-center hover:scale-105 transition-transform animate-fadeInUp" style={{ animationDelay: '0.3s' }}>
              <div className="text-coffee-caramel dark:text-coffee-cream text-2xl font-bold mb-1">
                2-12 Guests
              </div>
              <div className="text-coffee-cinnamon dark:text-coffee-latte text-sm">
                Party Size
              </div>
            </div>

            <div className="card-coffee p-4 text-center hover:scale-105 transition-transform animate-fadeInUp" style={{ animationDelay: '0.4s' }}>
              <div className="text-coffee-caramel dark:text-coffee-cream text-2xl font-bold mb-1">
                Instant
              </div>
              <div className="text-coffee-cinnamon dark:text-coffee-latte text-sm">
                Confirmation
              </div>
            </div>
          </div>

          {/* Additional Info */}
          <div className="card-coffee p-6 mt-6 bg-coffee-cream/50 dark:bg-coffee-mocha/30 border-l-4 border-coffee-caramel animate-fadeInUp" style={{ animationDelay: '0.5s' }}>
            <h3 className="font-semibold text-coffee-espresso dark:text-coffee-cream mb-2">
              📌 Booking Policy
            </h3>
            <ul className="text-sm text-coffee-cinnamon dark:text-coffee-latte space-y-1">
              <li>• Reservations are held for 15 minutes past the booking time</li>
              <li>• Please arrive on time to secure your table</li>
              <li>• For groups larger than 8, please call us directly</li>
              <li>• Cancellations can be made up to 2 hours before your booking</li>
            </ul>
          </div>
        </div>
      </div>
    </>
  )
}

export default BookTable
