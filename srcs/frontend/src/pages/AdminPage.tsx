import { useState, useEffect, useCallback } from 'react';
import { useAuth } from '../hooks/useAuth';
import { useNavigate } from "react-router-dom";
import { useTranslation } from "react-i18next";
import Header from "../components/Header.tsx";
import Footer from "../components/Footer";
import type { UserAdmin } from "../types/user.ts";

const BASE_AVATAR = '/user_image.jpeg';

function AdminPage(){
    const { t } = useTranslation();
    const { token, logout } = useAuth();
    const navigate = useNavigate();
    const [users, setUsers] = useState<UserAdmin[]>([]);
    const [isLoading, setIsLoading] = useState<boolean>(true);
    const [errorMessage, setErrorMessage] = useState<string>('');

    const convertImage = useCallback(async (imageUrl: string): Promise<string> => {
        if (!token) throw new Error(t('errors.unauthorized'));
        const path = imageUrl.startsWith('/') ? imageUrl : `/${imageUrl}`;
        const response = await fetch(path, {
            headers: {
                'Authorization': `Bearer ${token}`,
            },
        })
        if (!response.ok) {
            throw new Error(t('errors.loadAvatarFailed'));
        }
        return URL.createObjectURL(await response.blob());
    }, [token, t]);

    useEffect(() => {
        if (!token) {
            logout();
            return;
        }
        async function loadUsers() {
            setIsLoading(true);
            setErrorMessage('');
            try {
                const headers = { Authorization: `Bearer ${token}` };
                const [currentUserResponse, usersResponse] = await Promise.all([
                    fetch('/user/me', { headers }),
                    fetch('/user/admin/users', { headers }),
                ]);
                if (currentUserResponse.status === 401 || usersResponse.status === 401) {
                    logout();
                    return;
                }
                if (!currentUserResponse.ok || !usersResponse.ok) {
                    throw new Error(t('manage.errors.loadUsersFailed'));
                }
                const currentUser: Pick<UserAdmin, 'id'> = await currentUserResponse.json();
                const users: UserAdmin[] = await usersResponse.json();
                if (users.length === 0) {
                    setUsers([]);
                    return;
                }
                const usersWithAvatars = await Promise.all(
                    users.map(async ({ id, name, username, email, avatarUrl, twoFactor, role }) => {
                        let image = BASE_AVATAR;
                        if (avatarUrl) {
                            try {
                                image = await convertImage(avatarUrl);
                            }
                            catch {
                                image = BASE_AVATAR;
                            }
                        }
                        return { id, name, username, email, avatarUrl: image, twoFactor, role };
                    }),
                );
                setUsers(usersWithAvatars.filter((user) => user.id !== currentUser.id));
            }
            catch (error) {
                setErrorMessage(error instanceof Error ? error.message : t('errors.connectionError'));
            }
            finally {
                setIsLoading(false);
            }
        }
        loadUsers();
    }, [t, token, logout, convertImage]);

    return (
        <div className="bg-[url(/xp.jpeg)] bg-cover flex flex-col h-dvh overflow-hidden">

            <Header />

            <div className="p-4 flex flex-1 min-h-0 items-center justify-center font-mono">

                <div className="p-4 w-full max-w-2xl max-h-full flex flex-col border-4 border-[#0059E4] rounded-lg bg-[#AFCEFA]">

                    <div className="mb-4 shrink-0 text-center text-[#0059E4] text-2xl md:text-4xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        {t('manage.title')}
                    </div>

                    {isLoading &&
                        <p className="m-2 text-sm text-[#0059E4] text-center">
                            {t('common.loading')}
                        </p>
                    }

                    {errorMessage && (
                        <p className="m-2 text-sm text-red-500 text-center">
                            {errorMessage}
                        </p>
                    )}

                    {!isLoading && !errorMessage && users.length === 0 ? (
                        <p className="text-center text-[#0059E4]">
                            {t('manage.noUsers')}
                        </p>
                    ) : (

                        <ul className="grid grid-cols-1 gap-3 max-h-[70vh] overflow-y-auto">

                            {users.map(user => (
                                    <li
                                        key={user.id}
                                        className="p-3 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between rounded-lg border-2 border-[#0059E4] bg-white/80">

                                        <div className="flex w-full min-w-0 flex-col items-center gap-2 text-center sm:flex-row sm:text-start">
                                            <img
                                                src={user.avatarUrl}
                                                alt=''
                                                className="h-15 w-15 shrink-0 rounded-full border-2 border-[#0059E4] object-cover"
                                            />

                                            <div className="flex w-full min-w-0 flex-col">
                                                <p className="font-bold text-[#0059E4] wrap-anywhere">
                                                    <bdi>{user.name}</bdi>
                                                </p>

                                                <p className="break-all text-sm text-slate-700">
                                                    <bdi dir="ltr">@{user.username}</bdi>
                                                </p>

                                                <p className="break-all text-sm text-slate-700">
                                                    <bdi dir="ltr">{user.email}</bdi>
                                                </p>
                                            </div>
                                        </div>

                                        <button
                                            type="button"
                                            onClick={() => navigate(`/settings/${user.id}`)}
                                            disabled={isLoading}
                                            className="p-2 shrink-0 self-center sm:self-auto rounded border border-red-600 text-sm text-red-700 hover:bg-red-100"
                                        >
                                            {t('manage.edit')}
                                        </button>

                                    </li>
                                )
                            )}
                        </ul>
                    )}
                </div>

            </div>

            <Footer />

        </div>
    );
}

export default AdminPage;