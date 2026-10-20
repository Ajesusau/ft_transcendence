import { useNavigate } from 'react-router-dom';
import { PiAvocadoFill } from "react-icons/pi";
import { CiStar } from "react-icons/ci";

function Footer() {

    const navigate = useNavigate();

    return (

        <footer className="w-full bg-neutral-900 text-gray-400 text-xs font-mono flex items-center justify-between">


            <div className="m-2 text-center items-center">
                © {new Date().getFullYear()} Copyright. All rights reserved.
            </div>

            <div className="flex items-center">
                <button
                    type="button"
                    onClick={() => navigate('/')}
                    className="m-2 text-lime-600 hover:underline font-semibold"
                >
                    Terms and Conditions
                </button>
                <CiStar />
                <button
                    type="button"
                    onClick={() => navigate('/')}
                    className="m-2 text-lime-600 hover:underline font-semibold"
                >
                    Privacy Policy
                </button>
            </div>

        </footer>

    );
}

export default Footer;

{/*
    <footer className="w-full bg-neutral-900 text-gray-400 text-xs font-mono py-4 px-6 flex items-center justify-between">
        <div className="flex items-center gap-2">
            <PiAvocadoFill className="text-lime-500 text-lg" />
            <span className="text-white font-semibold">Transcendencitos</span>
        </div>
        <span>  ft_transcendence — 42 School</span>
        <span className="text-lime-600 italic">made with <PiAvocadoFill className="text-lime-500 text-lg" /> </span>
    </footer>
*/}
