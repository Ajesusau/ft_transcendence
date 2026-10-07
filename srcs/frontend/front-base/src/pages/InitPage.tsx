//import React,{ useState } from 'react'
//import { useNavigate } from 'react-router-dom'

export default function InitPage() {

    //const navigate = useNavigate();
/*
    function toLogin(): void {
        navigate('/login');
    }

    function toregistration(): void {
        navigate('/login');
    }
*/

    return (
        <div className="bg-[url(../public/pelotas-login.jpg)] bg-cover flex items-center justify-center min-h-screen font-mono">

            <div className="grid grid-cols-3 gap-6">
                <div className="m-2 text-white text-5xl font-bold text-shadow-lg text-shadow-black">
                    WELCOME TO TRANSCENDENCITOS
                </div>

                <div className="p-4 m-2 bg-neutral-800/70 border-none rounded-lg items-center justify-center">
                    <h1 className="m-2 text-2xl text-center text-white font-bold">Are you new in town?</h1>

                    <div className="m-2">
                        <button
                            className="p-2 w-full rounded-sm border-black bg-lime-600/30 hover:bg-gray-300 text-gray-400 font-semibold">
                            Yes, accept me pls!
                        </button>
                    </div>

                    <div className="m-2">
                        <button
                            className="p-2 w-full rounded-sm border-black bg-lime-600/30 hover:bg-gray-300 text-gray-400 font-semibold">
                            No my love!
                        </button>
                    </div>

                </div>


            </div>
        </div>
    );
}