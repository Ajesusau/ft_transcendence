import React,{ useState } from 'react'
import { useNavigate } from 'react-router-dom'

export default function InitPage() {

    const navigate = useNavigate();
    function toLogin(): void {
        navigate('/login');
    }

    function toregistration(): void {
        navigate('/register');
    }

    return (
        <div className="bg-[url(../public/pelotas-login.jpg)] bg-cover flex items-center justify-center min-h-screen font-mono">

            <div className="flex flex-col items-center">
                <div className="m-2 text-white text-5xl font-bold text-shadow-lg text-shadow-black">
                    WELCOME TO TRANSCENDENCITOS
                </div>

                <div className="flex flex-col p-4 m-2 max-w-md bg-neutral-800/70 border-none rounded-lg items-center justify-center min-v-screen">
                    <h1 className="m-2 text-2xl text-center text-white font-bold">What do you want to do?</h1>

                    <div className="m-2">
                        <button
							onClick={toLogin}
                            className="p-2 w-full rounded-sm border-black bg-lime-600 hover:bg-gray-300 text-white font-semibold">
                            LOG IN
                        </button>
                    </div>

                    <div className="m-2">
                        <button
							onClick={toregistration}
                            className="p-2 w-full rounded-sm border-black bg-lime-600 hover:bg-gray-300 text-white font-semibold">
                            REGISTER
                        </button>
                    </div>

                </div>
			</div>
        </div>
    );
}