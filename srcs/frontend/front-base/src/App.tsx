// La principal diferencia es que el margin (margen) controla el espacio externo alrededor de un elemento, mientras que el padding (relleno) controla el espacio interno entre el contenido y el borde de ese mismo elemento.

export default function App() {
    const login = () => {
        console.log("Acción ejecutada");
    }

    return (
        <div className="bg-black text-white flex items-center justify-center min-h-screen">

            <div className="p-4 bg-neutral-800 border-none rounded-xl text-center">
                <h1 className="m-2 text-2xl font-bold">Welcome to Transcenditos</h1>

                <div className="grid grid-cols-3 gap-4">
                    <div className="m-2 text-sm font-medium text-white text-right">Username</div>
                    <div className="m-2 col-span-2 border-black">
                        <input
                            type="text"
                            placeholder=""
                            className="w-full bg-white border border-gray-300 rounded-lg text-black"
                        />
                    </div>
                    <div className="m-2 text-sm font-medium text-white text-right">Password</div>
                    <div className="m-2 col-span-2 border-black">
                        <input
                            type="text"
                            placeholder="········"
                            className="w-full bg-white border border-gray-300 rounded-lg text-black"
                        />
                    </div>
                </div>

                <button
                    onClick={login}
                    className="m-2 rounded-xl border-black bg-blue-500 hover:bg-blue-400 text-black">
                    LOG IN
                </button>
                <button
                    // onClick={login}
                    className="m-2 rounded-xl border-black bg-blue-500 hover:bg-blue-400 text-black">
                    OAUTH
                </button>

            </div>

        </div>
    );
}