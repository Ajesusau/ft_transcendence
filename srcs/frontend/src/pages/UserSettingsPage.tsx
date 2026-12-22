import React, { useEffect, useState } from 'react';
import type { ChangeEvent, FormEvent } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { useAuth } from '../hooks/useAuth';
import Header from '../components/Header.tsx';
import Footer from '../components/Footer.tsx';
import type { UserAdmin } from '../types/user.ts';

const BASE_AVATAR = '/user_image.jpeg';

async function loadAvatar(imageUrl: string, token: string, signal: AbortSignal, errorMessage: string): Promise<string> {
    const response = await fetch(`/${imageUrl}`, {
        headers: { Authorization: `Bearer ${token}` },
        signal,
    });
    if (!response.ok) {
        throw new Error(errorMessage);
    }
    return URL.createObjectURL(await response.blob());
}

export default function UserSettingsPage() {
    const { id } = useParams();
    const { t, i18n } = useTranslation();
    const { token, logout } = useAuth();
    const navigate = useNavigate();

    const [user, setUser] = useState<UserAdmin | null>(null);
    const [isLoading, setIsLoading] = useState(true);
    const [isDeleting, setIsDeleting] = useState(false);
    const [errorProfileMessage, setErrorProfileMessage] = useState('');
    const [name, setName] = useState('');
    const [username, setUsername] = useState('');
    const [email, setEmail] = useState('');
    const [profileMessage, setProfileMessage] = useState('');

    const [avatarUrl, setAvatarUrl] = useState(BASE_AVATAR);
    const [avatarMessage, setAvatarMessage] = useState('');
    const [errorAvatarMessage, setErrorAvatarMessage] = useState('');

    const isAdmin = user?.role === 'ADMIN';
    const [isUpdatingRole, setIsUpdatingRole] = useState(false);
    const [errorRoleMessage, setErrorRoleMessage] = useState('');

    const [twoFactor, setTwoFactor] = useState(false);
    const [twoFAMessage, setTwoFAMessage] = useState('');
    const [errorTwoFAMessage, setErrorTwoFAMessage] = useState('');

    const [deleteAccount, setDeleteAccount] = useState(false);
    const [deleteConfirmation, setDeleteConfirmation] = useState('');
    const [errorDeleteMessage, setErrorDeleteMessage] = useState('');

    useEffect(() => {
        return () => {
            if (avatarUrl.startsWith('blob:')) {
                URL.revokeObjectURL(avatarUrl);
            }
        };
    }, [avatarUrl]);

    useEffect(() => {
        if (!token) {
            logout();
            return;
        }
        if (!id) {
            setErrorProfileMessage(t('manage.errors.missingUserId'));
            setIsLoading(false);
            return;
        }

        const controller = new AbortController();
        const loadUser = async () => {
            setIsLoading(true);
            setUser(null);
            setName('');
            setUsername('');
            setEmail('');
            setTwoFactor(false);
            setAvatarUrl(BASE_AVATAR);
            setProfileMessage('');
            setErrorProfileMessage('');
            setAvatarMessage('');
            setErrorAvatarMessage('');
            try {
                const response = await fetch(`/user/admin/users/${id}`, {
                    headers: { Authorization: `Bearer ${token}` },
                    signal: controller.signal,
                });
                if (!response.ok) {
                    if (response.status === 401) {
                        logout();
                        throw new Error(t('errors.unauthorized'));
                    }
                    throw new Error(t('errors.loadUserFailed'));
                }

                const data: UserAdmin = await response.json();
                setUser(data);
                setName(data.name);
                setUsername(data.username);
                setEmail(data.email);
                setTwoFactor(data.twoFactor);

                if (data.avatarUrl) {
                    try {
                        const objectUrl = await loadAvatar(data.avatarUrl, token, controller.signal, t('errors.loadAvatarFailed'));
                        if (controller.signal.aborted) {
                            URL.revokeObjectURL(objectUrl);
                        } else {
                            setAvatarUrl(objectUrl);
                        }
                    }
                    catch (error) {
                        if (controller.signal.aborted) return;
                        setAvatarUrl(BASE_AVATAR);
                        setErrorAvatarMessage(error instanceof Error ? error.message : t('errors.loadAvatarFailed'));
                    }
                }
                else {
                    setAvatarUrl(BASE_AVATAR);
                }
            }
            catch (error) {
                if (controller.signal.aborted) return;
                setErrorProfileMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
            finally {
                if (!controller.signal.aborted) {
                    setIsLoading(false);
                }
            }
        };

        void loadUser();
        return () => controller.abort();
    }, [id, token, logout, t]);

    const handleProfileSubmit = async (event: React.FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        if (!token || !id || !user) {
            return;
        }
        setIsLoading(true);
        setProfileMessage('');
        setErrorProfileMessage('');
        try {
            const response = await fetch(`/user/admin/users/${id}`, {
                method: 'PATCH',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`,
                },
                body: JSON.stringify({ name, username, email, role: user.role }),
            });
            if (!response.ok) {
                if (response.status === 409) {
                    throw new Error(t('errors.emailOrUsernameExists'));
                }
                if (response.status === 403) {
                    throw new Error(t('errors.forbiddenOperation'));
                }
                throw new Error(t('settingsPage.errors.updateProfileFailed'));
            }

            const updatedUser: UserAdmin = await response.json();
            setUser(updatedUser);
            setName(updatedUser.name);
            setUsername(updatedUser.username);
            setEmail(updatedUser.email);
            setProfileMessage(t('settingsPage.messages.profileUpdated'));
        }
        catch (error) {
            setErrorProfileMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsLoading(false);
        }
    };

    const handleDeleteAvatar = async () => {
        if (!token || !id) return;
        setIsLoading(true);
        setAvatarMessage('');
        setErrorAvatarMessage('');

        try {
            const response = await fetch(`/user/admin/users/${id}/avatar`, {
                method: 'DELETE',
                headers: {
                    Authorization: `Bearer ${token}`
                },
            });
            if (!response.ok) {
                if (response.status === 403) {
                    throw new Error(t('errors.forbiddenOperation'));
                }
                throw new Error(t('settingsPage.errors.deleteAvatarFailed'));
            }
            setAvatarUrl(BASE_AVATAR);
            setUser((currentUser) => currentUser ? { ...currentUser, avatarUrl: '' } : currentUser);
            setAvatarMessage(t('settingsPage.messages.avatarDeleted'));
        }
        catch (error) {
            setErrorAvatarMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsLoading(false);
        }
    };

    const handleAdmin = async () => {
        if (!token || !id || !user) return;

        setIsUpdatingRole(true);
        setErrorRoleMessage('');

        try {
            const wasAdmin = user.role === 'ADMIN';
            const response = await fetch(`/user/admin/users/${id}/privileges`, {
                method: wasAdmin ? 'DELETE' : 'PATCH',
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });

            if (!response.ok) {
                if (response.status === 403) {
                    throw new Error(t('manage.errors.lastAdminRole'));
                }
                throw new Error(t('manage.errors.updateRoleFailed'));
            }
            const newRole = wasAdmin ? 'USER' : 'ADMIN';
            setUser(current => current ? { ...current, role: newRole } : current);
        }
        catch (error) {
            setErrorRoleMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            setIsUpdatingRole(false);
        }
        finally {
            setIsUpdatingRole(false);
        }
    };

    const handleDisable2FA = async () => {
        if (!token || !id || !user || !twoFactor) {
            return;
        }
        setIsLoading(true);
        setTwoFAMessage('');
        setErrorTwoFAMessage('');
        try {
            const response = await fetch(`/user/admin/users/${id}/2fa`, {
                method: 'DELETE',
                headers: { Authorization: `Bearer ${token}` },
            });
            if (!response.ok) {
                if (response.status === 403) {
                    throw new Error(t('errors.forbiddenOperation'));
                }
                throw new Error(t('manage.errors.disable2FAFailed'));
            }
            setTwoFactor(false);
            setUser((currentUser) => currentUser ? { ...currentUser, twoFactor: false } : currentUser);
            setTwoFAMessage(t('manage.messages.twoFADisabled'));
        }
        catch (error) {
            setErrorTwoFAMessage(error instanceof Error ? error.message : t('errors.connectionError'));
        }
        finally {
            setIsLoading(false);
        }
    };

    const handleDeleteUser = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        if (!token || !id || !user || isDeleting) {
            return;
        }
        if (deleteConfirmation !== user.username) {
            setErrorDeleteMessage(t('errors.usernameMismatch'));
            return;
        }

        setIsDeleting(true);
        setErrorDeleteMessage('');
        try {
            const response = await fetch(`/user/admin/users/${id}`, {
                method: 'DELETE',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`,
                },
                body: JSON.stringify({ confirmation: deleteConfirmation }),
            });
            if (!response.ok) {
                if (response.status === 403) {
                    throw new Error(t('settingsPage.errors.lastAdminDelete'));
                }
                throw new Error(t('settingsPage.errors.deleteAccountFailed'));
            }
            navigate('/manage', { replace: true });
        }
        catch (error) {
            setErrorDeleteMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            setIsDeleting(false);
        }
    };

    const closeDeleteDialog = () => {
        if (isDeleting) {
            return;
        }
        setDeleteAccount(false);
        setDeleteConfirmation('');
        setErrorDeleteMessage('');
    };

    return (
        <div className="bg-[url(/xp.jpeg)] bg-cover flex flex-col h-dvh overflow-hidden">
            <Header />

            <div className="p-4 flex flex-1 min-h-0 items-center justify-center font-mono">
                <div className="p-2 w-full max-w-4xl max-h-full flex flex-col border-4 border-[#0059E4] rounded-lg bg-[#AFCEFA]">
                    <div className="m-2 shrink-0 text-center text-[#0059E4] text-xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        {t('manage.settings.title')}
                    </div>

                    <div className="p-2 flex-1 min-h-0 overflow-y-auto grid grid-cols-1 md:grid-cols-2 gap-4 grid-rows-[repeat(2,auto)]">

{/*CHANGE PROFILE*/}
                        <form
                            onSubmit={handleProfileSubmit}
                            className="p-2 ps-4 pe-4 rounded border border-[#0059E4]"
                        >
                            <div className="flex flex-col items-center justify-center">
                                <b className="m-2 text-sm text-[#0059E4]">
                                    {t('manage.settings.profile')}
                                </b>
                                <p className="m-2 text-xs">
                                    {t('manage.settings.profileDescription')}
                                </p>
                            </div>

                            {isLoading && !user && (
                                <p className="m-2 text-sm text-center">{t('common.loading')}</p>
                            )}
                            {errorProfileMessage && (
                                <p className="text-xs text-red-700 mt-2">{errorProfileMessage}</p>
                            )}

                            <div className="mb-2 w-full">
                                <label htmlFor="name" className="text-xs">{t('common.name')}</label>
                                <input
                                    id="name"
                                    type="text"
                                    dir={name ? 'auto' : i18n.dir()}
                                    value={name}
                                    onChange={(event: ChangeEvent<HTMLInputElement>) => setName(event.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    disabled={!user || isLoading}
                                    maxLength={100}
                                    required
                                />
                            </div>

                            <div className="mb-2 w-full">
                                <label htmlFor="username" className="text-xs">{t('common.username')}</label>
                                <input
                                    id="username"
                                    type="text"
                                    dir={username ? 'auto' : i18n.dir()}
                                    value={username}
                                    onChange={(event: ChangeEvent<HTMLInputElement>) => setUsername(event.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    disabled={!user || isLoading}
                                    minLength={3}
                                    maxLength={30}
                                    required
                                />
                            </div>

                            <div className="mb-2 w-full">
                                <label htmlFor="email" className="text-xs">{t('common.email')}</label>
                                <input
                                    id="email"
                                    type="email"
                                    dir="ltr"
                                    value={email}
                                    onChange={(event: ChangeEvent<HTMLInputElement>) => setEmail(event.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    disabled={!user || isLoading}
                                    required
                                />
                            </div>

                            {profileMessage && <p className="text-xs text-lime-600 mt-2">{profileMessage}</p>}

                            <div className="flex flex-col items-center justify-center">
                                <button
                                    type="submit"
                                    disabled={!user || isLoading}
                                    className="p-2 m-2 rounded-sm bg-[#0059E4] text-xs font-semibold text-gray-200 hover:text-black disabled:hover:text-gray-200"
                                >
                                    {t('manage.settings.update')}
                                </button>
                            </div>
                        </form>

                        <div className="">

{/*REMOVE AVATAR*/}
                            <div className="p-2 ps-4 pe-4 rounded border border-red-700">
                                <div className="flex flex-col items-center justify-center">
                                    <b className="m-2 text-sm text-red-700">
                                        {t('manage.settings.deleteAvatar')}
                                    </b>
                                    <p className="m-2 text-xs">
                                        {t('manage.settings.deleteAvatarDescription')}
                                    </p>
                                    <img
                                        src={avatarUrl}
                                        alt=""
                                        className="m-2 w-15 h-15 rounded-full border border-black object-cover bg-white"
                                    />
                                    <button
                                        type="button"
                                        disabled={!user || isLoading || !user.avatarUrl}
                                        onClick={handleDeleteAvatar}
                                        className="p-2 m-2 rounded-sm bg-red-700 text-xs font-semibold text-gray-200 hover:text-black disabled:opacity-50 disabled:hover:text-gray-200"
                                    >
                                        {t('settingsPage.deleteAvatar')}
                                    </button>
                                    {avatarMessage && <p className="text-xs text-lime-600 mt-2">{avatarMessage}</p>}
                                    {errorAvatarMessage && <p className="text-xs text-red-700 mt-2">{errorAvatarMessage}</p>}
                                </div>
                            </div>

{/*ADMIN ROLE*/}
                            <div className="mt-4 p-2 ps-4 pe-4 rounded border border-[#0059E4]">
                                <div className="flex flex-col items-center justify-center">
                                    <b className="m-2 text-sm text-[#0059E4]">
                                        {t('manage.settings.changeRole')}
                                    </b>
                                    <p className="m-2 text-xs">
                                        {t('manage.settings.changeRoleDescription')}
                                    </p>
                                    <button
                                        type="button"
                                        disabled={!user || isLoading || isUpdatingRole}
                                        onClick={handleAdmin}
                                        className={`p-2 m-2 rounded-sm text-xs font-semibold text-gray-200 hover:text-black disabled:opacity-50 disabled:hover:text-gray-200
                                        ${ isAdmin
                                            ? 'bg-red-700'
                                            : 'bg-[#0059E4]'
                                        }`}
                                    >
                                        {isUpdatingRole
                                            ? t('common.loading')
                                            : isAdmin
                                                ? t('manage.settings.removeAdmin')
                                                : t('manage.settings.addAdmin')
                                        }
                                    </button>
                                    {errorRoleMessage && <p className="text-xs text-[#0059E4] mt-2">{errorRoleMessage}</p>}
                                </div>
                            </div>

                        </div>

{/*DISABLE 2FA*/}

                        <div className="p-2 ps-4 pe-4 flex flex-col rounded border border-[#0059E4] items-center justify-center">
                            <b className="m-2 text-sm text-[#0059E4]">{t('settingsPage.twoFA')}</b>
                            <p className="m-2 text-xs">{t('manage.settings.twoFA')}</p>
                            <button
                                type="button"
                                onClick={handleDisable2FA}
                                disabled={!user || !twoFactor || isLoading}
                                className="p-2 m-2 rounded-sm bg-[#0059E4] text-xs font-semibold text-gray-200 hover:text-black disabled:opacity-50 disabled:hover:text-gray-200"
                            >
                                {t('settingsPage.disable')}
                            </button>
                            {twoFAMessage && <p className="text-xs text-lime-600 mt-2">{twoFAMessage}</p>}
                            {errorTwoFAMessage && <p className="text-xs text-red-700 mt-2">{errorTwoFAMessage}</p>}
                        </div>

{/*DELETE ACCOUNT*/}

                        <div className="p-2 ps-4 pe-4 flex flex-col rounded border border-red-700 items-center justify-center">
                            <b className="m-2 text-sm text-red-700">{t('manage.settings.deleteTitle')}</b>
                            <p className="m-2 text-xs">{t('manage.settings.deleteDescription')}</p>
                            <button
                                type="button"
                                disabled={!user || isLoading}
                                onClick={() => {
                                    setDeleteConfirmation('');
                                    setErrorDeleteMessage('');
                                    setDeleteAccount(true);
                                }}
                                className="p-2 m-2 rounded-sm bg-red-700 text-xs font-semibold text-gray-200 hover:text-black disabled:opacity-50 disabled:hover:text-gray-200"
                            >
                                {t('settingsPage.deleteButton')}
                            </button>
                        </div>
                    </div>
                </div>
            </div>

            {deleteAccount && user && (
                <div
                    className="fixed inset-0 z-50 flex items-center justify-center bg-black/50"
                    onClick={closeDeleteDialog}
                >
                    <form
                        onSubmit={handleDeleteUser}
                        onClick={(event) => event.stopPropagation()}
                        className="p-4 m-2 flex flex-col items-center justify-center rounded-lg bg-neutral-900/90"
                    >
                        <h2 className="m-2 text-2xl text-center text-red-700 font-bold">
                            {t('settingsPage.deleteSubtitle')}
                        </h2>
                        <p className="m-2 text-center text-white">
                            {t('manage.settings.deleteDescription')}
                        </p>
                        <label htmlFor="delete-confirmation" className="m-2 text-center text-white">
                            {t('settingsPage.deleteUsername')}
                        </label>
                        <input
                            id="delete-confirmation"
                            type="text"
                            dir={deleteConfirmation ? 'auto' : i18n.dir()}
                            value={deleteConfirmation}
                            onChange={(event) => setDeleteConfirmation(event.target.value)}
                            className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                            autoComplete="off"
                            required
                        />
                        {errorDeleteMessage && (
                            <p className="text-xs text-red-400 m-2">{errorDeleteMessage}</p>
                        )}
                        <div className="flex gap-3">
                            <button
                                type="button"
                                onClick={closeDeleteDialog}
                                disabled={isDeleting}
                                className="p-2 m-2 rounded-md bg-gray-500 text-white border border-white"
                            >
                                {t('common.cancel')}
                            </button>
                            <button
                                type="submit"
                                disabled={isDeleting}
                                className="p-2 m-2 rounded-md bg-red-600/80 text-gray-200"
                            >
                                {t('settingsPage.deleteConfirmationButton')}
                            </button>
                        </div>
                    </form>
                </div>
            )}

            <Footer />
        </div>
    );
}
