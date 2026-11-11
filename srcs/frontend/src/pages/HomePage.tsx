import React,{ useState } from 'react'
// import { useNavigate } from 'react-router-dom'
//import './components/loginButton.tsx'
import Header from '../components/Header.tsx';
import Footer from '../components/Footer.tsx';
import InitButton from "../components/InitButton.tsx";


export default function HomePage() {

    return (
    <div className="bg-[url(../../public/xp.jpeg)] bg-cover flex flex-col min-h-screen">
        <Header />
        <div className="flex flex-1 items-center justify-center font-mono flex-1">
            <div style={{ background: 'radial-gradient(circle, black 0%, transparent 65%)' }}
                 className="rounded-full p-16"
            >
                <img
                    src="../../public/pelota3d.gif"
                    alt="Pelota de tenis 3D"
                    className="w-100 h-100 object-contain"
                />
            </div>
        </div>
        <Footer />
    </div>
    );
}
