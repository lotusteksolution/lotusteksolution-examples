import { createRoot } from 'react-dom/client'
import './style.css'
import BrokenButton from './BrokenButton.jsx'

createRoot(document.getElementById('root')).render(<BrokenButton color="green">Save</BrokenButton>)
