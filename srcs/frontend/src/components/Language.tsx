import { useState, useEffect, useRef } from 'react';
import i18n from '../i18n';
import { useTranslation } from 'react-i18next';

import { GrLanguage } from "react-icons/gr";

type LanguageProps = {
    variant: 'desktop' | 'mobile';
    onSelect?: () => void;
};

function Language({ variant, onSelect }: LanguageProps) {
    const { t } = useTranslation();
    const [langOpen, setLangOpen] = useState(false);
    const isMobile = variant === 'mobile';
    const rootRef = useRef<HTMLDivElement>(null);

    const select = () => {
        setLangOpen(false);
        onSelect?.();
    };

    useEffect(() => {
        if (!langOpen) return;
        function handleClickOutside(event: PointerEvent) {
            if (
                rootRef.current &&
                !rootRef.current.contains(event.target as Node)
            ) {
                setLangOpen(false);
            }
        }
        document.addEventListener('pointerdown', handleClickOutside);
        return () => document.removeEventListener('pointerdown', handleClickOutside);
    }, [langOpen]);

    return (
        <div
            ref={rootRef}
            className={isMobile ? 'relative flex flex-col' : 'relative'}
        >

            <button
                type="button"
                onClick={() => setLangOpen(!langOpen)}
                className="flex items-center gap-1 m-2 text-white font-semibold hover:text-lime-400 cursor-pointer"
            >
                <GrLanguage className="m-2 text-lime-400"/>  {t('language.language')}
                <span className={`text-xs transition-transform duration-200 ${langOpen ? 'rotate-180' : ''}`}>▾</span>
            </button>

            {langOpen && (
                <div className={isMobile ? 'absolute end-full top-0 z-50 flex flex-col bg-neutral-800/90 text-xs whitespace-nowrap' : 'absolute end-0 top-full mt-2 z-50 w-max bg-neutral-800/80 border border-white rounded-md overflow-hidden shadow-lg'}>
                    {/* Desktop:   absolute right-0 top-full mt-2 z-50 bg-neutral-800/80 border border-blue-500 rounded-md overflow-hidden shadow-lg */}
                    {/* Mobile:    absolute right-full top-0 z-50 flex flex-col bg-neutral-800/90 text-xs text-blue-200 whitespace-nowrap */}
                    <button
                        type="button"
                        onClick={() => {
                            i18n.changeLanguage('es');
                            select();
                        }}
                        className="flex text-white items-center gap-2 w-full px-4 py-2 whitespace-nowrap hover:bg-neutral-800"
                    >
                        🇪🇸 {t('language.spanish')}
                    </button>
                    <button
                        type="button"
                        onClick={() => {
                            i18n.changeLanguage('en');
                            select();
                        }}
                        className="flex text-white items-center gap-2 w-full px-4 py-2 whitespace-nowrap hover:bg-neutral-800"
                    >
                        🇬🇧 {t('language.english')}
                    </button>
                    <button
                        type="button"
                        onClick={() => {
                            i18n.changeLanguage('ar');
                            select();
                        }}
                        className="flex text-white items-start gap-2 w-full px-4 py-2 hover:bg-neutral-800"
                    >
                        🇸🇦 {t('language.arabic')}
                    </button>
                </div>
            )}

        </div>

    );
}

export default Language;

