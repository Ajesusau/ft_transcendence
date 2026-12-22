import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';

interface ProtectedRouteProps {
    requireAdmin?: boolean;
}

export default function ProtectedRoute({ requireAdmin = false }: ProtectedRouteProps) {
    const { isAuthenticated, isCheckingAuth, isAdmin } = useAuth();
    if (isCheckingAuth) {
        return null;
    }
    if (!isAuthenticated) {
        return <Navigate to="/" replace />;
    }
    if (requireAdmin && !isAdmin) {
        return <Navigate to="/" replace />;
    }
    return <Outlet />;
}