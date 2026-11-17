import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';

function Header() {
    const navigate = useNavigate();
    const { i18n, t } = useTranslation();
    const [menuOpen, setMenuOpen] = useState(false);
    const [langOpen, setLangOpen] = useState(false);

    const handleLanguageChange = (language: 'es' | 'en') => {
        void i18n.changeLanguage(language);
        setLangOpen(false);
        setMenuOpen(false);
    };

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
                        type="button"
                        onClick={() => navigate('/')}
                        className="m-2 text-blue-200 font-semibold hover:text-lime-400 cursor-pointer"
                    >
                        ⚙️ {t('common.settings')}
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

                        {langOpen && (
                            <div className="absolute right-0 top-full mt-2 z-50 bg-neutral-800/80 border border-blue-500 rounded-md overflow-hidden shadow-lg">
                                <button
                                    type="button"
                                    onClick={() => handleLanguageChange('es')}
                                    className="flex items-center gap-2 w-full px-4 py-2 hover:bg-neutral-800"
                                >
                                    🇪🇸
                                </button>
                                <button
                                    type="button"
                                    onClick={() => handleLanguageChange('en')}
                                    className="flex items-center gap-2 w-full px-4 py-2 hover:bg-neutral-800"
                                >
                                    🇬🇧
                                </button>
                            </div>
                        )}
                    </div>

                </nav>

                {/* MOVIL*/}
                <button
                    className="md:hidden flex flex-col gap-1.5 p-1"
                    onClick={() => setMenuOpen(!menuOpen)}
                >
                    <span className={`block w-6 h-0.5 bg-white transition-all duration-300 ${menuOpen ? 'rotate-45 translate-y-2' : ''}`} />
                    <span className={`block w-6 h-0.5 bg-white transition-all duration-300 ${menuOpen ? 'opacity-0' : ''}`} />
                    <span className={`block w-6 h-0.5 bg-white transition-all duration-300 ${menuOpen ? '-rotate-45 -translate-y-2' : ''}`} />
                </button>
            </div>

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
                        type="button"
                        onClick={() => navigate('/')}
                        className="m-2 text-blue-200 font-semibold hover:text-lime-400 cursor-pointer"
                    >
                        ⚙️ {t('common.settings')}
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

                        {langOpen && (
                            <div className="absolute right-full top-0 z-50 flex flex-col bg-neutral-800/90 text-xs text-blue-200 whitespace-nowrap">
                                <button
                                    type="button"
                                    onClick={() => handleLanguageChange('es')}
                                    className="flex items-start gap-2 px-4 py-2 hover:text-lime-400"
                                >
                                    🇪🇸 Spanish
                                </button>
                                <button
                                    type="button"
                                    onClick={() => handleLanguageChange('en')}
                                    className="flex items-start gap-2 px-4 py-2 hover:text-lime-400"
                                >
                                    🇬🇧 English
                                </button>
                            </div>
                        )}
                    </div>
                </nav>
            )}
        </header>
    );
}

export default Header;