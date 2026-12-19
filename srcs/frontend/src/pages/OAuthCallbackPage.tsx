import { useEffect, useRef } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../hooks/useAuth';
import Footer from '../components/Footer.tsx';
import { PiAvocadoFill } from 'react-icons/pi';

export default function OAuthCallbackPage() {
    const { t } = useTranslation();
    const { login } = useAuth();
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const hasExchanged = useRef(false);

    useEffect(() => {
        if (hasExchanged.current) return;
        hasExchanged.current = true;

        const ticket = searchParams.get('ticket');
        if (!ticket) {
            navigate('/?error=oauth', { replace: true });
            return;
        }

        const exchangeTicket = async () => {
            try {
                const response = await fetch('/user/auth/42/exchange', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ ticket }),
                });

                if (!response.ok) {
                    navigate('/?error=oauth', { replace: true });
                    return;
                }

                const data = await response.json();
                if (data.status === 'COMPLETED' && data.token) {
                    login(data.token);
                    navigate('/home', { replace: true });
                } else if (data.status === '2FA_REQUIRED' && data.token) {
                    navigate('/2fa', { replace: true, state: { token: data.token } });
                } else {
                    navigate('/?error=oauth', { replace: true });
                }
            } catch {
                navigate('/?error=oauth', { replace: true });
            }
        };

        exchangeTicket();
    }, [searchParams, login, navigate]);

    return (
        <div className="flex flex-col min-h-screen">
            <div className="bg-custom flex-1">
                <div className="login-box">
                    <div className="m-2 flex items-center text-black text-l font-bold text-shadow-lime-600 text-shadow-lg">
                        <PiAvocadoFill className="me-2" />
                        Transcendencitos
                    </div>
                    <p className="m-2 text-center text-white text-sm">
                        {t('common.loading')}
                    </p>
                </div>
            </div>
            <Footer />
        </div>
    );
}