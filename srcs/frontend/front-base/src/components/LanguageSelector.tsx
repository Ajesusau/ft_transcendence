import { useTranslation } from 'react-i18next';
import { supportedLanguages, type SupportedLanguage } from '../i18n';

const languageLabels: Record<SupportedLanguage, string> = {
    es: 'Español',
    en: 'English',
    fr: 'Français',
};

export default function LanguageSelector() {
    const { i18n } = useTranslation();

    const handleLanguageChange = (language: SupportedLanguage) => {
        void i18n.changeLanguage(language);
    };

    return (
        <label className="flex items-center gap-2 text-white">
            <span className="sr-only">Language</span>
            <select
                value={i18n.resolvedLanguage ?? 'es'}
                onChange={(event) => handleLanguageChange(event.target.value as SupportedLanguage)}
                className="rounded-sm bg-neutral-800 p-2 text-white"
                aria-label="Language"
            >
                {supportedLanguages.map((language) => (
                    <option key={language} value={language}>
                        {languageLabels[language]}
                    </option>
                ))}
            </select>
        </label>
    );
}
