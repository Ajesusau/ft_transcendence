import React, { useState, useEffect } from "react";
import { useTranslation } from "react-i18next";
import { useAuth } from "../hooks/useAuth.ts";
import { QRCodeSVG } from "qrcode.react";

type Enable2FAProps = {
    isOpen: boolean;
    mode: 'enable' | 'disable';
    onClose: () => void;
    onSuccess?: () => void;
};

export default function Enable2FA({ isOpen, mode, onClose, onSuccess }: Enable2FAProps) {
    const { t } = useTranslation();
    const { token } = useAuth();
    const [code, setCode] = useState<string[]>(Array(6).fill(''));
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [errorMessage, setErrorMessage] = useState<string>('');

    const [qrUri, setQrUri] = useState<string | null>(null);

    useEffect(() => {
        if (!isOpen) {
            setQrUri(null);
            setCode(Array(6).fill(''));
            setErrorMessage('');
            return;
        }

        if (!token) {
            setErrorMessage('You are not authenticated. Please sign in again.');
            return;
        }

        if (mode !== 'enable')  return;

        const generateQr = async () => {
            try {
                const response = await fetch('/user/2fa/generate', {
                    method: 'GET',
                    headers: {
                        Authorization: `Bearer ${token}`,
                    },
                });

                if (!response.ok) {
                    throw new Error('Could not generate QR code. Please try again.');
                }

                const data = await response.json();
                setQrUri(data.QrUri);
            } catch (error) {
                setErrorMessage(error instanceof Error ? error.message : 'Connection error');
            }
        };
        generateQr();
    }, [isOpen, token, mode]);

    useEffect(() => {
        if (!isOpen) return;

        const handleEscape = (e: KeyboardEvent) => {
            if (e.key === 'Escape') {
                onClose();
            }
        };

        window.addEventListener('keydown', handleEscape);
        return () => window.removeEventListener('keydown', handleEscape);
    }, [isOpen, onClose]);

    const handleCodeChange = (value: string, index: number) => {
        if (!/^\d?$/.test(value)) return; // Solo nums
        const newCode = [...code];
        newCode[index] = value;
        setCode(newCode);
        if (value && index < 5) {
            document.getElementById(`code-${index + 1}`)?.focus();
        }
    };

    const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>, index: number) => {
        if (e.key === 'Backspace' && !code[index] && index > 0) {
            document.getElementById(`code-${index - 1}`)?.focus();
        }
    };

    const handleSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
        e.preventDefault();
        if (!token) {
            setErrorMessage('You are not authenticated. Please sign in again.');
            return;
        }
        setIsLoading(true);
        setErrorMessage('');

        const endpoint = mode === 'enable' ? '/user/2fa/enable' : '/user/2fa/disable';

        const fullCode = code.join('');
        if (fullCode.length !== 6) {
            setErrorMessage('Enter the 6-digit code');
            setIsLoading(false);
            return;
        }

        try {
            const response = await fetch(endpoint, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ code: parseInt(fullCode,10) }),
            });
            if (!response.ok) {
                setCode(Array(6).fill(''));
                if (response.status === 401){
                    throw new Error('Invalid or expired code. Please try again with a fresh code.');
                }
                else{
                    throw new Error(`Two-factor authentication failed. Please try again.`);
                }
            }
            setQrUri(null);
            setCode(Array(6).fill(''));
            onSuccess?.();
        }
        catch (error) {
            setErrorMessage(error instanceof Error ? error.message : 'Authentication error');
        }
        finally {
            setIsLoading(false);
        }
    }

    if (!isOpen) return null;

    return (
        <div
            className="fixed inset-0 z-50 flex items-center justify-center bg-black/50"
            onClick={onClose}
        >
            <form
                onSubmit={handleSubmit}
                onClick={(e) => e.stopPropagation()}
                className="p-4 m-2 flex flex-col items-center justify-center border-none rounded-lg bg-neutral-900/90"
            >

                <h1 className="m-2 text-2xl text-center text-lime-600 font-bold">
                    {mode === 'enable' ? t('twoFA.enableTitle') : t('twoFA.disableTitle')}
                </h1>

                {mode === 'enable' && (
                    <>
                        <p className="m-2 text-center text-white text-l">
                            {t('twoFA.scanQR')}
                        </p>
                        {qrUri && (
                            <div className="bg-white p-2 rounded mx-auto my-2">
                                <QRCodeSVG value={qrUri} size={200} />
                            </div>
                        )}
                    </>
                )}

                <p className="m-2 text-center text-white text-l">
                    {t('twoFA.enterCode')}
                </p>

                <div className="mb-2 w-full">
                    <div dir="ltr" className="flex gap-2 justify-center mt-1">
                        {code.map((digit, index) => (
                            <input
                                key={index}
                                id={`code-${index}`}
                                type="text"
                                inputMode="numeric"
                                maxLength={1}
                                value={digit}
                                onChange={(e: React.ChangeEvent<HTMLInputElement>) =>
                                    handleCodeChange(e.target.value, index)
                                }
                                onKeyDown={(e: React.KeyboardEvent<HTMLInputElement>) =>
                                    handleKeyDown(e, index)
                                }
                                className="p-2 w-8 bg-none border border-white/20 rounded-sm text-center text-xs text-gray-200"
                                required
                            />
                        ))}
                    </div>
                </div>

                {errorMessage && (
                    <p className="text-sm text-red-500 text-center">{errorMessage}</p>
                )}

                <button
                    type="submit"
                    disabled={isLoading}
                    className="button-custom bg-lime-600/80 text-gray-200 hover:bg-gray-300 hover:text-lime-600"
                >
                    {isLoading ? t('common.loading') : mode === 'enable' ? t('twoFA.enableButton') : t('twoFA.disableButton')}
                </button>

                <button
                    type="button"
                    onClick={onClose}
                    className="button-custom bg-red-600/80 text-gray-200 hover:bg-gray-300 hover:text-lime-600"
                >
                    {t('common.cancel')}
                </button>

            </form>
        </div>
    );
}
