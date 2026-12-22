import React,{ useState } from 'react';
import { useTranslation } from "react-i18next";
import Footer from '../components/Footer.tsx';
import Language from "../components/Language.tsx";

export default function ResetPasswordPage() {
    const { t, i18n } = useTranslation();
    const [email, setEmail] = useState<string>('');
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>('');
    const [message, setMessage] = useState<string>('');

    const handleEmail = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        setIsLoading(true);
        setErrorMessage('');
        setMessage('');

        try {
            const response = await fetch('/user/auth/forgot-password', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({ email }),
            });
            if (!response.ok) {
                setEmail('');
                setIsLoading(false);
                if (response.status === 400) {
                    throw new Error(t('errors.incorrectEmail'));
                }
                throw new Error(t('errors.connectionError'));
            }
            setEmail('');
            setMessage(t('reset.go2Email'));
        }
        catch (error) {
            setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsLoading(false);
        }
    }

    return (
        <div className="flex flex-col min-h-screen">
            <div className="bg-custom flex-1 relative">

                <div className="absolute top-4 end-6 z-50 border-none rounded-lg bg-neutral-800/70">
                    <div className="hidden md:flex text-xs">
                        <Language variant="desktop" />
                    </div>
                    <div className="md:hidden text-xs">
                        <Language variant="desktop" />
                    </div>
                </div>

                <form
                    onSubmit={handleEmail}
                    className="login-box"
                >

                    <div className="m-2 flex items-center text-black text-l font-bold text-shadow-lime-600 text-shadow-lg">
                        Transcendencitos
                    </div>

                    <div>
                        <h1 className="m-2 text-2xl text-center text-white font-bold">
                            {t('reset.title')}
                        </h1>
                        <p className="m-2 text-center text-white text-md">
                            {t('reset.description1')}
                        </p>
                        <p className="m-2 text-center text-white text-md">
                            {t('reset.description2')}
                        </p>
                    </div>

                    <div className="mb-2 w-full">
                        <input
                            id="email"
                            type="email"
                            dir={email ? 'ltr' : i18n.dir()}
                            value={email}
                            placeholder={t('loginRegister.emailPlaceholder')}
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
                            className="p-2 w-full bg-none border border-white rounded-sm text-center text-xs text-gray-200"
                            required
                        />
                    </div>

                    {message && (
                        <div className="m-2 bg-red-800 w-full rounded-lg">
                            <p className="text-lg text-white text-center font-bold animate-pulse [animation-duration:0.5s]">
                                {message}
                            </p>
                        </div>
                    )}

                    {errorMessage && (
                        <p className="text-sm text-red-500 text-center">{errorMessage}</p>
                    )}

                    <button
                        type="submit"
                        disabled={isLoading}
                        className="button-custom bg-lime-600/80 text-gray-200 hover:bg-gray-300 hover:text-lime-600">
                        {isLoading ? t('common.loading') : t('reset.sendEmail')}
                    </button>

                </form>

            </div>

            <Footer />
        </div>
    );
}
