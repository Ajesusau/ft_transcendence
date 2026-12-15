import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';

export default function ProtectedRoute() {
    const { isAuthenticated, isCheckingAuth } = useAuth();
    if (isCheckingAuth) {
        return null;
    }
    return isAuthenticated ? <Outlet /> : <Navigate to="/" replace />;
}