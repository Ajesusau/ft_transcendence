import React,{ useState, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useTranslation } from "react-i18next";
import { useAuth } from '../hooks/useAuth';
import Footer from '../components/Footer.tsx';
import Language from "../components/Language.tsx";
import { PiAvocadoFill } from "react-icons/pi";
import { MdArrowForward } from "react-icons/md";

export default function TWOFAPage() {
    const { t } = useTranslation();
    const { login } = useAuth();
    const [code, setCode] = useState<string[]>(Array(6).fill(''));
    const location = useLocation();
    const tempToken = location.state?.token as string;
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>('');

    const navigate = useNavigate();

    useEffect(() => {
        if (!tempToken) {
            navigate('/', {
                replace: true,
                state: { errorKey: 'twoFA.errors.sessionExpired' }
            });
        }
    }, [tempToken, navigate]);

    const handleCodeChange = (value: string, index: number) => {
        if (!/^\d?$/.test(value)) return; // Solo nums
        const newCode = [...code];
        newCode[index] = value;
        setCode(newCode);
        if (value && index < 5) {
            document.getElementById(`code-${index + 1}`)?.focus();
        }
    };

    const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>, index: number) => {
        if (e.key === 'Backspace' && !code[index] && index > 0) {
            document.getElementById(`code-${index - 1}`)?.focus();
        }
    };

    const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        if (!tempToken) {
            setErrorMessage(t('twoFA.errors.sessionExpired'));
            return;
        }
        setIsLoading(true);
        setErrorMessage('');
        const fullCode = code.join('');

        try {
            const response = await fetch('/user/auth/verify-2fa', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${tempToken}`
                },
                body: JSON.stringify({ code: parseInt(fullCode,10) }),
            });
            if (!response.ok) {
                setCode(Array(6).fill(''));
                setIsLoading(false);
                //const errorData = await response.json();
                //throw new Error(errorData.message);
                if (response.status === 401){
                    throw new Error(t('errors.invalidCredentials'));
                }
                else{
                    throw new Error(t('errors.unauthorized'));
                }
            }
            const data = await response.json();
            //console.log('Auth success:', data);
            login(data.token);
            navigate('/home');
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
                    onSubmit={handleSubmit}
                    className="login-box"
                >

                    <div className="m-2 flex items-center text-black text-l font-bold text-shadow-lime-600 text-shadow-lg">
                        <PiAvocadoFill className="me-2"/>
                        Transcendencitos
                    </div>

                    <div>
                        <h1 className="m-2 text-2xl text-center text-white font-bold">
                            {t('twoFA.confirmAccount')}
                        </h1>
                        <p className="m-2 text-center text-white text-sm">
                            {t('twoFA.sendCode')}
                        </p>
                    </div>

                    <div className="mb-2 w-full">
                        <div dir="ltr" className="flex gap-2 justify-center mt-1">
                            {code.map((digit, index) => (
                                <input
                                    key={index}
                                    id={`code-${index}`}
                                    type="text"
                                    inputMode="numeric"
                                    maxLength={1}
                                    value={digit}
                                    onChange={(e: React.ChangeEvent<HTMLInputElement>) =>
                                        handleCodeChange(e.target.value, index)
                                    }
                                    onKeyDown={(e: React.KeyboardEvent<HTMLInputElement>) =>
                                        handleKeyDown(e, index)
                                    }
                                    className="p-2 w-8 bg-none border border-white/20 rounded-sm text-center text-xs text-gray-200"
                                    required
                                />
                            ))}
                        </div>
                    </div>

                    {errorMessage && (
                        <p className="text-sm text-red-500 text-center">{errorMessage}</p>
                    )}

                    <button
                        type="submit"
                        disabled={isLoading}
                        className="button-custom bg-lime-600/80 text-gray-200 hover:bg-gray-300 hover:text-lime-600">
                        {isLoading ? t('common.loading') : t('common.continue')}
                        <MdArrowForward className="ms-2 text-white text-xl rtl:rotate-180"/>
                    </button>

                </form>

            </div>

            <Footer />
        </div>
    );
}