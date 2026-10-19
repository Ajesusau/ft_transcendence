import React,{ useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { PiAvocadoFill } from "react-icons/pi";
import { FaGoogle } from "react-icons/fa";

export default function LoginForm() {

    const { login } = useAuth();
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
                throw new Error(errorData.message || 'Incorrect email or password');
            }
            const data = await response.json();
            console.log('Login success:', data);
            {/*setEmail('');
            setPassword('');
            setIsLoading(false);*/}
            setMensaje(`¡Bienvenido! Has iniciado sesión con: ${email}`);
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
        <div className="bg-custom">

            <form
                onSubmit={handleSubmit}
                className="login-box"
            >

                <div className="m-2 flex items-center text-black text-l font-bold text-shadow-lime-600 text-shadow-lg">
                    <PiAvocadoFill className="mr-2"/>
                    Transcendencitos
                </div>

                <div>
                    <h1 className="m-2 text-2xl text-center text-white font-bold">Welcome back</h1>
                    <p className="m-2 text-center text-white text-xs italic">Please enter your details</p>
                </div>


                    <div className="mb-2 w-full">
                        <label htmlFor="email" className="text-sm font-medium text-white text-left">
                            Email
                        </label>
                        <input
                            id="email"
                            type="email"
                            value={email}
                            placeholder="Enter your email address"
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
                            className="p-2 w-full bg-none border border-white rounded-sm text-center text-xs text-black"
                            required
                        />
                    </div>

                    <div className="mb-2 w-full">
                        <label htmlFor="password" className="text-sm font-medium text-white text-left">
                            Password
                        </label>
                        <input
                            id="password"
                            type="password"
                            value={password}
                            placeholder="********"
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setPassword(e.target.value)}
                            className="p-2 w-full bg-none border border-white rounded-sm text-center text-xs text-black"
                            required
                        />
                    </div>


                {errorMessage && (
                    <p className="text-sm text-red-500 text-center">{errorMessage}</p>
                )}

                <div className="m-2 w-full text-right">
                    <button
                        type="button"
                        onClick={() => navigate('/')}
                        className="text-xs font-medium text-lime-600 text-right"
                    >
                        Forgot password?
                    </button>
                </div>

                <button
                    type="submit"
                    disabled={isLoading}
                    className="button-custom bg-lime-600/80 text-gray-200 hover:bg-gray-300 hover:text-lime-600">
                    {isLoading ? 'Loading...' : 'Sign in'}
                </button>

                <button
                    className="button-custom border border-lime-600 text-lime-600 hover:bg-gray-300">
                    <FaGoogle className="mr-2"/> Sign in with Google
                </button>

                <div className="mt-4 text-center text-white text-sm">
                    Don't have an account?
                    <button
                        type="button"
                        onClick={() => navigate('/register')}
                        className="ml-2 text-lime-600 hover:underline font-semibold"
                    >
                        Sign up
                    </button>
                </div>

            </form>

        </div>
    );
}