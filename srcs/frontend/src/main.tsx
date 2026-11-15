import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Routes, Route } from 'react-router-dom'
import './assets/index.css'
import './i18n'
import { AuthProvider } from './context/AuthContext'
import AppShell from './components/AppShell'
import ProtectedRoute from './routes/ProtectedRoute'
import InitPage from "./pages/InitPage.tsx"
import LoginForm from "./pages/LoginPage.tsx"
import RegisterForm from "./pages/RegisterPage.tsx"
import TWOFAPage from "./pages/TWOFAPage.tsx"
import HomePage from "./pages/HomePage.tsx"
import TermsPage from "./pages/TermsPage.tsx";
import PrivacyPage from "./pages/PrivacyPage.tsx";

createRoot(document.getElementById('root')!).render(
  <StrictMode>
      <BrowserRouter>
          <AuthProvider>
              <Routes>
                <Route element={<AppShell />}>
                  {/* Public */}
                  {/* <Route path="/" element={<InitPage />} /> */}
                  <Route path="/" element={<LoginForm />} />
				          <Route path="/register" element={<RegisterForm />} />
                  <Route path="/terms" element={<TermsPage />} />
                  <Route path="/policy" element={<PrivacyPage />} />
                  {/* Protected with login */}
                  <Route element={<ProtectedRoute />}>
                      <Route path="/2fa" element={<TWOFAPage />} />
                      <Route path="/home" element={<HomePage />} />
                  </Route>
                </Route>
              </Routes>
          </AuthProvider>
      </BrowserRouter>
  </StrictMode>,
)
