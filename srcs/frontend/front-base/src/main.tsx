import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Routes, Route } from 'react-router-dom'
import './assets/index.css'
import { AuthProvider } from './context/AuthContext'
import ProtectedRoute from './routes/ProtectedRoute'
import InitPage from "./pages/InitPage.tsx"
import LoginForm from "./pages/LoginPage.tsx"
import RegisterForm from "./pages/RegisterPage.tsx"
import HomePage from "./pages/HomePage.tsx"

createRoot(document.getElementById('root')!).render(
  <StrictMode>
      <BrowserRouter>
          <AuthProvider>
              <Routes>
                  {/* Public */}
                  {/* <Route path="/" element={<InitPage />} /> */}
                  <Route path="/" element={<LoginForm />} />
				  <Route path="/register" element={<RegisterForm />} />
                  {/* Protected with login */}
                  <Route element={<ProtectedRoute />}>
                      <Route path="/home" element={<HomePage />} />
                  </Route>
              </Routes>
          </AuthProvider>
      </BrowserRouter>
  </StrictMode>,
)
