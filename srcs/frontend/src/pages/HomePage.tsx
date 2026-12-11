import React,{ useState } from 'react'
// import { useNavigate } from 'react-router-dom'
import Header from '../components/Header.tsx';
import Footer from '../components/Footer.tsx';
import TournamentPanel from "../components/TournamentPanel.tsx";
import ChatPanel from "../components/ChatPanel.tsx";
//import InitButton from "../components/InitButton.tsx";

type OpenPanel = 'tournaments' | 'chat' | null;

export default function HomePage() {
    const [openPanel, setOpenPanel] = useState<OpenPanel>(null);

    const closePanel = () => setOpenPanel(null);

    return (
    <div className="bg-[url(../../public/xp.jpeg)] bg-cover flex flex-col min-h-screen">
        <Header />

        <main className="relative flex flex-1 flex-col font-mono px-4 py-6">

            {/* DESKTOP */}
            <div className="hidden md:grid md:grid-cols-[minmax(220px,1fr)_auto_minmax(220px,1fr)] items-center gap-6 flex-1 max-w-7xl mx-auto w-full">
                <TournamentPanel />

                <div
                    style={{ background: 'radial-gradient(circle, black 0%, transparent 65%)' }}
                    className="rounded-full p-10 justify-self-center"
                >
                    <img
                        src="../../public/pelota3d.gif"
                        className="w-72 h-72 object-contain"
                    />
                </div>

                <ChatPanel />
            </div>

            {/* MOBILE */}
            <div className="md:hidden flex flex-1 flex-col items-center justify-center gap-8">
                <div
                    style={{ background: 'radial-gradient(circle, black 0%, transparent 65%)' }}
                    className="rounded-full p-10"
                >
                    <img
                        src="../../public/pelota3d.gif"
                        className="w-56 h-56 object-contain"
                    />
                </div>

                {/* Torunaments */}
                <button
                    type="button"
                    onClick={() => setOpenPanel('tournaments')}
                    className="cursor-pointer hover:opacity-50 transition-opacity"
                >
                    <img
                        src="../../public/pelota3d.gif"
                        className="w-40 h-28 object-cover rounded-lg border-2 border-lime-600/60 shadow-lg"
                    />
                </button>
            </div>

            {/* Botón chat (solo móvil) */}
            <button
                type="button"
                onClick={() => setOpenPanel('chat')}
                className="md:hidden fixed bottom-15 right-5 z-30 w-20 h-20 rounded-lg bg-none border-none text-5xl hover:opacity-50 cursor-pointer"
            >
                💬
            </button>

            {openPanel !== null && (
                <div
                    className="md:hidden fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
                    onClick={closePanel}
                >
                    <div
                        className="relative w-full max-w-md max-h-[80vh] overflow-auto bg-neutral-900 border border-lime-600/50 rounded-xl shadow-2xl p-4"
                        onClick={(e) => e.stopPropagation()}
                    >
                        <button
                            type="button"
                            onClick={closePanel}
                            className="absolute top-3 right-3 w-8 h-8 flex items-center justify-center text-gray-300 hover:text-lime-400 text-xl font-bold cursor-pointer"
                            aria-label="Cerrar"
                        >
                            ×
                        </button>

                        <div className="pt-6">
                            {openPanel === 'tournaments' && <TournamentPanel />}
                            {openPanel === 'chat' && <ChatPanel />}
                        </div>
                    </div>
                </div>
            )}







        </main>

        <Footer />
    </div>
    );
}
