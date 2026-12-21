import { useState, useRef, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from "react-i18next";
import SettingsDropdown from "./SettingsDropdown.tsx";
import Language from "./Language.tsx";

import { MdOutlineSettings } from "react-icons/md";
import { MdSportsTennis } from "react-icons/md";
import { FaUserFriends } from "react-icons/fa";

function Header() {
    const { t } = useTranslation();
    const { isAdmin } = useAuth();
    const navigate = useNavigate();
    const [menuOpen, setMenuOpen] = useState(false);
    const [settingsOpen, setSettingsOpen] = useState(false);
    const menuRef = useRef<HTMLElement>(null);
    const settingsButtonRef = useRef<HTMLButtonElement>(null);

    useEffect(() => {
        if (!menuOpen) return;
        function handleClickOutside(event: PointerEvent) {
            const target = event.target as Node;
            if (
                menuRef.current &&
                !menuRef.current.contains(target)
            ) {
                setMenuOpen(false);
            }
        }
        document.addEventListener('pointerdown', handleClickOutside);
        return () => document.removeEventListener('pointerdown', handleClickOutside);
    }, [menuOpen]);

    return (
        <header className="sticky top-0 z-10 relative bg-neutral-800/50 bg-linear-to-b text-white font-mono">
            <div className="flex items-center justify-between px-2 py-1">

                <button
                    type="button"
                    onClick={() => navigate('/home')}
                    className="flex items-center text-lime-400 hover:text-white cursor-pointer font-bold text-xl"
                >
                    🥑  TRANSCENDENCITOS
                </button>

                {/* ORDENADOR */}
                <nav className="hidden md:flex items-center gap-6 text-sm">

                    <button
                        type="button"
                        onClick={() => navigate('/friends')}
                        className="m-2 flex items-center font-semibold cursor-pointer hover:text-lime-400"
                    >
                        <FaUserFriends className="m-2 text-lime-400"/> {t('common.friends')}
                    </button>

                    <button
                        type="button"
                        onClick={() => navigate('/tournaments')}
                        className="m-2 flex items-center font-semibold cursor-pointer hover:text-lime-400"
                    >
                        <MdSportsTennis className="m-2 text-lime-400"/> {t('common.tournaments')}
                    </button>

                    {isAdmin && (
                        <button
                            type="button"
                            onClick={() => navigate('/manage')}
                            className="m-2 flex items-center font-semibold cursor-pointer hover:text-lime-400"
                        >
                            <MdOutlineSettings className="m-2 text-lime-400"/> {t('common.manage')}
                        </button>
                    )}

                    <button
                        ref={settingsButtonRef}
                        type="button"
                        onClick={() => setSettingsOpen(!settingsOpen)}
                        className={`m-2 flex items-center font-semibold cursor-pointer ${settingsOpen ? 'text-lime-400' : 'hover:text-lime-400'}`}
                    >
                        <MdOutlineSettings className="m-2 text-lime-400"/> {t('common.settings')}
                    </button>

                    <Language variant="desktop" />

                </nav>

                {/* MOVIL */}
                <button
                    className="md:hidden flex flex-col gap-1.5 p-1"
                    onClick={() => { setMenuOpen(!menuOpen) }}
                >
                    <span className={`block w-6 h-0.5 bg-white transition-all duration-300 ${menuOpen ? 'rotate-45 translate-y-2' : ''}`} />
                    <span className={`block w-6 h-0.5 bg-white transition-all duration-300 ${menuOpen ? 'opacity-0' : ''}`} />
                    <span className={`block w-6 h-0.5 bg-white transition-all duration-300 ${menuOpen ? '-rotate-45 -translate-y-2' : ''}`} />
                </button>
            </div>

            {/* Menu desplegable movil */}
            {menuOpen && (
                <nav
                    ref={menuRef}
                    className="md:hidden absolute top-full right-0 w-fit min-w-max z-50 flex flex-col items-start text-sm bg-neutral-800/80 border-none"
                >

                    <button
                        type="button"
                        onClick={() => {navigate('/friends'); setMenuOpen(false); }}
                        className="m-2 flex items-center font-semibold cursor-pointer hover:text-lime-400"
                    >
                        <FaUserFriends className="m-2 text-lime-400"/> {t('common.friends')}
                    </button>

                    <button
                        type="button"
                        onClick={() => {navigate('/tournaments'); setMenuOpen(false); }}
                        className="m-2 flex items-center font-semibold cursor-pointer hover:text-lime-400"
                    >
                        <MdSportsTennis className="m-2 text-lime-400"/> {t('common.tournaments')}
                    </button>

                    {isAdmin && (
                        <button
                            type="button"
                            onClick={() => {navigate('/manage'); setMenuOpen(false); }}
                            className="m-2 flex items-center font-semibold cursor-pointer hover:text-lime-400"
                        >
                            <MdOutlineSettings className="m-2 text-lime-400"/> {t('common.manage')}
                        </button>
                    )}

                    <button
                        ref={settingsButtonRef}
                        type="button"
                        onClick={() => { setSettingsOpen(!settingsOpen); setMenuOpen(false); }}
                        className="m-2 flex items-center font-semibold hover:text-lime-400 cursor-pointer"
                    >
                        <MdOutlineSettings className="m-2 text-lime-400"/> {t('common.settings')}
                    </button>

                    <Language variant="mobile" onSelect={() => setMenuOpen(false)} />

                </nav>
            )}

            {/* SETTINGS WINDOW */}
            <SettingsDropdown
                isOpen={settingsOpen}
                onClose={() => setSettingsOpen(false)}
                anchorRef={settingsButtonRef}
            />

        </header>
    );
}

export default Header;