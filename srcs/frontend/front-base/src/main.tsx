import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Routes, Route } from 'react-router-dom'
import './assets/index.css'
import InitPage from "./pages/InitPage.tsx"
import LoginForm from "./pages/LoginPage.tsx"
import HomePage from "./pages/HomePage.tsx"

createRoot(document.getElementById('root')!).render(
  <StrictMode>
      <BrowserRouter>
          <Routes>
              <Route path="/" element={<InitPage />} />
              <Route path="/login" element={<LoginForm />} />
              <Route path="/home" element={<HomePage />} />
          </Routes>
      </BrowserRouter>
  </StrictMode>,
)
