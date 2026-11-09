import { useTranslation } from 'react-i18next';

export default function HomePage() {
    const { t } = useTranslation();

    return (
        <div className="m-2 text-white text-5xl font-bold text-shadow-lg text-shadow-black">
            {t('home.title')}
        </div>
    );
}