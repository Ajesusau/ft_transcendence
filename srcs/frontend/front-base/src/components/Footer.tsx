import { useNavigate } from 'react-router-dom';
import { PiAvocadoFill } from "react-icons/pi";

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
                    onClick={() => navigate('/terms')}
                    className="m-2 text-lime-600 hover:underline font-semibold"
                >
                    Terms of Service
                </button>
                <PiAvocadoFill />
                <button
                    type="button"
                    onClick={() => navigate('/policy')}
                    className="m-2 text-lime-600 hover:underline font-semibold"
                >
                    Privacy Policy
                </button>
            </div>

        </footer>

    );
}

export default Footer;
