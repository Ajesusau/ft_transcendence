import React,{ useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import Footer from '../components/Footer.tsx';
import { PiAvocadoFill } from "react-icons/pi";
import { MdArrowForward } from "react-icons/md";

const handleCodeChange = (value: string, index: number) => {
    if (!/^\d?$/.test(value)) return; // solo dígitos
    const newCode = [...code];
    newCode[index] = value;
    setCode(newCode);
    // avanzar al siguiente input automáticamente
    if (value && index < 5) {
        document.getElementById(`code-${index + 1}`)?.focus();
    }
};

const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>, index: number) => {
    if (e.key === 'Backspace' && !code[index] && index > 0) {
        document.getElementById(`code-${index - 1}`)?.focus();
    }
};

export default function TWOFAPage() {

    const { login } = useAuth();
    const [code, setCode] = useState<string[]>(Array(6).fill(''));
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
                setEmail('');
                setPassword('');
                setIsLoading(false);
                const errorData = await response.json();
                throw new Error(errorData.message || 'Incorrect email or password');
            }
            const data = await response.json();
            console.log('Login success:', data);
            login(data.token);
            navigate('/home');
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
            <div className="bg-custom flex-1">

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
                            Confirm your account
                        </h1>
                        <p className="m-2 text-center text-white text-sm">
                            We sent a code to your 2FA authenticator app
                        </p>
                    </div>

                    <div className="mb-2 w-full">
                        <div className="flex gap-2 justify-center mt-1">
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
                                    className="p-2 w-10 bg-none border border-white rounded-sm text-center text-xs text-gray-200"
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
                        {isLoading ? 'Loading...' : 'Continue'}
                        <MdArrowForward className="ml-2 text-white text-xl"/>
                    </button>

                </form>

            </div>

            <Footer />
        </div>
    );
}