import { useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import Footer from '../components/Footer';
import Language from "../components/Language.tsx";

export default function PrivacyPage() {
    const { t } = useTranslation();
    const navigate = useNavigate();

    return (
        <div className="relative flex flex-col min-h-screen bg-neutral-950 text-gray-300 font-mono">

            <div className="absolute top-4 end-6 z-50 border-none rounded-lg bg-neutral-800/70">
                <div className="flex text-xs">
                    <Language variant="desktop" />
                </div>
            </div>

            <main className="flex-1 w-full max-w-3xl mx-auto px-6 py-12">

                <button
                    type="button"
                    onClick={() => navigate(-1)}
                    className="mb-8 text-lime-600 hover:underline text-sm"
                >
                    <span className="inline-block rtl:rotate-180 me-2">←</span>
                    {t('privacyPolicy.back')}
                </button>

                <h1 className="text-3xl font-bold text-white mb-2">{t('privacyPolicy.title')}</h1>
                <p className="text-xs text-gray-500 mb-8">{t('privacyPolicy.lastUpdated')} {new Date().getFullYear()}</p>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">{t('privacyPolicy.s1Title')}</h2>
                    <p className="text-sm leading-relaxed">
                        {t('privacyPolicy.s1Body')}
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">{t('privacyPolicy.s2Title')}</h2>
                    <ul className="list-disc list-inside text-sm space-y-1">
                        <li><span className="text-white">{t('privacyPolicy.s2AccountLabel')}</span> {t('privacyPolicy.s2AccountText')}</li>
                        <li><span className="text-white">{t('privacyPolicy.s2ActivityLabel')}</span> {t('privacyPolicy.s2ActivityText')}</li>
                        <li><span className="text-white">{t('privacyPolicy.s2TechnicalLabel')}</span> {t('privacyPolicy.s2TechnicalText')}</li>
                        <li><span className="text-white">{t('privacyPolicy.s2OauthLabel')}</span> {t('privacyPolicy.s2OauthText')}</li>
                    </ul>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">{t('privacyPolicy.s3Title')}</h2>
                    <ul className="list-disc list-inside text-sm space-y-1">
                        <li>{t('privacyPolicy.s3Item1')}</li>
                        <li>{t('privacyPolicy.s3Item2')}</li>
                        <li>{t('privacyPolicy.s3Item3')}</li>
                        <li>{t('privacyPolicy.s3Item4')}</li>
                        <li>{t('privacyPolicy.s3Item5')}</li>
                    </ul>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">{t('privacyPolicy.s4Title')}</h2>
                    <p className="text-sm leading-relaxed">
                        {t('privacyPolicy.s4Body')}
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">{t('privacyPolicy.s5Title')}</h2>
                    <p className="text-sm leading-relaxed">
                        {t('privacyPolicy.s5Body')}
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">{t('privacyPolicy.s6Title')}</h2>
                    <p className="text-sm leading-relaxed mb-2">{t('privacyPolicy.s6Intro')}</p>
                    <ul className="list-disc list-inside text-sm space-y-1">
                        <li><span className="text-white">{t('privacyPolicy.s6AccessLabel')}</span> {t('privacyPolicy.s6AccessText')}</li>
                        <li><span className="text-white">{t('privacyPolicy.s6RectifyLabel')}</span> {t('privacyPolicy.s6RectifyText')}</li>
                        <li><span className="text-white">{t('privacyPolicy.s6EraseLabel')}</span> {t('privacyPolicy.s6EraseText')}</li>
                    </ul>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">{t('privacyPolicy.s7Title')}</h2>
                    <p className="text-sm leading-relaxed">
                        {t('privacyPolicy.s7Body')}
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">{t('privacyPolicy.s8Title')}</h2>
                    <p className="text-sm leading-relaxed">
                        {t('privacyPolicy.s8Body')}
                    </p>
                </section>

            </main>

            <Footer />
        </div>
    );
}