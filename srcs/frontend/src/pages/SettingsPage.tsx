import React,{ useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom';
import { useTranslation } from "react-i18next";
import { useAuth } from '../hooks/useAuth';
import Header from '../components/Header.tsx';
import Footer from '../components/Footer.tsx';
import Enable2FA from "../components/Enable2FA.tsx";

export default function SettingsPage() {
    const { t } = useTranslation();
    const navigate = useNavigate();
    const { token, logout } = useAuth();
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [profileMessage, setProfileMessage] = useState<string>('');
    const [errorProfileMessage, setErrorProfileMessage] = useState<string>('');
    const [passwordMessage, setPasswordMessage] = useState<string>('');
    const [errorPasswordMessage, setErrorPasswordMessage] = useState<string>('');
    const [exportMessage, setExportMessage] = useState<string>('');
    const [errorExportMessage, setErrorExportMessage] = useState<string>('');
    const [errorDeleteMessage, setErrorDeleteMessage] = useState<string>('');
    const [name, setName] = useState<string>('');
    const [username, setUsername] = useState<string>('');
    const [email, setEmail] = useState<string>('');
    const [currentPassword, setCurrentPassword] = useState<string>('');
    const [newPassword, setNewPassword] = useState<string>('');
    const [avatarUrl, setAvatarUrl] = useState<string>('');
    const [twoFactor, setTwoFactor] = useState(false);
    const [enable2FA, setEnable2FA] = useState(false);
    const [twoFAMode, setTwoFAMode] = useState<'enable' | 'disable'>('enable');

    useEffect(() => {
        if (!token) return;
        const controller = new AbortController();

        const getUserData = async () => {
            try {
                setErrorProfileMessage('');
                const response = await fetch('/user/me', {
                    method: 'GET',
                    headers: { Authorization: `Bearer ${token}` },
                });
                if (!response.ok) {
                    throw new Error('Failed to load user data');
                }
                const data = await response.json();
                setName(data.name ?? '');
                setUsername(data.username ?? '');
                setEmail(data.email ?? '');
                setTwoFactor(Boolean(data.twoFactor));
            }
            catch (error) {
                if (error instanceof DOMException && error.name === 'AbortError') return;
                setErrorProfileMessage(error instanceof Error ? error.message : 'Connection error');
            }
        };
        getUserData();
        return () => controller.abort();
    }, [token]);

    const handleProfileSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        if (!token) return;
        setIsLoading(true);
        setProfileMessage('');
        setErrorProfileMessage('');

        try {
            const response = await fetch('/user/me', {
                method: 'PATCH',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`,
                },
                body: JSON.stringify({ name, username, email }),
            });
            if (!response.ok) {
                const errorData = await response.json();
                throw new Error(errorData?.message || 'Failed to update profile');
            }
            const data = await response.json();
            setName(data.name ?? '');
            setUsername(data.username ?? '');
            setEmail(data.email ?? '');
            setTwoFactor(Boolean(data.twoFactor));
            setProfileMessage('Profile updated successfully');
        }
        catch (error) {
            setErrorProfileMessage(error instanceof Error ? error.message : 'Connection error');
        }
        finally {
            setIsLoading(false);
        }
    };

    const handlePasswordSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        if (!token) return;
        setIsLoading(true);
        setPasswordMessage('');
        setErrorPasswordMessage('');

        if (newPassword != null) {
            try {
                const response = await fetch('/user/change-password', {
                    method: 'PATCH',
                    headers: {
                        'Content-Type': 'application/json',
                        Authorization: `Bearer ${token}`,
                    },
                    body: JSON.stringify({ currentPassword, newPassword }),
                });
                if (!response.ok) {
                    const errorData = await response.json();
                    if (response.status === 401) {
                        throw new Error('Invalid Credentials');
                    }
                    throw new Error(errorData?.message || 'Failed to update password');
                }
                setCurrentPassword('');
                setNewPassword('');
                setPasswordMessage('Password changed successfully');
            }
            catch (error) {
                setErrorPasswordMessage(error instanceof Error ? error.message : 'Connection error');
            }
            finally {
                setCurrentPassword('');
                setNewPassword('');
                setIsLoading(false);
            }
        }
        else {
            setIsLoading(false);
            setErrorPasswordMessage('New Password cannot be empty');
        }
    };

    const handleExportData = async () => {
        if (!token) return;
        setIsLoading(true);
        setExportMessage('');
        setErrorExportMessage('');

        try {
            const response = await fetch('/user/me/export', {
                method: 'GET',
                headers: { Authorization: `Bearer ${token}` },
            });

            if (!response.ok) {
                const errorData = await response.json();
                if (response.status === 401) {
                    throw new Error('Invalid Credentials');
                }
                throw new Error(errorData?.message || 'Failed to export user data');
            }
            setExportMessage('Export email sent');
        }
        catch (error) {
            setErrorExportMessage(error instanceof Error ? error.message : 'Connection error');
        }
        finally {
            setIsLoading(false);
        }
    };

    const handleDelete = async () => {
        if (!token) return;
        setIsLoading(true);
        setErrorDeleteMessage('');

        try {
            const response = await fetch('/user/me', {
                method: 'DELETE',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                body: JSON.stringify({ confirmation:  username }),
            });

            if (!response.ok) {
                const errorData = await response.json();
                if (response.status === 401) {
                    throw new Error('Invalid Credentials');
                }
                throw new Error(errorData?.message || 'Failed to delete user');
            }
            logout();
        }
        catch (error) {
            setErrorDeleteMessage(error instanceof Error ? error.message : 'Connection error');
        }
        finally {
            setIsLoading(false);
        }
    };

    return (
        <div className="bg-[url(../../public/xp.jpeg)] bg-cover flex flex-col h-dvh overflow-hidden">

            <Header />

            <div className="p-4 flex flex-1 min-h-0 items-center justify-center font-mono">

                <div className="p-2 w-full max-w-4xl max-h-full flex flex-col border border-[#0059E4] border-4 rounded-lg bg-[#AFCEFA]">
                    <div className="m-2 shrink-0 text-center text-[#0059E4] text-xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        {t('settingsPage.title')}
                    </div>

                    <div className="p-4 flex-1 min-h-0 overflow-y-auto grid grid-cols-1 md:grid-cols-2 gap-4 md:gap-8 grid-rows-[repeat(5,auto)]">

{/*CHANGE INFORMATION*/}
                        <div className="pr-4 ">
                            <b className="text-sm text-[#0059E4]">
                                {t('settingsPage.profile')}
                            </b>
                            <p className="text-xs">
                                {t('settingsPage.updateProfile')}
                            </p>
                        </div>

                        <form
                            onSubmit={handleProfileSubmit}
                            className=""
                        >

{/*CHANGE NAME*/}
                            <div className="mb-2 w-full">
                                <label htmlFor="name" className="text-xs">
                                    {t('common.name')}
                                </label>
                                <input
                                    id="name"
                                    type="text"
                                    value={name}
                                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => setName(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    required
                                />
                            </div>

{/*CHANGE USERNAME*/}
                            <div className="mb-2 w-full">
                                <label htmlFor="username" className="text-xs">
                                    {t('common.username')}
                                </label>
                                <input
                                    id="username"
                                    type="text"
                                    value={username}
                                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => setUsername(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    required
                                />
                            </div>

{/*CHANGE EMAIL*/}
                            <div className="mb-2 w-full">
                                <label htmlFor="email" className="text-xs">
                                    {t('common.email')}
                                </label>
                                <input
                                    id="email"
                                    type="email"
                                    value={email}
                                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    required
                                />
                            </div>

                            {profileMessage && (
                                <p className="text-xs text-lime-600 mt-2">{profileMessage}</p>
                            )}

                            {errorProfileMessage && (
                                <p className="text-xs text-red-700 mt-1">{errorProfileMessage}</p>
                            )}

                            <button
                                type="submit"
                                disabled={isLoading}
                                className="p-2 mt-2 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                                {t('common.save')}
                            </button>

                        </form>

{/*CHANGE PASSWORD*/}
                        <div className="pr-4 ">
                            <b className="text-sm text-[#0059E4]">
                                {t('common.password')}
                            </b>
                            <p className="text-xs">
                                {t('settingsPage.updatePassword')}
                            </p>
                        </div>

                        <form
                            onSubmit={handlePasswordSubmit}
                            className=""
                        >

                            <div className="mb-2 w-full">
                                <label htmlFor="currentPassword" className="text-xs">
                                    {t('settingsPage.currentPassword')}
                                </label>
                                <input
                                    id="currentPassword"
                                    type="password"
                                    value={currentPassword}
                                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => setCurrentPassword(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    required
                                />
                            </div>

                            <div className="mb-2 w-full">
                                <label htmlFor="newPassword" className="text-xs">
                                    {t('settingsPage.newPassword')}
                                </label>
                                <input
                                    id="newPassword"
                                    type="password"
                                    value={newPassword}
                                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => setNewPassword(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    required
                                />
                            </div>

                            {passwordMessage && (
                                <p className="text-xs text-lime-600 mt-2">{passwordMessage}</p>
                            )}

                            {errorPasswordMessage && (
                                <p className="text-xs text-red-700 mt-1">{errorPasswordMessage}</p>
                            )}

                            <button
                                type="submit"
                                disabled={isLoading}
                                className="p-2 mt-2 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                                {t('common.save')}
                            </button>

                        </form>

{/*2FA*/}
                        <div className="pr-4 ">
                            <b className="text-sm text-[#0059E4]">
                                {t('settingsPage.twoFA')}
                            </b>
                            <p className="text-xs">
                                {t('settingsPage.twoFASubtitle')}
                            </p>
                        </div>

                        <div className="">
                            <p className="text-xs text-justify">
                                {t('settingsPage.twoFADescription')}
                            </p>
                            <button
                                type="button"
                                onClick={() => {
                                    if (twoFactor) {
                                        setTwoFAMode('disable');
                                        setEnable2FA(true);
                                    } else {
                                        setTwoFAMode('enable');
                                        setEnable2FA(true);
                                    }
                                }}
                                className="p-2 mt-4 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                                {twoFactor ? t('settingsPage.disable') : t('settingsPage.enable')}
                            </button>

                        </div>

{/*EXPORT DATA*/}
                        <div className="pr-4 ">
                            <b className="text-sm text-[#0059E4]">
                                {t('settingsPage.export')}
                            </b>
                            <p className="text-xs">
                                {t('settingsPage.exportSubtitle')}
                            </p>
                        </div>

                        <div className="w-full ">
                            <p className="text-xs text-justify">
                                {t('settingsPage.exportDescription')}
                            </p>

                            {exportMessage && (
                                <p className="text-xs text-lime-600 mt-2">{exportMessage}</p>
                            )}

                            {errorExportMessage && (
                                <p className="text-xs text-red-700 mt-2">{errorExportMessage}</p>
                            )}

                            <button
                                type="button"
                                disabled={isLoading}
                                onClick={handleExportData}
                                className="p-2 mt-4 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                                {t('settingsPage.exportButton')}
                            </button>
                        </div>

{/*DELETE ACCOUNT*/}
                        <div className="pr-4 ">
                            <b className="text-sm text-red-500">
                                {t('settingsPage.danger')}
                            </b>
                            <p className="text-xs">
                                {t('settingsPage.deleteSubtitle')}
                            </p>
                        </div>

                        <div className="w-full ">
                            <p className="text-xs text-justify">
                                {t('settingsPage.deleteDescription')}
                            </p>

                            {errorDeleteMessage && (
                                <p className="text-xs text-red-700 mt-2">{errorDeleteMessage}</p>
                            )}

                            <button
                                type="button"
                                onClick={handleDelete}
                                className="p-2 mt-4 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-red-800 hover:text-black">
                                {t('settingsPage.deleteButton')}
                            </button>
                        </div>

                    </div>

                </div>

            </div>

            <Enable2FA
                isOpen={enable2FA}
                mode={twoFAMode}
                onClose={() => setEnable2FA(false)}
                onSuccess={() => {
                    setTwoFactor(twoFAMode === 'enable');
                    setEnable2FA(false);
                }}
            />

            <Footer />

        </div>
    );
}