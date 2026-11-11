import { useNavigate } from 'react-router-dom'

function InitButton({text, page}) {

    const navigate = useNavigate();

    function retirectPage() {
        navigate(page);
    }

    return (
        <div className="m-2">
            <button
                onClick={retirectPage}
                className="button-custom">
                {text}
            </button>
        </div>
    );
}

export default InitButton;