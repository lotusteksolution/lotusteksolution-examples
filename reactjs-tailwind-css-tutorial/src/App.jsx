import Navbar from './components/Navbar.jsx'
import Home from './pages/Home.jsx'

export default function App() {
  return (
    <div className="min-h-screen bg-gray-50 text-gray-900 dark:bg-gray-900 dark:text-gray-100">
      <Navbar />
      <Home />
    </div>
  )
}
