import { useNavigate } from 'react-router-dom';
import Footer from '../components/Footer';
import Language from "../components/Language.tsx";

export default function PrivacyPage() {
    const navigate = useNavigate();

    return (
        <div className="flex flex-col min-h-screen bg-neutral-950 text-gray-300 font-mono">

            <div className="absolute top-4 end-6 z-50 border-none rounded-lg bg-neutral-800/70">
                <div className="hidden md:flex text-xs">
                    <Language variant="desktop" />
                </div>
                <div className="md:hidden text-xs">
                    <Language variant="desktop" />
                </div>
            </div>

            <main className="flex-1 max-w-3xl mx-auto px-6 py-12">

                <button
                    onClick={() => navigate(-1)}
                    className="mb-8 text-lime-600 hover:underline text-sm"
                >
                    <span className="inline-block rtl:rotate-180 me-2">←</span>
                    Back
                </button>

                <h1 className="text-3xl font-bold text-white mb-2">Privacy Policy</h1>
                <p className="text-xs text-gray-500 mb-8">Last updated: {new Date().getFullYear()}</p>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">1. Introduction</h2>
                    <p className="text-sm leading-relaxed">
                        Transcendencitos is committed to protecting your personal information. This Privacy Policy explains
                        what data we collect, how we use it, and your rights regarding that data.
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">2. Data We Collect</h2>
                    <ul className="list-disc list-inside text-sm space-y-1">
                        <li><span className="text-white">Account data:</span> name, username, email address, and hashed password.</li>
                        <li><span className="text-white">Game data:</span> tournaments, scores, and statistics.</li>
                        <li><span className="text-white">Technical data:</span> authentication tokens stored in your browser session.</li>
                        <li><span className="text-white">OAuth data:</span> if you sign in with 42, we receive your public profile email.</li>
                    </ul>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">3. How We Use Your Data</h2>
                    <ul className="list-disc list-inside text-sm space-y-1">
                        <li>To create and manage your account.</li>
                        <li>To authenticate your sessions securely.</li>
                        <li>To record and display your game history and stats.</li>
                        <li>To allow other users to find you for tournament chats.</li>
                    </ul>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">4. Data Storage and Security</h2>
                    <p className="text-sm leading-relaxed">
                        Your data is stored in a secure database. Passwords are never stored in plain text — they are hashed
                        using industry-standard algorithms. Authentication is handled via JWT tokens with limited expiry.
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">5. Data Sharing</h2>
                    <p className="text-sm leading-relaxed">
                        We do not sell or share your personal data with third parties. Your username and game stats may be
                        visible to other users of the platform as part of the game experience.
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">6. Your Rights</h2>
                    <ul className="list-disc list-inside text-sm space-y-1">
                        <li>Request access to the data we hold about you.</li>
                        <li>Request deletion of your account and associated data.</li>
                        <li>Correct any inaccurate personal information.</li>
                    </ul>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">7. Cookies</h2>
                    <p className="text-sm leading-relaxed">
                        We use session storage and JWT tokens for authentication. We do not use tracking cookies or
                        third-party analytics services.
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">8. Contact</h2>
                    <p className="text-sm leading-relaxed">
                        This platform is an educational project developed at 42 School. For any privacy-related questions,
                        please contact the development team through the school's internal channels.
                    </p>
                </section>

            </main>

            <Footer />
        </div>
    );
}