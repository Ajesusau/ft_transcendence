import React,{ useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from "react-i18next";
import Footer from '../components/Footer.tsx';
import Language from "../components/Language.tsx";
import { PiAvocadoFill } from "react-icons/pi";
import { FaGoogle } from "react-icons/fa";
import { TfiLayoutLineSolid } from "react-icons/tfi";

export default function LoginForm() {
    const { t } = useTranslation();
    const { login } = useAuth();
    const [email, setEmail] = useState<string>('');
    const [password, setPassword] = useState<string>('');
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>('');

    const navigate = useNavigate();
    const location = useLocation();

    useEffect(() => {
        const redirectedError = location.state?.error as string | undefined;
        if (redirectedError) {
            setErrorMessage(redirectedError);
            navigate(location.pathname, { replace: true, state: null });
        }
    }, [location.state, location.pathname, navigate]);

    const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        setIsLoading(true);
        setErrorMessage('');

        try {
            const response = await fetch('/user/auth/login', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({ email, password }),
            });
            if (!response.ok) {
                setEmail('');
                setPassword('');
                setIsLoading(false);
                // const errorData = await response.json();
                //if (response.status === 401) {
                throw new Error('Incorrect email or password');
                //}
            }
            const data = await response.json();
            //console.log('Login success:', data);
            //console.log(data);
            if (data.status === 'COMPLETED') {
                login(data.token);
                navigate('/home');
            }
            else if (data.status === '2FA_REQUIRED') {
                navigate('/2fa', {state: { token: data.token } });
            }
        }
        catch (error) {
            setErrorMessage(error instanceof Error ? error.message : 'Connection error');
        }
        finally {
            setIsLoading(false);
        }
    }

    return (
    <div className="flex flex-col min-h-screen">
        <div className="bg-custom flex-1 relative">

            <div className="absolute top-4 right-6 z-50 border-none rounded-lg bg-neutral-800/70">
                <div className="hidden md:flex text-xs">
                    <Language variant="desktop" />
                </div>
                <div className="md:hidden text-xs">
                    <Language variant="desktop" />
                </div>
            </div>

            <form
                onSubmit={handleSubmit}
                className="login-box"
            >

                <div className="m-2 flex items-center text-black text-l font-bold text-shadow-lime-600 text-shadow-lg">
                    <PiAvocadoFill className="mr-2"/>
                    Transcendencitos
                </div>

                <div>
                    <h1 className="m-2 text-2xl text-center text-white font-bold">
                        {t('login.title')}
                    </h1>
                    <p className="m-2 text-center text-white text-xs italic">
                        {t('login.description')}
                    </p>
                </div>

                <div className="mb-2 w-full">
                    <label htmlFor="email" className="text-sm font-medium text-white text-left">
                        {t('common.email')}
                    </label>
                    <input
                        id="email"
                        type="email"
                        value={email}
                        dir="ltr"
                        placeholder={t('loginRegister.emailPlaceholder')}
                        onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
                        className="p-2 w-full bg-none border border-white rounded-sm text-center text-xs text-gray-200"
                        required
                    />
                </div>

                <div className="mb-2 w-full">
                    <label htmlFor="password" className="text-sm font-medium text-white text-left">
                        {t('common.password')}
                    </label>
                    <input
                        id="password"
                        type="password"
                        dir="ltr"
                        value={password}
                        placeholder={t('loginRegister.passwordPlaceholder')}
                        onChange={(e: React.ChangeEvent<HTMLInputElement>) => setPassword(e.target.value)}
                        className="p-2 w-full bg-none border border-white rounded-sm text-center text-xs text-gray-200"
                        required
                    />
                </div>

                {errorMessage && (
                    <p className="text-sm text-red-500 text-center">{errorMessage}</p>
                )}

                <div className="m-2 w-full text-right">
                    <button
                        type="button"
                        onClick={() => navigate('/reset-password')}
                        className="text-xs font-medium text-lime-600 text-right"
                    >
                        {t('login.forgotPassword')}
                    </button>
                </div>

                <button
                    type="submit"
                    disabled={isLoading}
                    className="button-custom bg-lime-600/80 text-gray-200 hover:bg-gray-300 hover:text-lime-600">
                    {isLoading ? t('common.loading') : t('login.submit')}
                </button>

                <div className="flex flex-cols text-center text-gray-300 text-xs">
                    <TfiLayoutLineSolid className="mr-2"/> {t('loginRegister.separator')} <TfiLayoutLineSolid className="ml-2"/>
                </div>

                <button
                    className="button-custom border border-lime-600 text-lime-600 hover:bg-gray-300">
                    <FaGoogle className="mr-2"/> {t('login.googleOauth')}
                </button>

                <div className="mt-2 text-center text-white text-sm">
                    {t('login.noAccount')}
                    <button
                        type="button"
                        onClick={() => navigate('/register')}
                        className="ml-2 text-lime-600 hover:underline font-semibold"
                    >
                        {t('loginRegister.signUp')}
                    </button>
                </div>

            </form>

        </div>

        <Footer />
    </div>
    );
}