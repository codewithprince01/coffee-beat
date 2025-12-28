import api from './authService'

export const orderService = {
  // Create order
  createOrder: async (orderData) => {
    // Transform order data to match backend CreateOrderRequest format
    const createOrderRequest = {
      items: orderData.items.map(item => {
        const productId = item.productId || item.id
        return {
          productId: productId,
          quantity: item.quantity || 1
        }
      }),
      notes: orderData.specialInstructions || orderData.notes || '',
      tableBookingId: orderData.tableBookingId || null
    }

    const response = await api.post('/orders', createOrderRequest)
    return response.data
  },

  // Get all orders (admin only)
  getAllOrders: async (params = {}) => {
    const response = await api.get('/orders', { params })
    return response.data
  },

  // Get order by ID
  getOrderById: async (id) => {
    const response = await api.get(`/orders/${id}`)
    return response.data
  },

  // Get order details with table information
  getOrderDetailsWithTableInfo: async (id) => {
    const response = await api.get(`/orders/${id}/details`)
    return response.data
  },

  // Get my orders
  getMyOrders: async (params = {}) => {
    const response = await api.get('/orders/my-orders', { params })
    return response.data
  },

  // Get customer orders (alias for getMyOrders)
  getCustomerOrders: async (params = {}) => {
    const response = await api.get('/orders/my-orders', { params })
    return response.data
  },

  // Update order status
  updateOrderStatus: async (id, status) => {
    try {
      const response = await api.put(`/orders/${id}/status`, { status })
      return response.data
    } catch (error) {
      console.error('Order status update failed:', {
        status: error.response?.status,
        statusText: error.response?.statusText,
        data: error.response?.data,
        message: error.message,
        url: `/orders/${id}/status`
      })

      // Log the full error response for debugging
      if (error.response?.data) {
        console.error('Backend error details:', JSON.stringify(error.response.data, null, 2))
      }

      throw error
    }
  },

  // Cancel order
  cancelOrder: async (id) => {
    const response = await api.put(`/orders/${id}/cancel`)
    return response.data
  },

  // Get chef orders
  getChefOrders: async () => {
    const response = await api.get('/orders/chef-orders')
    return response.data
  },

  // Get waiter orders
  getWaiterOrders: async () => {
    const response = await api.get('/orders/waiter-orders')
    return response.data
  },

  // Get orders needing chef
  getOrdersNeedingChef: async () => {
    const response = await api.get('/orders/needing-chef')
    return response.data
  },

  // Get orders needing waiter
  getOrdersNeedingWaiter: async () => {
    const response = await api.get('/orders/needing-waiter')
    return response.data
  },

  // Get order statistics (admin only)
  getOrderStats: async () => {
    const response = await api.get('/orders/stats')
    return response.data
  },

  // Get today's orders (admin only)
  getTodayOrders: async () => {
    const response = await api.get('/orders/today')
    return response.data
  },

  // Assign order to chef
  assignOrderToChef: async (id, chefId) => {
    const response = await api.put(`/orders/${id}/assign-chef`, { chefId })
    return response.data
  },

  // Assign order to waiter
  assignOrderToWaiter: async (id, waiterId) => {
    const response = await api.put(`/orders/${id}/assign-waiter`, { waiterId })
    return response.data
  },
}

export default orderService
