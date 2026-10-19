//import React,{ useState } from 'react'
//import { useNavigate } from 'react-router-dom'
//import './components/loginButton.tsx'
import InitButton from "../components/InitButton.tsx";


export default function HomePage() {

    return (
        <div className="bg-custom">
            <div className="m-2 text-white text-5xl font-bold text-shadow-lg text-shadow-black">
                HOME PAGE
                <InitButton
                    text="hola"
                    page="/login"
                />
            </div>
        </div>
    );
}
