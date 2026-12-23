import { useState, useEffect, useRef, useCallback, type RefObject } from 'react';
import { useTranslation } from "react-i18next";
import { useAuth } from '../hooks/useAuth';
import { useNavigate } from 'react-router-dom';
import type { User } from '../types/user';

interface SettingsModalProps {
    isOpen: boolean;
    onClose: () => void;
    anchorRef: RefObject<HTMLButtonElement | null>;
}

const BASE_AVATAR = "/user_image.jpeg";

function SettingsDropdown({ isOpen, onClose, anchorRef }: SettingsModalProps) {
    const { t } = useTranslation();
    const modalRef = useRef<HTMLDivElement>(null);
    const { token, logout } = useAuth();
    const navigate = useNavigate();
    const [errorMessage, setErrorMessage] = useState<string>('');
    const [user, setUser] = useState<User>();

    const convertImage = useCallback(async (imageUrl: string): Promise<string> => {
        const response = await fetch(`/${imageUrl}`, {
            headers: {
                'Authorization': `Bearer ${token}`,
            },
        })
        if (!response.ok) {
            throw new Error(t('errors.loadAvatarFailed'));
        }
        const blob = await response.blob();
        return URL.createObjectURL(blob);
    }, [token, t]);

    useEffect(() => {
        if (!isOpen || !token) return;
        const controller = new AbortController();

        async function loadUserData() {
            try {
                setErrorMessage('');
                const response = await fetch('/user/me', {
                    method: 'GET',
                    headers: {
                        Authorization: `Bearer ${token}`,
                    },
                    signal: controller.signal,
                });
                if (!response.ok) {
                    throw new Error(t('errors.loadUserFailed'));
                }
                const data = await response.json();
                let avatarUrl = BASE_AVATAR;

                if (data.avatarUrl) {
                    try {
                        avatarUrl = await convertImage(data.avatarUrl);
                    }
                    catch (error) {
                        if (error instanceof DOMException && error.name === 'AbortError') throw error;
                        avatarUrl = BASE_AVATAR;
                    }
                }
                setUser({
                    id: data.id,
                    name: data.name,
                    username: data.username,
                    email: data.email,
                    avatarUrl,
                    twoFactor: data.twoFactor,
                    role: data.role
                });
            }
            catch (error) {
                if (error instanceof DOMException && error.name === 'AbortError') return;
                setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
        }
        loadUserData();
        return () => controller.abort();
    }, [isOpen, token, convertImage, t]);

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
                    throw new Error(t('errors.logoutFailed'));
                }
                navigate('/');
            }
            else {
                throw new Error(t('errors.unauthorized'));
            }
        }
        catch (error) {
            setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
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
            className="fixed top-14 end-4 z-9999 w-72 bg-[#AFCEFA]/50 border border-[#0059E4] rounded-xl shadow-2xl shadow-black/60 font-mono text-neutral-800"
        >

            <div className="my-2 mx-4 flex items-center justify-end">
                <button
                    type="button"
                    onClick={onClose}
                    className="text-end hover:text-white text-lg cursor-pointer"
                >
                    ✕
                </button>
            </div>

            <div className="mx-8 mb-8 min-w-0 flex flex-col items-center justify-center">

                <img
                    src={user?.avatarUrl ?? BASE_AVATAR}
                    alt=''
                    className="m-2 w-15 h-15 rounded-full object-cover"
                />

                {user?.role === "ADMIN" && (
                    <div className="m-2 px-2 py-1 rounded border border-black bg-lime-600 text-black text-xs font-bold">
                        {t('settingsDropdown.adminBadge')}
                    </div>
                )}

                <h1 dir="auto" className="max-w-full text-center text-m font-semibold wrap-anywhere">
                    {user?.username}
                </h1>
                <p dir="ltr" className="max-w-full text-center mb-2 text-sm break-all">
                    {user?.email}
                </p>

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