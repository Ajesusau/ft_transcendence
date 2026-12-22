import { useNavigate } from 'react-router-dom';
import { useTranslation } from "react-i18next";
import { PiAvocadoFill } from "react-icons/pi";

function Footer() {
    const { t } = useTranslation();
    const navigate = useNavigate();

    return (

        <footer className="md:sticky md:bottom-0 md:z-10 w-full bg-neutral-900 text-gray-400 text-xs font-mono flex items-center justify-between">

            <div className="m-2 text-center items-center">
                © {new Date().getFullYear()} {t('footer.copyright')} {t('footer.allRightsReserved')}
            </div>

            <div className="flex items-center">
                <button
                    type="button"
                    onClick={() => navigate('/terms')}
                    className="m-2 text-lime-600 hover:underline font-semibold"
                >
                    {t('footer.termsService')}
                </button>
                <PiAvocadoFill />
                <button
                    type="button"
                    onClick={() => navigate('/policy')}
                    className="m-2 text-lime-600 hover:underline font-semibold"
                >
                    {t('footer.privacyPolicy')}
                </button>
            </div>

        </footer>

    );
}

export default Footer;
