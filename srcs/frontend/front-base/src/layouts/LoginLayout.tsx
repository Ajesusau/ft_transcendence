// Diseno limpio y centrado solo para el Login
// La principal diferencia es que el margin (margen) controla el espacio externo alrededor de un elemento, mientras que el padding (relleno) controla el espacio interno entre el contenido y el borde de ese mismo elemento.

<div className="bg-[url(https://media.istockphoto.com/id/1195639942/es/vector/bolas-de-tenis-fondo-vectorial-realista.jpg?s=2048x2048&w=is&k=20&c=MO3VwuR-fzbe7KwxBx7eMDGPUeUCxQOnzWC4MFS2kuk=)] flex items-center justify-center min-h-screen font-mono">

    <div ="grid">

        <div className="m-2 text-white text-5xl font-bold text-shadow-lg text-shadow-black">
            TRANSCENDENCITOS
        </div>

        <div className="p-4 m-2 bg-neutral-800/70 border-none rounded-lg items-center justify-center text-center">

            <div className = "bg-cover bg bg-center bg-[url(https://w7.pngwing.com/pngs/696/429/png-transparent-computer-icons-user-account-colombo-filippetti-spa-human-icon-share-icon-artwork-user-account-thumbnail.png)]">
            </div>

            <div>
                <h1 className="m-2 text-2xl text-white font-bold">Welcome back</h1>
                <p className="m-2 text-white italic">Please enter your details</p>
            </div>

            <div className="m-2">
                <input
                    type="text"
                    placeholder="Email address"
                    className="p-2 w-full text-center bg-white border-none rounded-sm text-black"
                />
            </div>

            <div className="m-2">
                <input
                    type="text"
                    placeholder="Password"
                    className="p-2 w-full text-center bg-white border-none rounded-sm text-black"
                />
            </div>

            <div className="m-2">
                <button
                    className="p-2 h- w-full rounded-sm border-black bg-lime-600 hover:bg-gray-300 text-gray-200  font-semibold">
                    SIGN IN
                </button>
            </div>

            <div className="m-2">
                <button
                    className="p-2 w-full rounded-sm border-black bg-lime-600/30 hover:bg-gray-300 text-gray-400 font-semibold">
                    Sign in with OAuth
                </button>
            </div>

        </div>

    </div>

</div>