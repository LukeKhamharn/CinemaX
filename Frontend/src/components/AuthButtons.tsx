import { Link } from "react-router-dom";

function AuthButtons() {
    return (
        <div className="flex-horizontal gap-1">
            <button onClick={() => window.location.href = '/login'}>
                Login
            </button>
            <button onClick={() => window.location.href = '/register'}>
                Register
            </button>
        </div>

    )
}

export default AuthButtons;