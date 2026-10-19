import InitButton from "../components/InitButton.tsx";

export default function InitPage() {

    return (
        <div className="bg-custom">

            <div className="m-2 text-white text-5xl font-bold text-shadow-lg text-shadow-black hover:zoom-100 hover:scale-110 transition-transform duration-300">
                TRANSCENDENCITOS
            </div>

            <div className="login-box">

                <h1 className="m-2 text-2xl text-center text-white font-bold">What do you want to do?</h1>
                <InitButton text="LOG IN" page="/login"/>
                <InitButton text="REGISTER" page="/register"/>

            </div>

        </div>
    );
}