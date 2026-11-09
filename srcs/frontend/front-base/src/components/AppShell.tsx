import { Outlet, useLocation } from 'react-router-dom';
import LanguageSelector from './LanguageSelector';

export default function AppShell() {
    const { pathname } = useLocation();

    return (
        <div className="relative min-h-screen">
            {pathname === '/login' && (
                <div className="absolute right-4 top-4 z-10">
                    <LanguageSelector />
                </div>
            )}
            <Outlet />
        </div>
    );
}
