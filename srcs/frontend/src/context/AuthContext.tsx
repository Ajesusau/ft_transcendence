// Guarda el token, los datos del usuario y la función de logout

import React, { createContext, useState, useEffect } from 'react';

interface AuthContextType {
    token: string | null;
    role: string | null;
    isAdmin: boolean;
    isAuthenticated: boolean;
    isCheckingAuth: boolean;
    login: (token: string) => void;
    logout: () => void;
}

export const AuthContext = createContext<AuthContextType | null>(null);

export function getRoleFromToken(token: string | null): string | null {
    if (!token) return null;
    try {
        const base64Url = token.split('.')[1];
        if (!base64Url) return null;
        const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
        const payload = JSON.parse(atob(base64));
        return typeof payload.role === 'string' ? payload.role : null;
    }
    catch {
        return null;
    }
}

export function AuthProvider({ children }: { children: React.ReactNode }) {
    // Inicializa desde localStorage para sobrevivir recargas de página
    const [token, setToken] = useState<string | null>(
        () => localStorage.getItem('token')
    );

    const role = getRoleFromToken(token);
    const isAdmin = role === 'ADMIN';

    const [isCheckingAuth, setIsCheckingAuth] = useState<boolean>(
        () => !!localStorage.getItem('token')
    );

    const login = (newToken: string) => {
        localStorage.setItem('token', newToken);
        setToken(newToken);
    };

    const logout = () => {
        localStorage.removeItem('token');
        setToken(null);
    };

    useEffect(() => {
        if (!token) {
            setIsCheckingAuth(false);
            return;
        }

        let cancelled = false;
        setIsCheckingAuth(true);

        fetch('/user/me', {
            headers: {Authorization: `Bearer ${token}`},
        })
            .then((res) => {
                if (!res.ok && (res.status === 401 || res.status === 403)) {
                    if (!cancelled) logout();
                }
            })
            .catch(() => {
                // Opcional: si hay error de red no borras el token, o sí según prefieras
            })
            .finally(() => {
                if (!cancelled) setIsCheckingAuth(false);
            });
    });

    return (
        <AuthContext.Provider value={{ token, role, isAdmin, isAuthenticated: !!token, isCheckingAuth, login, logout }}>
            {children}
        </AuthContext.Provider>
    );
}