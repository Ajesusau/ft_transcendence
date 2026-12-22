import React, { useState } from 'react';
import { useAuth } from '../hooks/useAuth';
import { useTranslation } from "react-i18next";

type NewTourProps = {
    isOpen: boolean;
    onClose: () => void;
    onSuccess?: () => void;
};

export default function NewTournament({ isOpen, onClose, onSuccess }: NewTourProps) {
    const { t, i18n } = useTranslation();
    const { token, logout } = useAuth();
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>('');

    const [name, setName] = useState<string>('');
    const [description, setDescription] = useState<string>('');
    const [location, setLocation] = useState<string>('');
    const [init, setInit] = useState<string>('');
    const [inscription, setInscription] = useState<string>('');

    const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        if (!token) {
            setErrorMessage(t('errors.notAuthenticated'));
            logout();
            return;
        }
        setIsLoading(true);
        setErrorMessage('');

        try {
            const response = await fetch('/tournament/inscription/admin/create', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({
                    name,
                    description,
                    location,
                    initEventTime: new Date(init).toISOString(),
                    inscriptionEventTime: new Date(inscription).toISOString()
                }),
            });
            if (!response.ok) {
                setIsLoading(false);
                if (response.status === 401){
                    logout();
                    throw new Error(t('errors.sessionExpired'));
                }
                throw new Error(t('tournaments.errors.createFailed'));
            }
            setName('');
            setDescription('');
            setLocation('');
            setInscription('');
            setInit('');
            setIsLoading(false);
            setErrorMessage('');
            onSuccess?.();
        }
        catch (error) {
            setErrorMessage(error instanceof Error ? error.message : t('errors.authenticationError'));
        }
        finally {
            setIsLoading(false);
        }
    }

    if (!isOpen) return null;

    return (
        <div className="fixed inset-0 z-50 flex flex-1 flex-col items-center justify-center bg-black/50 font-mono">

            <div className="p-2 m-2 w-full max-w-2xl items-center justify-center border-4 border-[#0059E4] rounded-lg bg-[#AFCEFA]">

                <div className="m-2 items-center text-center text-[#0059E4] text-xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                    {t('tournaments.new')}
                </div>

                <div>
                    <p className="m-2 text-center text-neutral-800 text-xs italic">
                        {t('tournaments.new-text')}
                    </p>
                </div>

                <form
                    onSubmit={handleSubmit}
                    className="m-4 border-none text-black"
                >

                    <div className="mb-2 w-full">
                        <label htmlFor="name" className="block text-xs font-medium text-start">
                            {t('common.name')}
                        </label>
                        <input
                            id="name"
                            type="text"
                            dir={name ? 'auto' : i18n.dir()}
                            value={name}
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setName(e.target.value)}
                            className="p-2 w-full bg-white border border-black rounded-sm text-start text-xs"
                            maxLength={50}
                            required
                        />
                    </div>

                    <div className="mb-2 w-full">
                        <label htmlFor="description" className="block text-xs font-medium text-start">
                            {t('tournaments.description')}
                        </label>
                        <textarea
                            id="description"
                            name="description"
                            dir={description ? 'auto' : i18n.dir()}
                            rows={10}
                            cols={30}
                            value={description}
                            onChange={(e: React.ChangeEvent<HTMLTextAreaElement>) => setDescription(e.target.value)}
                            className="p-2 w-full bg-white border border-black rounded-sm text-start text-xs"
                            maxLength={250}
                            required
                        />
                    </div>

                    <div className="mb-2 w-full">
                        <label htmlFor="location" className="block text-xs font-medium text-start">
                            {t('tournaments.location')}
                        </label>
                        <input
                            id="location"
                            type="text"
                            dir={location ? 'auto' : i18n.dir()}
                            value={location}
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setLocation(e.target.value)}
                            className="p-2 w-full bg-white border border-black rounded-sm text-start text-xs"
                            maxLength={100}
                            required
                        />
                    </div>

                    <div className="mb-2 w-full">
                        <label htmlFor="inscription" className="block text-xs font-medium text-start">
                            {t('tournaments.inscription-end')}
                        </label>
                        <input
                            id="inscription"
                            dir="ltr"
                            type="datetime-local"
                            max="9999-12-31T23:59"
                            value={inscription}
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setInscription(e.target.value)}
                            className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                            required
                        />
                    </div>

                    <div className="mb-2 w-full">
                        <label htmlFor="init" className="block text-xs font-medium text-start">
                            {t('tournaments.date')}
                        </label>
                        <input
                            id="init"
                            dir="ltr"
                            type="datetime-local"
                            max="9999-12-31T23:59"
                            value={init}
                            onChange={(e: React.ChangeEvent<HTMLInputElement>) => setInit(e.target.value)}
                            className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                            required
                        />
                    </div>

                    {errorMessage && (
                        <p className="text-sm text-red-500 text-center">
                            {errorMessage}
                        </p>
                    )}

                    <div className="w-full flex items-center justify-center">
                        <button
                            type="submit"
                            disabled={isLoading}
                            className="p-2 m-2 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                            {isLoading ? t('common.loading') : t('tournaments.save')}
                        </button>
                        <button
                            type="button"
                            onClick={onClose}
                            className="p-2 m-2 rounded-sm bg-red-500 text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                            {t('common.cancel')}
                        </button>
                    </div>

                </form>

            </div>

        </div>
    );
}
