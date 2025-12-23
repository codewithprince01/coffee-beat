import { useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { MessageSquare, ArrowLeft } from 'lucide-react'
import { useAuth } from '../../contexts/AuthContext'
import { FeedbackSection } from '../../components/FeedbackSection'
import Navbar from '../../components/Navbar'
import toast from 'react-hot-toast'

export const MyFeedback = () => {
    const { user, isAuthenticated } = useAuth()
    const navigate = useNavigate()

    useEffect(() => {
        // Redirect to login if not authenticated
        if (!isAuthenticated) {
            toast.error('Please login to view feedback')
            navigate('/login')
            return
        }
    }, [isAuthenticated, navigate])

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
                <div className="max-w-6xl mx-auto">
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
                                <MessageSquare className="h-8 w-8 text-coffee-caramel dark:text-coffee-cream" />
                            </div>
                            <div>
                                <h1 className="text-4xl font-bold text-coffee-dark-roast dark:text-coffee-cream">
                                    My Order Feedback
                                </h1>
                                <p className="text-coffee-cinnamon dark:text-coffee-latte mt-1">
                                    Share your experience with completed orders
                                </p>
                            </div>
                        </div>
                    </div>

                    {/* Info Banner */}
                    <div className="card-coffee p-6 mb-6 bg-coffee-cream/50 dark:bg-coffee-mocha/30 border-l-4 border-coffee-caramel animate-fadeInUp" style={{ animationDelay: '0.1s' }}>
                        <h3 className="font-semibold text-coffee-espresso dark:text-coffee-cream mb-2">
                            📝 About Order Feedback
                        </h3>
                        <ul className="text-sm text-coffee-cinnamon dark:text-coffee-latte space-y-1">
                            <li>• You can provide feedback only for <strong>completed orders</strong></li>
                            <li>• Each order can receive feedback only once</li>
                            <li>• Your feedback helps us improve our service</li>
                            <li>• Rating is required (1-5 stars), comments are optional</li>
                        </ul>
                    </div>

                    {/* Feedback Section Component */}
                    <div className="animate-fadeInUp" style={{ animationDelay: '0.2s' }}>
                        <FeedbackSection />
                    </div>
                </div>
            </div>
        </>
    )
}

export default MyFeedback
