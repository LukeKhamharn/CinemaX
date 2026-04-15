import { Link } from "react-router-dom";
import '../styles/AuthButtons.css';

function AuthButtons() {
    return (
        <div className="auth-button-container">
            <Link className="auth-button" to="/login">
                Login
            </Link>
            <Link className="auth-button" to="/register">
                Register
            </Link>
        </div>

    )
}

export default AuthButtons;