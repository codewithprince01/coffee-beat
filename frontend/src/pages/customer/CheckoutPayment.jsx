import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../contexts/AuthContext'
import { paymentService } from '../../services/paymentService'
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



  const loadRazorpayScript = () => {
    return new Promise((resolve) => {
      const script = document.createElement('script')
      script.src = 'https://checkout.razorpay.com/v1/checkout.js'
      script.onload = () => resolve(true)
      script.onerror = () => resolve(false)
      document.body.appendChild(script)
    })
  }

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

      // If COD, create order and finish
      if (paymentMethod === 'COD') {
        const orderResponse = await orderService.createOrder(orderPayload)
        toast.success(`Order placed successfully! Order #${orderResponse.id || 'Created'}`)
        localStorage.removeItem('cart')
        navigate('/orders')
        return
      }

      // ONLINE PAYMENT FLOW
      const orderResponse = await orderService.createOrder(orderPayload)
      const orderId = orderResponse.id

      // 2. Load Razorpay Script
      const res = await loadRazorpayScript()
      if (!res) {
        toast.error('Razorpay SDK failed to load. Are you online?')
        return
      }

      // 3. Init Payment Order in Backend
      const paymentOrder = await paymentService.createPaymentOrder(orderId)

      // 4. Open Razorpay Options
      const options = {
        key: import.meta.env.VITE_RAZORPAY_KEY_ID,
        amount: paymentOrder.amount,
        currency: "INR",
        name: "Coffee Beat",
        description: "Order Payment",
        order_id: paymentOrder.razorpayOrderId,
        handler: async function (response) {
          // 5. Verify Payment
          const verifyData = {
            orderId: orderId,
            razorpayOrderId: response.razorpay_order_id,
            razorpayPaymentId: response.razorpay_payment_id,
            razorpaySignature: response.razorpay_signature
          }

          try {
            const verifyRes = await paymentService.verifyPayment(verifyData)
            if (verifyRes.status === 'success') {
              toast.success('Payment Successful!')
              localStorage.removeItem('cart')
              navigate('/orders')
            } else {
              toast.error('Payment Verification Failed')
            }
          } catch (err) {
            console.error(err)
            toast.error('Payment verification error')
          }
        },
        prefill: {
          name: user?.name,
          email: user?.email,
          contact: user?.phone
        },
        theme: {
          color: "#3B82F6"
        }
      }

      const paymentObject = new window.Razorpay(options)
      paymentObject.open()

      // Handle failure case implicitly within Razorpay UI

    } catch (error) {
      console.error('Payment Error:', error)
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

            {/* Online Payment Option */}
            <label className={`block relative bg-white rounded-lg shadow-sm p-6 border-2 cursor-pointer transition-all hover:shadow-md ${paymentMethod === 'ONLINE' ? 'border-blue-500 ring-1 ring-blue-500 bg-blue-50' : 'border-transparent hover:border-gray-300'}`}>
              <div className="flex items-start space-x-4">
                <input
                  type="radio"
                  name="payment"
                  value="ONLINE"
                  checked={paymentMethod === 'ONLINE'}
                  onChange={() => setPaymentMethod('ONLINE')}
                  className="w-5 h-5 mt-1 text-blue-600 focus:ring-blue-500"
                />
                <div className="flex-1">
                  <div className="flex justify-between items-center mb-2">
                    <span className="font-semibold text-gray-900 text-lg">Pay Online</span>
                    <span className="bg-blue-100 text-blue-800 text-xs px-2 py-1 rounded-full font-medium">Recommended</span>
                  </div>
                  <p className="text-gray-600 text-sm mb-4">Secure payment via Razorpay</p>

                  {/* Payment Icons/Badges */}
                  <div className="flex flex-wrap gap-2">
                    <div className="flex items-center px-2 py-1 border rounded bg-white">
                      <span className="text-xs font-medium text-gray-600">UPI</span>
                    </div>
                    <div className="flex items-center px-2 py-1 border rounded bg-white">
                      <span className="text-xs font-medium text-gray-600">Credit/Debit Card</span>
                    </div>
                    <div className="flex items-center px-2 py-1 border rounded bg-white">
                      <span className="text-xs font-medium text-gray-600">NetBanking</span>
                    </div>
                    <div className="flex items-center px-2 py-1 border rounded bg-white">
                      <span className="text-xs font-medium text-gray-600">Wallets</span>
                    </div>
                  </div>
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
              className={`w-full px-6 py-4 text-white font-semibold rounded-xl disabled:bg-gray-400 disabled:cursor-not-allowed flex justify-center items-center shadow-lg transition-all transform active:scale-95 ${paymentMethod === 'COD' ? 'bg-green-600 hover:bg-green-700 shadow-green-200' : 'bg-blue-600 hover:bg-blue-700 shadow-blue-200'}`}
            >
              {loading ? (
                <LoadingSpinner size="small" color="white" />
              ) : (
                'Place Order'
              )}
            </button>

            <div className="text-center">
              <span className="text-xs text-gray-400 flex items-center justify-center gap-1">
                <svg className="w-3 h-3" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"></path></svg>
                100% Secure Transaction
              </span>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  )
}

export default CheckoutPayment
