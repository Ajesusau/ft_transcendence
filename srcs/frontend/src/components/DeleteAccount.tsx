import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import { useAuth } from "../hooks/useAuth.ts";

type DeleteAccountProps = {
    isOpen: boolean;
    onClose: () => void;
    onSuccess?: () => void;
    onFail?: (message: string) => void;
    expectedUsername: string;
};

export default function DeleteAccount({ isOpen, onClose, onSuccess, onFail, expectedUsername }: DeleteAccountProps) {
    const { t, i18n } = useTranslation();
    const { token, logout } = useAuth();
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [username, setUsername] = useState<string>('');
    const [errorMessage, setErrorMessage] = useState<string>('');

    useEffect(() => {
        if (!isOpen) {
            setUsername('');
        }
    }, [isOpen]);

    const handleDelete = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        if (!token) return;

        if (expectedUsername && username !== expectedUsername) {
            setUsername('');
            setErrorMessage(t('errors.usernameMismatch'));
            return;
        }

        setIsLoading(true);

        try {
            const response = await fetch('/user/me', {
                method: 'DELETE',
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${token}`
                },
                body: JSON.stringify({ confirmation: username }),
            });

            if (!response.ok) {
                if (response.status === 401) {
                    throw new Error(t('errors.invalidCredentials'));
                }
                if (response.status === 403) {
                    throw new Error(t('settingsPage.errors.lastAdminDelete'));
                }
                throw new Error(t('settingsPage.errors.deleteAccountFailed'));
            }
            setUsername('');
            logout();
            onSuccess?.();
        }
        catch (error) {
            const message = error instanceof Error ? error.message : t('errors.connectionError');
            onFail?.(message);
        }
        finally {
            setIsLoading(false);
        }
    };

    if (!isOpen) return null;

    return (
        <div
            className="fixed inset-0 z-50 flex items-center justify-center bg-black/50"
            onClick={onClose}
        >
            <form
                onSubmit={handleDelete}
                onClick={(e) => e.stopPropagation()}
                className="p-4 m-2 flex flex-col items-center justify-center border-none rounded-lg bg-neutral-900/90"
            >

                <h1 className="m-2 text-2xl text-center text-red-700 font-bold">
                    {t('settingsPage.deleteSubtitle')}
                </h1>

                <p className="m-2 text-center text-white text-l">
                    {t('settingsPage.deleteDescription')}
                </p>

                <p className="m-2 text-center text-white text-l">
                    {t('settingsPage.deleteUsername')}
                </p>

                <div className="mb-2">
                    <input
                        id="username"
                        type="text"
                        dir={username ? 'auto' : i18n.dir()}
                        value={username}
                        onChange={(e: React.ChangeEvent<HTMLInputElement>) => setUsername(e.target.value)}
                        className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                        required
                    />
                </div>

                <p className="m-2 text-center text-white text-l">
                    {t('settingsPage.deleteConfirmation')}
                </p>

                {errorMessage && (
                    <p className="text-xs text-red-700 m-2">{errorMessage}</p>
                )}

                <button
                    type="submit"
                    disabled={isLoading}
                    className="p-2 border-none rounded-md bg-red-600/80 text-gray-200 hover:text-black hover:animate-spin"
                >
                    {t('settingsPage.deleteConfirmationButton')}
                </button>

            </form>

        </div>
    );
}