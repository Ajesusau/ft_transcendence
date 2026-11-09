import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next';

export default function InitPage() {

    const navigate = useNavigate();
    const { t } = useTranslation();
    function toLogin(): void {
        navigate('/login');
    }

    function toregistration(): void {
        navigate('/register');
    }

    return (
        <div className="bg-[url(../public/pelotas-login.jpg)] bg-cover flex items-center justify-center min-h-screen font-mono">

            <div className="flex flex-col items-center">
                <div className="m-2 text-white text-5xl font-bold text-shadow-lg text-shadow-black">
                    {t('init.title')}
                </div>

                <div className="flex flex-col p-4 m-2 max-w-md bg-neutral-800/70 border-none rounded-lg items-center justify-center min-v-screen">
                    <h1 className="m-2 text-2xl text-center text-white font-bold">{t('init.question')}</h1>

                    <div className="m-2">
                        <button
							onClick={toLogin}
                            className="p-2 w-full rounded-sm border-black bg-lime-600 hover:bg-gray-300 text-white font-semibold">
                            {t('init.login')}
                        </button>
                    </div>

                    <div className="m-2">
                        <button
							onClick={toregistration}
                            className="p-2 w-full rounded-sm border-black bg-lime-600 hover:bg-gray-300 text-white font-semibold">
                            {t('init.register')}
                        </button>
                    </div>

                </div>
			</div>
        </div>
    );
}