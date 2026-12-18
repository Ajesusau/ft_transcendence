import React,{ useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTranslation } from "react-i18next";
import Footer from '../components/Footer.tsx';
import Language from "../components/Language.tsx";
import { PiAvocadoFill } from "react-icons/pi";
import { Si42 } from "react-icons/si";
import { TfiLayoutLineSolid } from "react-icons/tfi";

export default function RegisterForm() {
    const { t } = useTranslation();
    const oauthRedirect = "https://api.intra.42.fr/oauth/authorize?client_id=u-s4t2ud-de936421813c9a26c3942f0dc7ddbc9f783f60e7aa08065efd4c1f664936510b&redirect_uri=https%3A%2F%2Flocalhost%2Fuser%2Fauth%2F42%2Fcallback&response_type=code";
    const [name, setName] = useState<string>('');
	const [username, setUsername] = useState<string>('');
    const [email, setEmail] = useState<string>('');
    const [password, setPassword] = useState<string>('');
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>('');

    const navigate = useNavigate();

    const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        setIsLoading(true);
        setErrorMessage('');

        try {
            const response = await fetch('/user/auth/register', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({ name, username, email, password }),
            });
            if (!response.ok) {
                setName('');
                setUsername('');
                setEmail('');
                setPassword('');
                setIsLoading(false);
                const errorData = await response.json();
                if (response.status == 409){
                    throw new Error('This email already exists');
                }
                else{
                    throw new Error(errorData.message);
                    //throw new Error('Invalid data');
                }
            }
            const data = await response.json();
            //console.log('Register success:', data);
            navigate('/');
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
                        {t('register.title')}
                    </h1>
                </div>

                <div className="mb-2 w-full">
                    <label htmlFor="name" className="text-sm font-medium text-white text-left">
                        {t('common.name')}
                    </label>
                    <input
                        id="name"
                        type="text"
                        dir="auto"
                        value={name}
                        placeholder={t('register.namePlaceholder')}
                        onChange={(e: React.ChangeEvent<HTMLInputElement>) => setName(e.target.value)}
                        className="p-2 w-full bg-none border border-white rounded-sm text-center text-xs text-gray-200"
                        required
                    />
                </div>

                <div className="mb-2 w-full">
                    <label htmlFor="username" className="text-sm font-medium text-white text-left">
                        {t('common.username')}
                    </label>
                    <input
                        id="username"
                        type="username"
                        dir="auto"
                        value={username}
                        placeholder={t('register.usernamePlaceholder')}
                        onChange={(e: React.ChangeEvent<HTMLInputElement>) => setUsername(e.target.value)}
                        className="p-2 w-full bg-none border border-white rounded-sm text-center text-xs text-gray-200"
                        required
                    />
                </div>

                <div className="mb-2 w-full">
                    <label htmlFor="email" className="text-sm font-medium text-white text-left">
                        {t('common.email')}
                    </label>
                    <input
                        id="email"
                        type="email"
                        dir="ltr"
                        value={email}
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

                <button
                    type="submit"
                    disabled={isLoading}
                    className="button-custom bg-lime-600/80 text-gray-200 hover:bg-gray-300 hover:text-lime-600">
                    {isLoading ? t('common.loading') : t('loginRegister.signUp')}
                </button>

                <div className="flex flex-cols text-center text-gray-300 text-xs">
                    <TfiLayoutLineSolid className="mr-2"/> {t('loginRegister.separator')} <TfiLayoutLineSolid className="ml-2"/>
                </div>

                <button
                    type="button"
                    onClick={() => { window.location.href = oauthRedirect; }}
                    className="button-custom border border-lime-600 text-lime-600 hover:bg-gray-300">
                    {t('register.42Oauth')} <Si42 className="ml-2"/>
                </button>

            </form>

        </div>

        <Footer />
    </div>
    );
}