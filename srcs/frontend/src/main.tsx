import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import './assets/index.css'
import './i18n'
import { AuthProvider } from './context/AuthContext'
import ProtectedRoute from './routes/ProtectedRoute'
import LoginForm from "./pages/LoginPage.tsx"
import RegisterForm from "./pages/RegisterPage.tsx"
import ResetPasswordPage from "./pages/ResetPasswordPage.tsx";
import ChangePasswordPage from "./pages/ChangePasswordPage.tsx";
import TWOFAPage from "./pages/TWOFAPage.tsx"
import OauthCallbackPage from "./pages/OAuthCallbackPage.tsx"
import HomePage from "./pages/HomePage.tsx"
import TermsPage from "./pages/TermsPage.tsx";
import PrivacyPage from "./pages/PrivacyPage.tsx";
import SettingsPage from "./pages/SettingsPage.tsx";
import TournamentsPage from "./pages/TournamentsPage.tsx";
import FriendsPage from "./pages/FriendsPage.tsx";
import AdminPage from "./pages/AdminPage.tsx"
import UserSettingsPage from "./pages/UserSettingsPage.tsx";
import ChatPage from "./pages/ChatPage.tsx";
import { WebSocketProvider } from './context/WebSocketContext';
import TournamentRankingPage from './pages/TournamentRankingPage.tsx';
import PresenceReporter from './components/PresenceReporter.tsx'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
      <BrowserRouter>
          <AuthProvider>
		  	<WebSocketProvider>
				<PresenceReporter/>
				  <Routes>
					  {/* Public */}
					  <Route path="/" element={<LoginForm />} />
					  <Route path="/register" element={<RegisterForm />} />
                      <Route path="/2fa" element={<TWOFAPage />} />
					  <Route path="/oauth/callback" element={<OauthCallbackPage />} />
                      <Route path="/reset-password" element={<ResetPasswordPage />} />
					  <Route path="/change-password" element={<ChangePasswordPage />} />
					  <Route path="/terms" element={<TermsPage />} />
					  <Route path="/policy" element={<PrivacyPage />} />
					  {/* Protected with login */}
					  <Route element={<ProtectedRoute />}>
						  <Route path="/home" element={<HomePage />} />
						  <Route path="/settings" element={<SettingsPage />} />
						  <Route path="/tournaments" element={<TournamentsPage />} />
						  <Route path="/friends" element={<FriendsPage />} />
						  <Route path="/chat/:username" element={<ChatPage />} />
						  <Route path="/tournament-ranking/:id" element={<TournamentRankingPage />} />
                      </Route>
					  <Route element={<ProtectedRoute requireAdmin />}>
						  <Route path="/manage" element={<AdminPage />} />
						  <Route path="/settings/:id" element={<UserSettingsPage />} />
					  </Route>
					  <Route path="*" element={<Navigate to="/" replace />} />
				  </Routes>
			  </WebSocketProvider>
          </AuthProvider>
      </BrowserRouter>
  </StrictMode>,
)
