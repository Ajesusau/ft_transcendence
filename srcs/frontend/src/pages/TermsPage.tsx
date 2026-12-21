import { useNavigate } from 'react-router-dom';
import Footer from '../components/Footer';
import Language from "../components/Language.tsx";

export default function TermsPage() {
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

                <h1 className="text-3xl font-bold text-white mb-2">Terms of Service</h1>
                <p className="text-xs text-gray-500 mb-8">Last updated: {new Date().getFullYear()}</p>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">1. Acceptance of Terms</h2>
                    <p className="text-sm leading-relaxed">
                        By accessing or using the platform Transcendencitos, you agree to be bound by these Terms of Service.
                        If you do not agree with any part of these terms, you may not use the platform.
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">2. Description of Service</h2>
                    <p className="text-sm leading-relaxed">
                        Transcendencitos is an online tennis tournaments platform developed as part of the 42 School curriculum (ft_transcendence).
                        The platform allows users to register, log in, manage your profile, chat with other players, and track your tournaments statistics.
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">3. User Accounts</h2>
                    <p className="text-sm leading-relaxed">
                        You must register an account to access the platform's features. You are responsible for maintaining the confidentiality
                        of your credentials and for all activity that occurs under your account. You agree to provide accurate and complete
                        information during registration.
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">4. Acceptable Use</h2>
                    <p className="text-sm leading-relaxed mb-2">You agree not to:</p>
                    <ul className="list-disc list-inside text-sm space-y-1">
                        <li>Use the platform for any unlawful purpose.</li>
                        <li>Attempt to gain unauthorized access to other user's accounts or the platform's systems.</li>
                        <li>Harass, abuse, or harm other users.</li>
                        <li>Use automated scripts or bots to interact with the platform.</li>
                        <li>Exploit bugs or vulnerabilities of the platform.</li>
                    </ul>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">5. Intellectual Property</h2>
                    <p className="text-sm leading-relaxed">
                        All content and code on this platform is developed for educational purposes under the 42 School project guidelines.
                        No commercial use is intended.
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">6. Termination</h2>
                    <p className="text-sm leading-relaxed">
                        We reserve the right to suspend or terminate accounts that violate these Terms of Service at any time
                        and without prior notice.
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">7. Disclaimer of Warranties</h2>
                    <p className="text-sm leading-relaxed">
                        The platform is provided "as is" without warranties of any kind. We do not guarantee uninterrupted or
                        error-free operation of the service.
                    </p>
                </section>

                <section className="mb-8">
                    <h2 className="text-lg font-semibold text-lime-500 mb-2">8. Changes to Terms</h2>
                    <p className="text-sm leading-relaxed">
                        We reserve the right to update these Terms at any time. Continued use of the platform after changes
                        are posted constitutes your acceptance of the new Terms.
                    </p>
                </section>

            </main>

            <Footer />
        </div>
    );
}