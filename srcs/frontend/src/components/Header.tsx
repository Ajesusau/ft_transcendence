import { useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Settings from "./Settings.tsx";

function Header() {
    const navigate = useNavigate();
    const [menuOpen, setMenuOpen] = useState(false);
    const [langOpen, setLangOpen] = useState(false);
    const [settingsOpen, setSettingsOpen] = useState(false);
    const settingsButtonRef = useRef<HTMLButtonElement>(null);

    return (
        <header className="relative bg-neutral-800/50 bg-linear-to-b text-white font-mono">
            <div className="flex items-center justify-between px-6 py-3">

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
                        onClick={() => navigate('/')}
                        className="m-2 text-blue-200 font-semibold hover:text-lime-400 cursor-pointer"
                    >
                        Tournaments
                    </button>

                    <button
                        ref={settingsButtonRef}
                        type="button"
                        onClick={() => setSettingsOpen(!settingsOpen)}
                        className={`m-2 font-semibold cursor-pointer ${settingsOpen ? 'text-lime-400' : 'text-blue-200 hover:text-lime-400'}`}
                    >
                        ⚙️ Settings
                    </button>

                    <div className="relative">
                        <button
                            type="button"
                            onClick={() => setLangOpen(!langOpen)}
                            className="flex items-center gap-1 cursor-pointer"
                        >
                            🌍
                            <span className={`text-xs transition-transform duration-200 ${langOpen ? 'rotate-180' : ''}`}>▾</span>
                        </button>

                        {/* Desplegable idioma */}
                        {langOpen && (
                            <div className="absolute right-0 top-full mt-2 z-50 bg-neutral-800/80 border border-blue-500 rounded-md overflow-hidden shadow-lg">
                                <button
                                    type="button"
                                    onClick={() => { setLangOpen(false); }}
                                    className="flex items-center gap-2 w-full px-4 py-2 hover:bg-neutral-800"
                                >
                                    🇪🇸
                                </button>
                                <button
                                    type="button"
                                    onClick={() => { setLangOpen(false); }}
                                    className="flex items-center gap-2 w-full px-4 py-2 hover:bg-neutral-800"
                                >
                                    🇬🇧
                                </button>
                            </div>
                        )}
                    </div>

                </nav>

                {/* MOVIL */}
                <button
                    className="md:hidden flex flex-col gap-1.5 p-1"
                    onClick={() => { setMenuOpen(!menuOpen); setLangOpen(false) }}
                >
                    <span className={`block w-6 h-0.5 bg-white transition-all duration-300 ${menuOpen ? 'rotate-45 translate-y-2' : ''}`} />
                    <span className={`block w-6 h-0.5 bg-white transition-all duration-300 ${menuOpen ? 'opacity-0' : ''}`} />
                    <span className={`block w-6 h-0.5 bg-white transition-all duration-300 ${menuOpen ? '-rotate-45 -translate-y-2' : ''}`} />
                </button>
            </div>

            {/* Menu desplegable movil */}
            {menuOpen && (
                <nav className="md:hidden absolute top-full right-0 w-fit min-w-max z-50 flex flex-col items-start text-sm bg-neutral-800/80 border-none">

                    <button
                        type="button"
                        onClick={() => navigate('/')}
                        className="m-2 text-blue-200 font-semibold hover:text-lime-400 cursor-pointer"
                    >
                        Tournaments
                    </button>

                    <button
                        ref={settingsButtonRef}
                        type="button"
                        onClick={() => { setSettingsOpen(!settingsOpen); setMenuOpen(false); }}
                        className="m-2 text-blue-200 font-semibold hover:text-lime-400 cursor-pointer"
                    >
                        ⚙️ Settings
                    </button>

                    <div className="relative flex flex-col">
                        <button
                            type="button"
                            onClick={() => setLangOpen(!langOpen)}
                            className="flex items-center gap-1 m-2 text-blue-200 font-semibold hover:text-lime-400 cursor-pointer"
                        >
                            🌍 Language
                            <span className={`text-xs transition-transform duration-200 ${langOpen ? 'rotate-180' : ''}`}>▾</span>
                        </button>

                        {/* Desplegable idioma */}
                        {langOpen && (
                            <div className="absolute right-full top-0 z-50 flex flex-col bg-neutral-800/90 text-xs text-blue-200 whitespace-nowrap">
                                <button
                                    type="button"
                                    onClick={() => { setLangOpen(false); setMenuOpen(false); }}
                                    className="flex items-start gap-2 px-4 py-2 hover:text-lime-400"
                                >
                                    🇪🇸 Spanish
                                </button>
                                <button
                                    type="button"
                                    onClick={() => { setLangOpen(false); setMenuOpen(false); }}
                                    className="flex items-start gap-2 px-4 py-2 hover:text-lime-400"
                                >
                                    🇬🇧 English
                                </button>
                            </div>
                        )}
                    </div>
                </nav>
            )}

            {/* SETTINGS WINDOW */}
            <Settings
                isOpen={settingsOpen}
                onClose={() => setSettingsOpen(false)}
                anchorRef={settingsButtonRef}
            />

        </header>
    );
}

export default Header;