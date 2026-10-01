import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './assets/index.css'
import LoginForm from "./App.tsx"

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <LoginForm />
  </StrictMode>,
)
