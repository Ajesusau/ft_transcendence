import React,{ useState, useEffect, useRef, useCallback } from 'react';
import { useTranslation } from "react-i18next";
import { useAuth } from '../hooks/useAuth';
import Header from '../components/Header.tsx';
import Footer from '../components/Footer.tsx';
import Enable2FA from "../components/Enable2FA.tsx";
import DeleteAccount from "../components/DeleteAccount.tsx";

const BASE_AVATAR = "/user_image.jpeg";

export default function SettingsPage() {
    const { t, i18n } = useTranslation();
    const { token, logout } = useAuth();
    const [isLoading, setIsLoading] = useState<boolean>(false);

    const [name, setName] = useState<string>('');
    const [username, setUsername] = useState<string>('');
    const [expectedUsername, setExpectedUsername] = useState<string>('');
    const [email, setEmail] = useState<string>('');
    const [profileMessage, setProfileMessage] = useState<string>('');
    const [errorProfileMessage, setErrorProfileMessage] = useState<string>('');

    const [currentPassword, setCurrentPassword] = useState<string>('');
    const [newPassword, setNewPassword] = useState<string>('');
    const [passwordMessage, setPasswordMessage] = useState<string>('');
    const [errorPasswordMessage, setErrorPasswordMessage] = useState<string>('');

    const [avatarUrl, setAvatarUrl] = useState<string>(BASE_AVATAR);
    const fileInputRef = useRef<HTMLInputElement | null>(null);
    const [avatarMessage, setAvatarMessage] = useState<string>('');
    const [errorAvatarMessage, setErrorAvatarMessage] = useState<string>('');

    const [twoFactor, setTwoFactor] = useState(false);
    const [enable2FA, setEnable2FA] = useState(false);
    const [twoFAMode, setTwoFAMode] = useState<'enable' | 'disable'>('enable');

    const [exportMessage, setExportMessage] = useState<string>('');
    const [errorExportMessage, setErrorExportMessage] = useState<string>('');

    const [deleteAccount, setDeleteAccount] = useState<boolean>(false);
    const [errorDeleteMessage, setErrorDeleteMessage] = useState<string>('');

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
        if (!token) return;
        const controller = new AbortController();

        const getUserData = async () => {
            try {
                setErrorProfileMessage('');
                const response = await fetch('/user/me', {
                    method: 'GET',
                    headers: { Authorization: `Bearer ${token}` },
                    signal: controller.signal,
                });
                if (!response.ok) {
                    if (response.status === 401) {
                        logout();
                        return;
                    }
                    throw new Error(t('errors.loadUserFailed'));
                }
                const data = await response.json();
                setName(data.name ?? '');
                setUsername(data.username ?? '');
                setExpectedUsername(data.username ?? '');
                setEmail(data.email ?? '');
                if (data.avatarUrl) {
                    try {
                        setAvatarUrl(await convertImage(data.avatarUrl));
                    }
                    catch (error) {
                        if (error instanceof DOMException && error.name === 'AbortError') throw error;
                        setAvatarUrl(BASE_AVATAR);
                    }
                }
                else {
                    setAvatarUrl(BASE_AVATAR);
                }
                setTwoFactor(Boolean(data.twoFactor));
            }
            catch (error) {
                if (error instanceof DOMException && error.name === 'AbortError') return;
                setErrorProfileMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
        };
        getUserData();
        return () => controller.abort();
    }, [token, logout, convertImage, t]);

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
                if (response.status === 401) {
                    logout();
                    throw new Error(t('errors.invalidCredentials'));
                }
                if (response.status === 409) {
                    throw new Error(t('errors.emailOrUsernameExists'));
                }
                throw new Error(t('settingsPage.errors.updateProfileFailed'));
            }
            const data = await response.json();
            setName(data.name ?? '');
            setUsername(data.username ?? '');
            setExpectedUsername(data.username ?? '');
            setEmail(data.email ?? '');
            setProfileMessage(t('settingsPage.messages.profileUpdated'));
        }
        catch (error) {
            setErrorProfileMessage(error instanceof Error ? error.message : t('errors.connectionError'));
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
                    if (response.status === 401) {
                        throw new Error(t('errors.invalidCredentials'));
                    }
                    throw new Error(t('settingsPage.errors.updatePasswordFailed'));
                }
                setCurrentPassword('');
                setNewPassword('');
                setPasswordMessage('Password changed successfully');
                logout();
                setPasswordMessage(t('settingsPage.messages.passwordChanged'));
            }
            catch (error) {
                setErrorPasswordMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
            finally {
                setCurrentPassword('');
                setNewPassword('');
                setIsLoading(false);
            }
        }
        else {
            setIsLoading(false);
            setErrorPasswordMessage(t('settingsPage.errors.emptyNewPassword'));
        }
    };

    const ALLOWED_TYPES = ['image/jpeg', 'image/png', 'image/webp'];
    const MAX_SIZE_BYTES = 10 * 1024 * 1024;

    const handleChangeAvatar = async (e: React.ChangeEvent<HTMLInputElement>) => {
        const file = e.target.files?.[0];
        e.target.value = '';

        if (!file || !token) return;

        setAvatarMessage('');
        setErrorAvatarMessage('');

        if (!ALLOWED_TYPES.includes(file.type)) {
            setErrorAvatarMessage(t('settingsPage.errors.invalidAvatarType'));
            return;
        }
        if (file.size > MAX_SIZE_BYTES) {
            setErrorAvatarMessage(t('settingsPage.errors.avatarTooLarge'));
            return;
        }

        const formData = new FormData();
        formData.append('file', file);

        setIsLoading(true);

        try {
            const response = await fetch('/user/avatar', {
                method: 'POST',
                headers: {
                    Authorization: `Bearer ${token}`,
                },
                body: formData,
            });

            if (!response.ok) {
                if (response.status === 401) {
                    logout();
                    throw new Error(t('errors.invalidCredentials'));
                }
                throw new Error(t('settingsPage.errors.changeAvatarFailed'));
            }
            const newAvatarPath = await response.text();
            const objectUrl = await convertImage(newAvatarPath);
            setAvatarUrl((prev) => {
                if (prev.startsWith('blob:')) URL.revokeObjectURL(prev);
                return objectUrl;
            });
            setAvatarMessage(t('settingsPage.messages.avatarChanged'));
        }
        catch (error) {
            setErrorAvatarMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsLoading(false);
        }
    };

    const handleDeleteAvatar = async () => {
        if (!token) return;
        setIsLoading(true);
        setAvatarMessage('');
        setErrorAvatarMessage('');

        try {
            const response = await fetch('/user/avatar', {
                method: 'DELETE',
                headers: { Authorization: `Bearer ${token}` },
            });

            if (!response.ok) {
                if (response.status === 401) {
                    logout();
                    throw new Error(t('errors.invalidCredentials'));
                }
                throw new Error(t('settingsPage.errors.deleteAvatarFailed'));
            }
            setAvatarUrl(BASE_AVATAR);
            setAvatarMessage(t('settingsPage.messages.avatarDeleted'));
        }
        catch (error) {
            setErrorAvatarMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsLoading(false);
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
                if (response.status === 401) {
                    logout();
                    throw new Error(t('errors.invalidCredentials'));
                }
                throw new Error(t('settingsPage.errors.exportFailed'));
            }
            setExportMessage(t('settingsPage.messages.exportSent'));
        }
        catch (error) {
            setErrorExportMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsLoading(false);
        }
    };

    return (
        <div className="bg-[url(/xp.jpeg)] bg-cover flex flex-col h-dvh overflow-hidden">

            <Header />

            <div className="p-4 flex flex-1 min-h-0 items-center justify-center font-mono">

                <div className="p-2 w-full max-w-4xl max-h-full flex flex-col border-4 border-[#0059E4] rounded-lg bg-[#AFCEFA]">
                    <div className="m-2 shrink-0 text-center text-[#0059E4] text-xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        {t('settingsPage.title')}
                    </div>

                    <div className="p-4 flex-1 min-h-0 overflow-y-auto grid grid-cols-1 md:grid-cols-2 gap-4 md:gap-8 grid-rows-[repeat(5,auto)]">

{/*CHANGE INFORMATION*/}
                        <div className="pe-4 ">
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

{/*CHANGE AVATAR*/}
                            <div className="mb-2 w-full">
                                <div className="grid grid-cols-5 gap-4 items-center">
                                    <img
                                        src={avatarUrl}
                                        alt=''
                                        className="m-2 w-15 h-15 shrink-0 rounded-full border border-black object-cover"
                                    />

                                    <input
                                        ref={fileInputRef}
                                        type="file"
                                        accept="image/jpeg,image/png,image/webp"
                                        onChange={handleChangeAvatar}
                                        className="hidden"
                                    />
                                    <button
                                        type="button"
                                        disabled={isLoading}
                                        onClick={() => fileInputRef.current?.click()}
                                        className="col-span-2 p-2 m-2 rounded-sm bg-[#0059E4] text-xs font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                                        {t('settingsPage.changeAvatar')}
                                    </button>

                                    <button
                                        type="button"
                                        disabled={isLoading}
                                        onClick={handleDeleteAvatar}
                                        className="col-span-2 p-2 m-2 rounded-sm bg-red-700 text-xs font-semibold text-gray-200 hover:text-black">
                                        {t('settingsPage.deleteAvatar')}
                                    </button>
                                </div>

                                {avatarMessage && (
                                    <p className="text-xs text-lime-600 mt-2">{avatarMessage}</p>
                                )}

                                {errorAvatarMessage && (
                                    <p className="text-xs text-red-700 mt-2">{errorAvatarMessage}</p>
                                )}

                            </div>

{/*CHANGE NAME*/}
                            <div className="mb-2 w-full">
                                <label htmlFor="name" className="text-xs">
                                    {t('common.name')}
                                </label>
                                <input
                                    id="name"
                                    type="text"
                                    dir={name ? 'auto' : i18n.dir()}
                                    value={name}
                                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => setName(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    maxLength={100}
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
                                    dir={username ? 'auto' : i18n.dir()}
                                    value={username}
                                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => setUsername(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    minLength={3}
                                    maxLength={30}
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
                                    dir='ltr'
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
                                <p className="text-xs text-red-700 mt-2">{errorProfileMessage}</p>
                            )}

                            <button
                                type="submit"
                                disabled={isLoading}
                                className="p-2 mt-2 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                                {t('common.save')}
                            </button>

                        </form>

{/*CHANGE PASSWORD*/}
                        <div className="pe-4 ">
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
                                    dir='ltr'
                                    value={currentPassword}
                                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => setCurrentPassword(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"

                                />
                            </div>

                            <div className="mb-2 w-full">
                                <label htmlFor="newPassword" className="text-xs">
                                    {t('settingsPage.newPassword')}
                                </label>
                                <input
                                    id="newPassword"
                                    type="password"
                                    dir='ltr'
                                    value={newPassword}
                                    onChange={(e: React.ChangeEvent<HTMLInputElement>) => setNewPassword(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    minLength={8}
                                    maxLength={100}
                                    required
                                />
                            </div>

                            {passwordMessage && (
                                <p className="text-xs text-lime-600 mt-2">{passwordMessage}</p>
                            )}

                            {errorPasswordMessage && (
                                <p className="text-xs text-red-700 mt-2">{errorPasswordMessage}</p>
                            )}

                            <button
                                type="submit"
                                disabled={isLoading}
                                className="p-2 mt-2 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                                {t('common.save')}
                            </button>

                        </form>

{/*2FA*/}
                        <div className="pe-4 ">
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
                        <div className="pe-4 ">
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
                        <div className="pe-4 ">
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
                                onClick={() => setDeleteAccount(true)}
                                className="p-2 mt-4 rounded-sm bg-red-600 text-sm font-semibold text-gray-200 hover:text-black">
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

            <DeleteAccount
                isOpen={deleteAccount}
                onClose={() => setDeleteAccount(false)}
                onSuccess={() => setDeleteAccount(false)}
                onFail={(message) => {
                    setErrorDeleteMessage(message);
                    setDeleteAccount(false);
                }}
                expectedUsername={expectedUsername}
            />

            <Footer />

        </div>
    );
}