import React,{ useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next';
import { useAuth } from '../hooks/useAuth';

export default function LoginForm() {

    const { login } = useAuth();
    const { t } = useTranslation();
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
            const response = await fetch('/user/auth/login', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({ email, password }),
            });
            if (!response.ok) {
                const errorData = await response.json();
                const errorKey = errorData.message as string | undefined;
                const translatedError = errorKey && t(`errors.${errorKey}`, {
                    defaultValue: errorKey,
                });
                throw new Error(translatedError || t('common.incorrectEmailOrPassword'));
            }
            const data = await response.json();
            console.log('Login success:', data);
            {/*setEmail('');
            setPassword('');
            setIsLoading(false);*/}
            login(data.token);
            navigate('/home');
        }
        catch (error) {
            setErrorMessage(error instanceof Error ? error.message : t('common.connectionError'));
        }
        finally {
            setIsLoading(false);
        }
    }

    return (
        <div className="bg-[url(../public/pelotas-login.jpg)] bg-cover flex items-center justify-center min-h-screen font-mono">

            <div className="grid">
                <div className="m-2 text-white text-5xl font-bold text-shadow-lg text-shadow-black hover:zoom-100 hover:scale-110 transition-transform duration-300">
                    {t('branding.name')}
                </div>

                <form
                    onSubmit={handleSubmit}
                    className="p-4 m-2 bg-neutral-800/70 border-none rounded-lg items-center justify-center"
                >
                    <div>
                        <h1 className="m-2 text-2xl text-center text-white font-bold">{t('login.title')}</h1>
                        <p className="m-2 text-center text-white italic">{t('login.description')}</p>
                    </div>

                    <div className="m-2">
                        <label htmlFor="email" className="text-sm font-medium text-white text-left">
                            {t('login.email')}
                        </label>
                        <input
                            id="email"
                            type="email"
                            value={email}
                            placeholder={t('login.emailPlaceholder')}
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
                            className="p-2 w-full text-center bg-white border-none rounded-sm text-black"
                            required
                        />
                    </div>

                    <div className="m-2">
                        <label htmlFor="password" className="text-sm font-medium text-white text-left">
                            {t('login.password')}
                        </label>
                        <input
                            id="password"
                            type="password"
                            value={password}
                            placeholder={t('login.passwordPlaceholder')}
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setPassword(e.target.value)}
                            className="p-2 w-full text-center bg-white border-none rounded-sm text-black"
                            required
                        />
                    </div>

                    {errorMessage && (
                        <p className="text-sm text-red-500 text-center">{errorMessage}</p>
                    )}

                    <div className="m-2">
                        <button
                            type="submit"
                            disabled={isLoading}
                            className="p-2 h- w-full rounded-sm border-black bg-lime-600 hover:bg-gray-300 text-gray-200  font-semibold">
                            {isLoading ? t('common.loading') : t('login.submit')}
                        </button>
                    </div>

                    <div className="m-2">
                        <button
                            className="p-2 w-full rounded-sm border-black bg-lime-600/30 hover:bg-gray-300 text-gray-400 font-semibold">
                            {t('login.oauth')}
                        </button>
                    </div>

                </form>
            </div>
        </div>
    );
}