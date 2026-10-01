import React,{ useState } from 'react'

export default function LoginForm() {

    const [email, setEmail] = useState<string>('');
    const [password, setPassword] = useState<string>('');
    console.log("Email: ", email); // BORRAR
    console.log("Password: ", password); // BORRAR

    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>('');

    const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        setIsLoading(true);
        setErrorMessage('');

        try {
            const response = await fetch('https://tu-backend.com/api/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ email, password }),
            });
            if (!response.ok) {
                throw new Error('Incorrect email or password');
            }
            const data = await response.json();
            console.log('Login success:', data);
        }
        catch (error) {
            setErrorMessage(error instanceof Error ? error.message : 'Connexion error');
        }
    }

    return (
        <div className="bg-[url(../public/pelotas-login.jpg)] bg-cover flex items-center justify-center min-h-screen font-mono text-black">

            <div className="grid">
                <div className="m-2 text-white text-5xl font-bold text-shadow-lg text-shadow-black">
                    TRANSCENDENCITOS
                </div>

                <form
                    onSubmit={handleSubmit}
                    className="p-4 m-2 bg-neutral-800/70 border-none rounded-lg items-center justify-center text-center"
                >
                    <div>
                        <h1 className="m-2 text-2xl text-white font-bold">Welcome back</h1>
                        <p className="m-2 text-white italic">Please enter your details</p>
                    </div>

                    {errorMessage && (
                        <p className="text-sm text-red-500 text-center">{errorMessage}</p>
                    )}

                    <div className="m-2">
                        <label htmlFor="email" className="text-sm font-medium text-white text-left">
                            Email address
                        </label>
                        <input
                            id="email"
                            type="email"
                            value={email}
                            placeholder="Email address"
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
                            className="p-2 w-full text-center bg-white border-none rounded-sm text-black"
                            required
                        />
                    </div>

                    <div className="m-2">
                        <label htmlFor="password" className="text-sm font-medium text-white text-left">
                            Password
                        </label>
                        <input
                            id="password"
                            type="password"
                            value={password}
                            placeholder="Password"
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setPassword(e.target.value)}
                            className="p-2 w-full text-center bg-white border-none rounded-sm text-black"
                            required
                        />
                    </div>

                    <div className="m-2">
                        <button
                            type="submit"
                            disabled={isLoading}
                            className="p-2 h- w-full rounded-sm border-black bg-lime-600 hover:bg-gray-300 text-gray-200  font-semibold">
                            {isLoading ? 'Loading...' : 'SIGN IN'}
                        </button>
                    </div>

                    <div className="m-2">
                        <button
                            className="p-2 w-full rounded-sm border-black bg-lime-600/30 hover:bg-gray-300 text-gray-400 font-semibold">
                            Sign in with OAuth
                        </button>
                    </div>

                </form>
            </div>
        </div>
    );
}