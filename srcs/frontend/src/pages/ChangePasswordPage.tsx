import React,{ useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useTranslation } from "react-i18next";
import Footer from '../components/Footer.tsx';
import Language from "../components/Language.tsx";

export default function ChangePasswordPage() {
    const { t } = useTranslation();
    const [searchParams] = useSearchParams();
    const token = searchParams.get('token');
    const [password, setPassword] = useState<string>('');
    const [repeatPassword, setRepeatPassword] = useState<string>('');
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>('');

    const navigate = useNavigate();

    const handleReset = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        setIsLoading(true);
        setErrorMessage('');

        if (password !== repeatPassword) {
            setPassword('');
            setRepeatPassword('');
            setErrorMessage(t('errors.unequalPasswords'));
            setIsLoading(false);
        }
        else {
            try {
                setErrorMessage('');
                const response = await fetch('/user/auth/reset-password', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify({ token, newPassword: password }),
                });
                if (!response.ok) {
                    setPassword('');
                    setRepeatPassword('');
                    setIsLoading(false);
                    // const errorData = await response.json();
                    //if (response.status === 401) {
                    throw new Error(t('errors.resetPasswordFailed'));
                    //}
                }
                setPassword('');
                setRepeatPassword('');
                navigate('/');
            }
            catch (error) {
                setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
            finally {
                setIsLoading(false);
            }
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
                    onSubmit={handleReset}
                    className="login-box"
                >

                    <div className="m-2 flex items-center text-black text-l font-bold text-shadow-lime-600 text-shadow-lg">
                        Transcendencitos
                    </div>

                    <div>
                        <h1 className="m-2 text-2xl text-center text-white font-bold">
                            {t('reset.change')}
                        </h1>
                    </div>

                    <div className="m-2 w-full justify-start">
                        <p className="text-start text-white text-md">
                            {t('reset.enterPassword')}
                        </p>
                    </div>

                    <div className="mb-2 w-full">
                        <input
                            id="password"
                            type="password"
                            dir="ltr"
                            value={password}
                            placeholder={t('loginRegister.passwordPlaceholder')}
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setPassword(e.target.value)}
                            className="p-2 w-full bg-none border border-white rounded-sm text-center text-xs text-gray-200"
                            minLength={8}
                            maxLength={100}
                            required
                        />
                    </div>

                    <div className="m-2 w-full justify-start">
                        <p className="text-start text-white text-md">
                            {t('reset.repeatPassword')}
                        </p>
                    </div>

                    <div className="mb-2 w-full">
                        <input
                            id="repeatPassword"
                            type="password"
                            dir="ltr"
                            value={repeatPassword}
                            placeholder={t('loginRegister.passwordPlaceholder')}
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setRepeatPassword(e.target.value)}
                            className="p-2 w-full bg-none border border-white rounded-sm text-center text-xs text-gray-200"
                            minLength={8}
                            maxLength={100}
                            required
                        />
                    </div>

                    {errorMessage && (
                        <p className="text-sm text-red-500 text-center">
                            {errorMessage}
                        </p>
                    )}

                    <button
                        type="submit"
                        disabled={isLoading}
                        className="button-custom bg-red-600/80 text-gray-200 hover:bg-gray-300 hover:text-lime-600">
                        {isLoading ? t('common.loading') : t('reset.title')}
                    </button>

                </form>

            </div>

            <Footer />
        </div>
    );
}
