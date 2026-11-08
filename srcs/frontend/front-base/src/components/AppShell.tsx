import { Outlet } from 'react-router-dom';
import LanguageSelector from './LanguageSelector';

export default function AppShell() {
    return (
        <div className="relative min-h-screen">
            <div className="absolute right-4 top-4 z-10">
                <LanguageSelector />
            </div>
            <Outlet />
        </div>
    );
}
