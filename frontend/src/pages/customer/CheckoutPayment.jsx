import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../contexts/AuthContext'
import { orderService } from '../../services/orderService'
import { LoadingSpinner } from '../../components/ui/LoadingSpinner'
import Layout from '../../components/Layout'
import toast from 'react-hot-toast'

const CheckoutPayment = () => {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [loading, setLoading] = useState(false)
  const [selectedAddress, setSelectedAddress] = useState(null)
  const [cartTotal, setCartTotal] = useState(0)
  const [paymentMethod, setPaymentMethod] = useState('upi') // Default to UPI
  const deliveryFee = 2.00

  useEffect(() => {
    // Load address and cart items/order logic
    const address = localStorage.getItem('selectedAddress')
    if (address) {
      setSelectedAddress(JSON.parse(address))
    } else {
      toast.error('No address selected')
      navigate('/checkout/address')
    }

    // Calculate total
    const cartItems = JSON.parse(localStorage.getItem('cart') || '[]')
    const total = cartItems.reduce((sum, item) => sum + (item.price * item.quantity), 0)
    setCartTotal(total)
  }, [navigate])

  // ... (keep existing helper functions like loadRazorpayScript)

  // ... (keep existing handlePayment)

  // ... (keep existing render structure)



  const handlePayment = async () => {
    setLoading(true)
    try {
      const cartItems = JSON.parse(localStorage.getItem('cart') || '[]')
      if (cartItems.length === 0) {
        toast.error('Cart is empty')
        return
      }

      // Construct Order Payload
      const orderPayload = {
        items: cartItems.map(item => ({
          productId: item.id,
          quantity: item.quantity,
          price: item.price,
          productName: item.name
        })),
        orderType: 'DELIVERY',
        deliveryAddress: selectedAddress,
        notes: `Delivery to: ${selectedAddress.houseNumber}, ${selectedAddress.street}, ${selectedAddress.city}, ${selectedAddress.state} ${selectedAddress.postalCode}. Phone: ${selectedAddress.phone}`,
        paymentMethod: paymentMethod
      }

      // Create order directly without payment processing
      const orderResponse = await orderService.createOrder(orderPayload)
      toast.success(`Order placed successfully! Order #${orderResponse.id || 'Created'}`)
      localStorage.removeItem('cart')
      navigate('/orders')

    } catch (error) {
      console.error('Order Error:', error)
      toast.error(error.response?.data?.error || 'Order processing failed')
    } finally {
      setLoading(false)
    }
  }

  return (
    <Layout>
      <div className="max-w-4xl mx-auto px-4 py-8">
        {/* Progress Steps */}
        <div className="flex items-center justify-center mb-8">
          <div className="flex items-center">
            <div className="w-8 h-8 bg-green-600 text-white rounded-full flex items-center justify-center text-sm font-medium">✓</div>
            <span className="ml-2 text-sm font-medium text-gray-900">Cart</span>
          </div>
          <div className="w-16 h-1 bg-green-600 mx-4"></div>
          <div className="flex items-center">
            <div className="w-8 h-8 bg-green-600 text-white rounded-full flex items-center justify-center text-sm font-medium">✓</div>
            <span className="ml-2 text-sm font-medium text-gray-900">Address</span>
          </div>
          <div className="w-16 h-1 bg-blue-600 mx-4"></div>
          <div className="flex items-center">
            <div className="w-8 h-8 bg-blue-600 text-white rounded-full flex items-center justify-center text-sm font-medium">3</div>
            <span className="ml-2 text-sm font-medium text-gray-900">Payment</span>
          </div>
        </div>

        <h1 className="text-2xl font-bold text-gray-900 mb-8">Payment Method</h1>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <div className="lg:col-span-2 space-y-4">

            {/* Cash on Delivery Option */}
            <label className={`block relative bg-white rounded-lg shadow-sm p-6 border-2 cursor-pointer transition-colors ${paymentMethod === 'COD' ? 'border-blue-500 ring-1 ring-blue-500' : 'border-transparent hover:border-gray-300'}`}>
              <div className="flex items-center space-x-3">
                <input
                  type="radio"
                  name="payment"
                  value="COD"
                  checked={paymentMethod === 'COD'}
                  onChange={() => setPaymentMethod('COD')}
                  className="w-5 h-5 text-blue-600 focus:ring-blue-500"
                />
                <div className="flex-1">
                  <div className="font-medium text-gray-900">Cash on Delivery</div>
                  <div className="text-sm text-gray-500 mt-1">Pay when you receive your order</div>
                </div>
              </div>
            </label>

            {/* UPI Payment Option */}
            <label className={`block relative bg-white rounded-lg shadow-sm p-6 border-2 cursor-pointer transition-colors ${paymentMethod === 'upi' ? 'border-blue-500 ring-1 ring-blue-500' : 'border-transparent hover:border-gray-300'}`}>
              <div className="flex items-center space-x-3">
                <input
                  type="radio"
                  name="payment"
                  value="upi"
                  checked={paymentMethod === 'upi'}
                  onChange={() => setPaymentMethod('upi')}
                  className="w-5 h-5 text-blue-600 focus:ring-blue-500"
                />
                <div className="flex-1">
                  <div className="font-medium text-gray-900">UPI</div>
                  <div className="text-sm text-gray-500 mt-1">Pay via UPI (offline processing)</div>
                </div>
              </div>
            </label>

            {/* Credit/Debit Card Option */}
            <label className={`block relative bg-white rounded-lg shadow-sm p-6 border-2 cursor-pointer transition-colors ${paymentMethod === 'card' ? 'border-blue-500 ring-1 ring-blue-500' : 'border-transparent hover:border-gray-300'}`}>
              <div className="flex items-center space-x-3">
                <input
                  type="radio"
                  name="payment"
                  value="card"
                  checked={paymentMethod === 'card'}
                  onChange={() => setPaymentMethod('card')}
                  className="w-5 h-5 text-blue-600 focus:ring-blue-500"
                />
                <div className="flex-1">
                  <div className="font-medium text-gray-900">Credit Card / Debit Card</div>
                  <div className="text-sm text-gray-500 mt-1">Pay via card (offline processing)</div>
                </div>
              </div>
            </label>

          </div>

          <div className="space-y-6">
            <div className="bg-white rounded-lg shadow-sm p-6">
              <h2 className="text-lg font-semibold mb-4">Order Summary</h2>
              <div className="space-y-2 text-sm">
                <div className="flex justify-between text-gray-600">
                  <span>Subtotal</span>
                  <span>${cartTotal.toFixed(2)}</span>
                </div>
                <div className="flex justify-between text-gray-600">
                  <span>Delivery Fee</span>
                  <span>${deliveryFee.toFixed(2)}</span>
                </div>
              </div>
              <div className="flex justify-between font-bold text-lg border-t pt-4 mt-4">
                <span>Total Amount</span>
                <span>${(cartTotal + deliveryFee).toFixed(2)}</span>
              </div>
            </div>

            <button
              onClick={handlePayment}
              disabled={loading}
              className={`w-full px-6 py-4 text-white font-semibold rounded-xl disabled:bg-gray-400 disabled:cursor-not-allowed flex justify-center items-center shadow-lg transition-all transform active:scale-95 ${paymentMethod === 'cod' ? 'bg-green-600 hover:bg-green-700 shadow-green-200' : 'bg-blue-600 hover:bg-blue-700 shadow-blue-200'}`}
            >
              {loading ? (
                <LoadingSpinner size="small" color="white" />
              ) : (
                'Place Order'
              )}
            </button>

            <div className="text-center">
              <span className="text-xs text-gray-400 flex items-center justify-center gap-1">
                <svg className="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
                Order will be confirmed after payment verification
              </span>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  )
}

export default CheckoutPayment
