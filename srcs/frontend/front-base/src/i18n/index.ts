import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';
import en from './locales/en.json';
import es from './locales/es.json';
import fr from './locales/fr.json';

export const supportedLanguages = ['es', 'en', 'fr'] as const;
export type SupportedLanguage = (typeof supportedLanguages)[number];

export const defaultLanguage: SupportedLanguage = 'es';
export const languageStorageKey = 'transcendencitos-language';

function getInitialLanguage(): SupportedLanguage {
    const storedLanguage = localStorage.getItem(languageStorageKey);

    return storedLanguage && supportedLanguages.includes(storedLanguage as SupportedLanguage)
        ? (storedLanguage as SupportedLanguage)
        : defaultLanguage;
}

void i18n
    .use(initReactI18next)
    .init({
        resources: {
            en: { translation: en },
            es: { translation: es },
            fr: { translation: fr },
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
    document.documentElement.lang = selectedLanguage;
    document.documentElement.dir = 'ltr';
});

export default i18n;
