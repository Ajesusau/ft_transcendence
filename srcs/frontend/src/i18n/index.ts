import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import en from './locales/en.json';
import es from './locales/es.json';
import ar from './locales/ar.json';

export const supportedLanguages = ['es', 'en', 'ar'] as const;
export type SupportedLanguage = (typeof supportedLanguages)[number];

export const defaultLanguage: SupportedLanguage = 'es';
export const languageStorageKey = 'transcendencitos-language';
export const rtlLanguages = ['ar'] as const;

export function isRtlLanguage(language: string): boolean {
    return rtlLanguages.includes(language as (typeof rtlLanguages)[number]);
}

export function setDocumentDirection(language: string): void {
    document.documentElement.lang = language;
    document.documentElement.dir = isRtlLanguage(language) ? 'rtl' : 'ltr';
}

function getInitialLanguage(): SupportedLanguage {
    const storedLanguage = localStorage.getItem(languageStorageKey);

    return storedLanguage && supportedLanguages.includes(storedLanguage as SupportedLanguage)
        ? (storedLanguage as SupportedLanguage)
        : defaultLanguage;
}

const initialLanguage = getInitialLanguage();
setDocumentDirection(initialLanguage);

void i18n
    .use(initReactI18next)
    .init({
        showSupportNotice: false,
        resources: {
            en: { translation: en },
            es: { translation: es },
            ar: { translation: ar },
        },
        lng: getInitialLanguage(),
        fallbackLng: defaultLanguage,
        interpolation: {
            escapeValue: false,
        },
    });

i18n.on('languageChanged', (language) => {
    const selectedLanguage = supportedLanguages.includes(language as SupportedLanguage)
        ? (language as SupportedLanguage)
        : defaultLanguage;

    localStorage.setItem(languageStorageKey, selectedLanguage);
    setDocumentDirection(selectedLanguage);
});

export default i18n;
