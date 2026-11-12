import { useEffect, useRef, type RefObject } from 'react';

interface SettingsModalProps {
    isOpen: boolean;
    onClose: () => void;
    anchorRef: RefObject<HTMLButtonElement | null>;
}

function Settings({ isOpen, onClose, anchorRef }: SettingsModalProps) {
    const modalRef = useRef<HTMLDivElement>(null);

    // Cierra al hacer click fuera
    useEffect(() => {
        if (!isOpen) return;

        function handleClickOutside(event: MouseEvent) {
            const target = event.target as Node;
            if (
                modalRef.current &&
                !modalRef.current.contains(target) &&
                anchorRef.current &&
                !anchorRef.current.contains(target)
            ) {
                onClose();
            }
        }

        document.addEventListener('mousedown', handleClickOutside);
        return () => document.removeEventListener('mousedown', handleClickOutside);
    }, [isOpen, onClose, anchorRef]);

    // Cierra con la tecla Escape
    useEffect(() => {
        if (!isOpen) return;
        function handleKeyDown(e: KeyboardEvent) {
            if (e.key === 'Escape') onClose();
        }
        document.addEventListener('keydown', handleKeyDown);
        return () => document.removeEventListener('keydown', handleKeyDown);
    }, [isOpen, onClose]);

    if (!isOpen) return null;

    return (
        <div
            ref={modalRef}
            className="fixed top-14 right-4 z-[9999] w-72 bg-blue-400/80 border border-black/50 rounded-xl shadow-2xl shadow-black/60 font-mono text-neutral-800"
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

            <div className="mx-8 mb-8 flex flex-col gap-4"> {/* AQUI TIENE QUE LLAMAR AL BACK */}

                <div className="flex items-center justify-center">
                    <img
                        src="../../public/user_image.jpeg"
                        className="w-10 h-10 rounded-full object-contain"
                    />
                </div>

                <div className="flex flex-col items-center justify-center">
                    <h1 className="text-sm font-semibold">Username</h1>
                    <p className="text-xs">user@transcendence.dev</p>
                </div>

                <div className="flex items-center justify-center">
                    <button
                        type="button"
                        className="w-full text-center text-xs text-blue-800 font-bold px-2 py-1.5 rounded border border-blue-800 bg-blue-800/30 hover:text-white hover:bg-blue-800/80 cursor-pointer"
                    >
                        Edit profile
                    </button>
                </div>

                <div className="flex items-center justify-center">
                    <button
                        type="button"
                        className=" w-full text-center text-xs text-red-800 font-bold px-2 py-1.5 rounded border border-red-800 bg-red-800/30 hover:text-white hover:bg-red-800/80 cursor-pointer"
                    >
                        Log out
                    </button>
                </div>

            </div>
        </div>
    );
}

export default Settings;