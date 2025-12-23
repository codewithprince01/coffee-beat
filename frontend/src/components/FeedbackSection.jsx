import { useState, useEffect } from 'react'
import { Star, MessageSquare, ThumbsUp, Clock, DollarSign } from 'lucide-react'
import { orderFeedbackService } from '../services/orderFeedbackService'
import { orderService } from '../services/orderService'
import { useAuth } from '../contexts/AuthContext'
import toast from 'react-hot-toast'

export const FeedbackSection = () => {
  const { user } = useAuth()
  const [completedOrders, setCompletedOrders] = useState([])
  const [myFeedbacks, setMyFeedbacks] = useState([])
  const [loading, setLoading] = useState(true)
  const [submittingFeedback, setSubmittingFeedback] = useState(false)
  const [feedbackForms, setFeedbackForms] = useState({})

  useEffect(() => {
    fetchFeedbackData()
  }, [user])

  const fetchFeedbackData = async () => {
    setLoading(true)
    try {
      console.log('🔍 Fetching feedback data...')

      // Fetch completed orders without feedback and my feedbacks
      const [completedOrdersResponse, myFeedbacksResponse] = await Promise.all([
        orderFeedbackService.getCompletedOrdersWithoutFeedback().catch(err => {
          console.error('❌ Failed to fetch completed orders:', err)
          console.error('Error details:', err.response?.data)
          return []
        }),
        orderFeedbackService.getMyFeedbacks().catch(err => {
          console.error('❌ Failed to fetch my feedbacks:', err)
          return []
        })
      ])

      console.log('✅ Completed orders response:', completedOrdersResponse)
      console.log('✅ My feedbacks response:', myFeedbacksResponse)
      console.log('📊 Number of completed orders:', completedOrdersResponse?.length || 0)
      console.log('📊 Number of my feedbacks:', myFeedbacksResponse?.length || 0)

      setCompletedOrders(completedOrdersResponse || [])
      setMyFeedbacks(myFeedbacksResponse || [])
    } catch (error) {
      console.error('❌ Failed to fetch feedback data:', error)
      toast.error('Failed to load feedback data')
    } finally {
      setLoading(false)
    }
  }

  const handleRatingChange = (orderId, rating) => {
    setFeedbackForms(prev => ({
      ...prev,
      [orderId]: {
        ...prev[orderId],
        rating,
        feedbackText: prev[orderId]?.feedbackText || ''
      }
    }))
  }

  const handleFeedbackTextChange = (orderId, feedbackText) => {
    setFeedbackForms(prev => ({
      ...prev,
      [orderId]: {
        ...prev[orderId],
        rating: prev[orderId]?.rating || 5,
        feedbackText
      }
    }))
  }

  const submitFeedback = async (orderId) => {
    const feedbackData = feedbackForms[orderId]
    if (!feedbackData || !feedbackData.rating) {
      toast.error('Please provide a rating')
      return
    }

    setSubmittingFeedback(true)
    try {
      await orderFeedbackService.createFeedback({
        orderId,
        rating: feedbackData.rating,
        feedbackText: feedbackData.feedbackText
      })

      toast.success('Feedback submitted successfully!')

      // Remove the order from completed orders list
      setCompletedOrders(prev => prev.filter(order => order.id !== orderId))

      // Clear the form for this order
      setFeedbackForms(prev => {
        const newForms = { ...prev }
        delete newForms[orderId]
        return newForms
      })

      // Refresh feedback data
      await fetchFeedbackData()
    } catch (error) {
      console.error('Failed to submit feedback:', error)
      toast.error(error.response?.data?.error || 'Failed to submit feedback')
    } finally {
      setSubmittingFeedback(false)
    }
  }

  const renderStars = (orderId, currentRating = 0, interactive = false) => {
    return (
      <div className="flex space-x-1">
        {[1, 2, 3, 4, 5].map((star) => (
          <Star
            key={star}
            className={`h-5 w-5 ${star <= currentRating
                ? 'fill-yellow-400 text-yellow-400'
                : 'text-gray-300'
              } ${interactive ? 'cursor-pointer hover:text-yellow-400' : ''}`}
            onClick={() => interactive && handleRatingChange(orderId, star)}
          />
        ))}
      </div>
    )
  }

  const formatDate = (dateString) => {
    return new Date(dateString).toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    })
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center py-8">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"></div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Orders Awaiting Feedback */}
      {completedOrders.length > 0 && (
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center mb-4">
            <MessageSquare className="h-5 w-5 text-orange-500 mr-2" />
            <h3 className="text-lg font-medium text-gray-900">Share Your Feedback</h3>
            <span className="ml-2 px-2 py-1 bg-orange-100 text-orange-800 text-xs rounded-full">
              {completedOrders.length} pending
            </span>
          </div>

          <div className="space-y-4">
            {completedOrders.map((order) => (
              <div key={order.id} className="border border-gray-200 rounded-lg p-4">
                <div className="flex justify-between items-start mb-3">
                  <div>
                    <h4 className="font-medium text-gray-900">Order #{order.id}</h4>
                    <div className="flex items-center space-x-4 mt-1 text-sm text-gray-500">
                      <span className="flex items-center">
                        <Clock className="h-4 w-4 mr-1" />
                        {formatDate(order.createdAt)}
                      </span>
                      <span className="flex items-center">
                        <DollarSign className="h-4 w-4 mr-1" />
                        ${order.totalPrice?.toFixed(2)}
                      </span>
                    </div>
                    {order.items && order.items.length > 0 && (
                      <div className="mt-2 text-sm text-gray-600">
                        {order.items.length} items • {order.items[0]?.productName}
                        {order.items.length > 1 && ` +${order.items.length - 1} more`}
                      </div>
                    )}
                  </div>
                  <span className="px-2 py-1 bg-green-100 text-green-800 text-xs rounded-full">
                    COMPLETED
                  </span>
                </div>

                {/* Feedback Form */}
                <div className="space-y-3">
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">
                      Your Rating *
                    </label>
                    {renderStars(order.id, feedbackForms[order.id]?.rating, true)}
                  </div>

                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-1">
                      Your Feedback (Optional)
                    </label>
                    <textarea
                      value={feedbackForms[order.id]?.feedbackText || ''}
                      onChange={(e) => handleFeedbackTextChange(order.id, e.target.value)}
                      rows={3}
                      placeholder="Share your experience with this order..."
                      className="w-full px-3 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                    />
                  </div>

                  <button
                    onClick={() => submitFeedback(order.id)}
                    disabled={submittingFeedback || !feedbackForms[order.id]?.rating}
                    className="w-full px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                  >
                    {submittingFeedback ? 'Submitting...' : 'Submit Feedback'}
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Previous Feedback */}
      {myFeedbacks.length > 0 && (
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center mb-4">
            <ThumbsUp className="h-5 w-5 text-green-500 mr-2" />
            <h3 className="text-lg font-medium text-gray-900">Your Previous Feedback</h3>
            <span className="ml-2 px-2 py-1 bg-green-100 text-green-800 text-xs rounded-full">
              {myFeedbacks.length} feedbacks
            </span>
          </div>

          <div className="space-y-4">
            {myFeedbacks.map((feedback) => (
              <div key={feedback.id} className="border border-gray-200 rounded-lg p-4">
                <div className="flex justify-between items-start mb-2">
                  <h4 className="font-medium text-gray-900">Order #{feedback.orderId}</h4>
                  <span className="text-sm text-gray-500">
                    {formatDate(feedback.createdAt)}
                  </span>
                </div>

                <div className="mb-2">
                  {renderStars(feedback.orderId, feedback.rating)}
                </div>

                {feedback.feedbackText && (
                  <p className="text-gray-700 bg-gray-50 p-3 rounded-md">
                    {feedback.feedbackText}
                  </p>
                )}
              </div>
            ))}
          </div>
        </div>
      )}

      {/* No Feedback Available */}
      {completedOrders.length === 0 && myFeedbacks.length === 0 && (
        <div className="bg-white p-6 rounded-lg shadow text-center">
          <MessageSquare className="h-12 w-12 text-gray-300 mx-auto mb-4" />
          <h3 className="text-lg font-medium text-gray-900 mb-2">No Feedback Available</h3>
          <p className="text-gray-500 mb-4">
            You'll be able to provide feedback once your orders are completed.
          </p>
          <p className="text-sm text-gray-400">
            Completed orders will appear here for you to share your experience.
          </p>
        </div>
      )}
    </div>
  )
}

export default FeedbackSection
