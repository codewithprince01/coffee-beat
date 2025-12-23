import api from './authService'

export const orderFeedbackService = {
  // Create feedback for an order
  createFeedback: async (feedbackData) => {
    const response = await api.post('/order-feedbacks', feedbackData)
    return response.data
  },

  // Get feedback by order ID
  getFeedbackByOrderId: async (orderId) => {
    const response = await api.get(`/order-feedbacks/order/${orderId}`)
    return response.data
  },

  // Get all feedback for the authenticated user
  getMyFeedbacks: async () => {
    const response = await api.get('/order-feedbacks/my-feedbacks')
    return response.data
  },

  // Get completed orders without feedback for the authenticated user
  getCompletedOrdersWithoutFeedback: async () => {
    const response = await api.get('/order-feedbacks/completed-orders-without-feedback')
    return response.data
  },

  // Update feedback
  updateFeedback: async (feedbackId, feedbackData) => {
    const response = await api.put(`/order-feedbacks/${feedbackId}`, feedbackData)
    return response.data
  },

  // Delete feedback
  deleteFeedback: async (feedbackId) => {
    const response = await api.delete(`/order-feedbacks/${feedbackId}`)
    return response.data
  },

  // Get feedback statistics (admin only)
  getFeedbackStats: async () => {
    const response = await api.get('/order-feedbacks/stats')
    return response.data
  },

  // Get all feedback (admin only)
  getAllFeedbacks: async () => {
    const response = await api.get('/order-feedbacks')
    return response.data
  }
}

export default orderFeedbackService
