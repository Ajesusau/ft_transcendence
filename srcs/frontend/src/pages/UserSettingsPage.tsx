import React,{ useState, useEffect, useRef } from 'react';
import { useParams } from 'react-router-dom';
import { useTranslation } from "react-i18next";
import { useAuth } from '../hooks/useAuth';
import Header from '../components/Header.tsx';
import Footer from '../components/Footer.tsx';
import Enable2FA from "../components/Enable2FA.tsx";
import DeleteAccount from "../components/DeleteAccount.tsx";
import type {UserAdmin} from "../types/user.ts";

const BASE_AVATAR = "/user_image.jpeg";

export default function UserSettingsPage() {
    const { id } = useParams();
    const { t } = useTranslation();
    const { token, logout } = useAuth();
    const [user, setUser] = useState<UserAdmin>();
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>('');

    const [twoFAMessage, setTwoFAMessage] = useState<string>('');
    const [errorTwoFAMessage, setErrorTwoFAMessage] = useState<string>('');
    const [deleteAccount, setDeleteAccount] = useState<boolean>(false);
    const [errorDeleteMessage, setErrorDeleteMessage] = useState<string>('');


    const [name, setName] = useState<string>('');
    const [username, setUsername] = useState<string>('');
    const [expectedUsername, setExpectedUsername] = useState<string>('');
    const [email, setEmail] = useState<string>('');
    const [profileMessage, setProfileMessage] = useState<string>('');
    const [errorProfileMessage, setErrorProfileMessage] = useState<string>('');

    const [avatarUrl, setAvatarUrl] = useState<string>(BASE_AVATAR);
    const [avatarMessage, setAvatarMessage] = useState<string>('');
    const [errorAvatarMessage, setErrorAvatarMessage] = useState<string>('');

    const [twoFactor, setTwoFactor] = useState(false);




    async function convertImage(imageUrl: string): Promise<string> {
        const response = await fetch(`/${imageUrl}`, {
            headers: {
                'Authorization': `Bearer ${token}`,
            },
        })
        if (!response.ok) {
            throw new Error('Failed to load avatar');
        }
        const blob = await response.blob();
        return URL.createObjectURL(blob);
    }

    useEffect(() => {
        if (!token) {
            logout();
            return;
        }

        const getUserData = async () => {
            setIsLoading(true);
            setErrorMessage('');
            try {
                setErrorProfileMessage('');
                const response = await fetch(`/user/admin/users/${id}`, {
                    method: 'GET',
                    headers: { Authorization: `Bearer ${token}` },
                });
                if (!response.ok) {
                    throw new Error('Failed to load user data');
                }
                const data = await response.json();
                setUser(data);
                setExpectedUsername(data.name);
                setTwoFactor(data.twoFactor)
            }
            catch (error) {
                setErrorProfileMessage(error instanceof Error ? error.message : 'Connection error');
            }
        };
        getUserData();
    }, [id, token, logout]);

    const handleProfileSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        if (!token) return;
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
                body: JSON.stringify({ name, username, email }),
            });
            if (!response.ok) {
                const errorData = await response.json();
                throw new Error(errorData?.message || 'Failed to update profile');
            }
            const data = await response.json();
            setUser(data);
            setProfileMessage('Profile updated successfully');
        }
        catch (error) {
            setErrorProfileMessage(error instanceof Error ? error.message : 'Connection error');
        }
        finally {
            setIsLoading(false);
        }
    };

    const handleDisable2FA = async () => {
        if (!token) return;
        setIsLoading(true);
        setTwoFAMessage('');
        setErrorTwoFAMessage('');

        try {
            const response = await fetch(`/user/admin/users/${id}/2fa`, {
                method: 'DELETE',
                headers: { Authorization: `Bearer ${token}` },
            });

            if (!response.ok) {
                const errorData = await response.json();
                if (response.status === 401) {
                    throw new Error('Invalid Credentials');
                }
                throw new Error(errorData?.message || 'Failed to delete avatar');
            }
            setUser(twoFactor = false);
            setTwoFAMessage('2fa disable successfully');
        }
        catch (error) {
            setErrorTwoFAMessage(error instanceof Error ? error.message : 'Connection error');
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
            const response = await fetch(`/user/admin/users/${id}/avatar`, {
                method: 'DELETE',
                headers: { Authorization: `Bearer ${token}` },
            });

            if (!response.ok) {
                const errorData = await response.json();
                if (response.status === 401) {
                    throw new Error('Invalid Credentials');
                }
                throw new Error(errorData?.message || 'Failed to delete avatar');
            }
            setAvatarUrl(BASE_AVATAR);
            setAvatarMessage('Avatar deleted successfully');
        }
        catch (error) {
            setErrorAvatarMessage(error instanceof Error ? error.message : 'Connection error');
        }
        finally {
            setIsLoading(false);
        }
    };


    return (
        <div className="bg-[url(../../public/xp.jpeg)] bg-cover flex flex-col h-dvh overflow-hidden">

            <Header />

            <div className="p-4 flex flex-1 min-h-0 items-center justify-center font-mono">

                <div className="p-2 w-full max-w-4xl max-h-full flex flex-col border-4 border-[#0059E4] rounded-lg bg-[#AFCEFA]">
                    <div className="m-2 shrink-0 text-center text-[#0059E4] text-xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        {t('manage.settings.title')}
                    </div>

                    <div className="p-2 flex-1 min-h-0 overflow-y-auto grid grid-cols-1 md:grid-cols-2 gap-2 md:gap-8 grid-rows-[repeat(2,auto)]">

{/*CHANGE INFORMATION*/}

                        <form
                            onSubmit={handleProfileSubmit}
                            className="p-2 ps-4 pe-4 rounded border border-[#0059E4]"
                        >
                            <div className="flex flex-col items-center justify-center">
                                <b className="m-2 text-sm text-[#0059E4]">
                                    {t('manage.settings.profile')}
                                </b>
                            </div>

{/*CHANGE NAME*/}
                            <div className="mb-2 w-full">
                                <label htmlFor="name" className="text-xs">
                                    {t('common.name')}
                                </label>
                                <input
                                    id="name"
                                    type="text"
                                    value={user?.name}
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
                                    value={user?.username}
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
                                    value={user?.email}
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

                            <div className="flex flex-col items-center justify-center">
                                <button
                                    type="submit"
                                    disabled={isLoading}
                                    className="p-2 m-2 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                                    {t('manage.settings.update')}
                                </button>
                            </div>

                        </form>

{/*DELETE AVATAR*/}
                        <div className="p-2 ps-4 pe-4 rounded border border-red-700">

                            <div className="flex flex-col items-center justify-center">

                                <b className="m-2 text-sm text-red-700">
                                    {t('settingsPage.deleteAvatar')}
                                </b>
                                <p className="m-2 text-xs">
                                    {t('manage.settings.deleteAvatarDescription')}
                                </p>

                                <img
                                    src={avatarUrl}
                                    alt=""
                                    className="m-2 w-15 h-15 rounded-full border border-black object-contain bg-white"
                                />

                                <button
                                    type="button"
                                    disabled={isLoading}
                                    onClick={handleDeleteAvatar}
                                    className="p-2 m-2 rounded-sm bg-red-700 text-xs font-semibold text-gray-200 hover:text-black">
                                    {t('settingsPage.deleteAvatar')}
                                </button>

                                {avatarMessage && (
                                    <p className="text-xs text-lime-600 mt-2">{avatarMessage}</p>
                                )}

                                {errorAvatarMessage && (
                                    <p className="text-xs text-red-700 mt-2">{errorAvatarMessage}</p>
                                )}
                            </div>
                        </div>

{/*2FA*/}
                        <div className="p-2 ps-4 pe-4 flex flex-col rounded border border-[#0059E4] items-center justify-center">
                            <b className="m-2 text-sm text-[#0059E4]">
                                {t('settingsPage.twoFA')}
                            </b>
                            <p className="m-2 text-xs">
                                {t('manage.settings.twoFA')}
                            </p>

                            <button
                                type="button"
                                onClick={handleDisable2FA}
                                disabled={user?.twoFactor}
                                className="p-2 m-2 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                                {t('settingsPage.disable')}
                            </button>

                            {twoFAMessage && (
                                <p className="text-xs text-lime-600 mt-2">{twoFAMessage}</p>
                            )}

                            {errorTwoFAMessage && (
                                <p className="text-xs text-red-700 mt-2">{errorTwoFAMessage}</p>
                            )}
                        </div>

{/*DELETE ACCOUNT*/}
                        <div className="p-2 ps-4 pe-4 flex flex-col rounded border border-red-700 items-center justify-center">
                            <b className="m-2 text-sm text-red-700">
                                {t('manage.settings.deleteTitle')}
                            </b>
                            <p className="m-2 text-xs">
                                {t('manage.settings.deleteDescription')}
                            </p>

                            <button
                                type="button"
                                onClick={() => setDeleteAccount(true)}
                                className="p-2 m-2 rounded-sm bg-red-700 text-sm font-semibold text-gray-200 hover:text-black">
                                {t('settingsPage.deleteButton')}
                            </button>

                            {errorDeleteMessage && (
                                <p className="text-xs text-red-700 m-2">{errorDeleteMessage}</p>
                            )}

                        </div>

                    </div>

                </div>

            </div>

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