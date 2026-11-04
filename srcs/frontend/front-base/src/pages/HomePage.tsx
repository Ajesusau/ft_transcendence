//import React,{ useState } from 'react'
//import { useNavigate } from 'react-router-dom'
//import './components/loginButton.tsx'
import Footer from '../components/Footer.tsx';
import InitButton from "../components/InitButton.tsx";


export default function HomePage() {

    return (
    <div className="flex flex-col min-h-screen">
        <div className="bg-white items-center justify-center font-mono flex-1">
            <div className="m-2 text-white text-5xl font-bold text-shadow-lg text-shadow-black">
                HOME PAGE
                <img src="../../public/pelota3d.gif" alt="Pelota de tenis 3D" />
            </div>
        </div>
        <Footer />
    </div>
    );
}
