import React,{ useState, useEffect, useRef, type RefObject } from 'react';
import { useTranslation } from "react-i18next";
import { useAuth } from '../hooks/useAuth';
import { useNavigate } from 'react-router-dom';

interface SettingsModalProps {
    isOpen: boolean;
    onClose: () => void;
    anchorRef: RefObject<HTMLButtonElement | null>;
}

function SettingsDropdown({ isOpen, onClose, anchorRef }: SettingsModalProps) {
    const { t } = useTranslation();
    const modalRef = useRef<HTMLDivElement>(null);
    const { token, logout } = useAuth();
    const navigate = useNavigate();
    const [errorMessage, setErrorMessage] = useState<string>('');

    // Close menu clicking outside the box
    useEffect(() => {
        if (!isOpen) return;
        function handleClickOutside(event: PointerEvent) {
            const target = event.target as Node;
            const outsideModal = !!modalRef.current && !modalRef.current.contains(target);
            const onAnchor = !!anchorRef.current?.contains(target);
            if (outsideModal && !onAnchor) {
                onClose();
            }
        }
        document.addEventListener('pointerdown', handleClickOutside);
        return () => document.removeEventListener('pointerdown', handleClickOutside);
    }, [isOpen, onClose, anchorRef]);

    if (!isOpen) return null;

    async function handleLogout() {
        try {
            if (token) {
                const response = await fetch('/user/auth/logout', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'Authorization': `Bearer ${token}`,
                    },
                });
                if (!response.ok) {
                    throw new Error('Log out Failed');
                }
                navigate('/');
            }
            else {
                throw new Error('Unathorized');
            }
        }
        catch (error) {
            setErrorMessage(error instanceof Error ? error.message : 'Connection error');
        }
        finally {
            logout();
            onClose();
            navigate('/');
        }
    }

    return (
        <div
            ref={modalRef}
            className="fixed top-14 right-4 z-[9999] w-72 bg-[#AFCEFA]/50 border border-[#0059E4] rounded-xl shadow-2xl shadow-black/60 font-mono text-neutral-800"
        >

            <div className="my-2 mx-4 flex items-center justify-end">
                <button
                    type="button"
                    onClick={onClose}
                    className="text-right hover:text-white text-lg cursor-pointer"
                >
                    ✕
                </button>
            </div>

            {/* AQUI TIENE QUE LLAMAR AL BACK CON LOS DATOS DEL USUARIO -----------------------------------------------------------------------------------*/}

            <div className="mx-8 mb-8 flex flex-col items-center justify-center">

                <img
                    src="../../public/user_image.jpeg"
                    className="m-2 w-15 h-15 rounded-full object-contain"
                />

                <h1 className="text-m font-semibold">Username</h1>
                <p className="mb-2 text-sm">user@transcendence.dev</p>

                <button
                    type="button"
                    onClick={() => navigate('/settings')}
                    className="m-2 w-full text-center text-xs text-[#0059E4] font-bold px-2 py-1.5 rounded border border-[#0059E4] bg-[#0059E4]/30 hover:text-white hover:bg-blue-800/80 cursor-pointer"
                >
                    {t('settingsDropdown.editProfile')}
                </button>

                <button
                    type="button"
                    onClick={handleLogout}
                    className="m-2 w-full text-center text-xs text-red-800 font-bold px-2 py-1.5 rounded border border-red-800 bg-red-800/30 hover:text-white hover:bg-red-800/80 cursor-pointer"
                >
                    {t('settingsDropdown.logout')}
                </button>

                {errorMessage && (
                    <p className="text-sm text-red-500 text-center">{errorMessage}</p>
                )}

            </div>

        </div>
    );
}

export default SettingsDropdown;