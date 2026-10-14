import React,{ useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth';

export default function RegisterForm() {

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
                const errorData = await response.json();
                throw new Error(errorData.message || 'Invalid data');
            }
            const data = await response.json();
            console.log('Login success:', data);
            navigate('/login');
        }
        catch (error) {
            setErrorMessage(error instanceof Error ? error.message : 'Connection error');
        }
        finally {
            setIsLoading(false);
        }
    }

    return (
        <div className="bg-[url(../public/pelotas-login.jpg)] bg-cover flex items-center justify-center min-h-screen font-mono">

            <div className="grid">
                <div className="m-2 text-white text-5xl font-bold text-shadow-lg text-shadow-black hover:zoom-100 hover:scale-110 transition-transform duration-300">
                    TRANSCENDENCITOS
                </div>

                <form
                    onSubmit={handleSubmit}
                    className="p-4 m-2 bg-neutral-800/70 border-none rounded-lg items-center justify-center"
                >
                    <div>
                        <h1 className="m-2 text-2xl text-center text-white font-bold">Create Account</h1>
                    </div>

					<div className="m-2 grid grid-cols-3">
                        <label htmlFor="name" className="p-2 text-base font-medium text-white text-right">
                            Name
                        </label>
                        <input
                            id="name"
                            type="text"
                            value={name}
                            placeholder="Enter your name"
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setName(e.target.value)}
                            className="col-span-2 p-2 w-full text-center bg-white border-none rounded-sm text-black"
                            required
                        />
                    </div>

					<div className="m-2 grid grid-cols-3">
                        <label htmlFor="username" className="p-2 text-base font-medium text-white text-right">
                            Username
                        </label>
                        <input
                            id="username"
                            type="username"
                            value={username}
                            placeholder="Choose your username"
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setUsername(e.target.value)}
                            className="col-span-2 p-2 w-full text-center bg-white border-none rounded-sm text-black"
                            required
                        />
                    </div>

                    <div className="m-2 grid grid-cols-3">
                        <label htmlFor="email" className="p-2 text-base font-medium text-white text-right">
                            Email
                        </label>
                        <input
                            id="email"
                            type="email"
                            value={email}
                            placeholder="Enter your email address"
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
                            className="col-span-2 p-2 w-full text-center bg-white border-none rounded-sm text-black"
                            required
                        />
                    </div>

                    <div className="m-2 grid grid-cols-3">
                        <label htmlFor="password" className="p-2 text-base font-medium text-white text-right">
                            Password
                        </label>
                        <input
                            id="password"
                            type="password"
                            value={password}
                            placeholder="********"
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setPassword(e.target.value)}
                            className="col-span-2 p-2 w-full text-center bg-white border-none rounded-sm text-black"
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
                            {isLoading ? 'Loading...' : 'SIGN UP'}
                        </button>
                    </div>

                    <div className="m-2">
                        <button
                            className="p-2 w-full rounded-sm border-black bg-lime-600/30 hover:bg-gray-300 text-gray-400 font-semibold">
                            Register with OAuth
                        </button>
                    </div>

                </form>
            </div>
        </div>
    );
}