import api from './authService'

export const paymentService = {
    // Create Razorpay Order
    createPaymentOrder: async (orderId) => {
        const response = await api.post(`/payments/create-order/${orderId}`)
        return response.data
    },

    // Verify Payment
    verifyPayment: async (paymentData) => {
        const response = await api.post('/payments/verify', paymentData)
        return response.data
    }
}
