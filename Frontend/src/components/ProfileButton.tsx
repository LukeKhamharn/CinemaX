import { Link } from 'react-router-dom';
import { useState } from 'react';
import { jwtDecode } from 'jwt-decode';
import '../styles/components/ProfileButton.css';

export default function ProfileButton() {
    const [profileMenuOpen, setProfileMenuOpen] = useState(false);
    const userEmail = jwtDecode(localStorage.getItem('token') || '').sub;
    
    return (
        <div className="profile-button-wrapper">
            <button onClick={() => setProfileMenuOpen(!profileMenuOpen)}>
                Profile
            </button>
            {profileMenuOpen && (
                <div className="profile-menu flex-vertical">
                    <p className="profile-user-email">{userEmail}</p>
                    <Link className="profile-menu-item" to="/client/profile">
                        View Profile
                    </Link>
                    <Link className="profile-menu-item" to="/client/payment-methods">
                        Payment Methods
                    </Link>
                    <Link className="profile-menu-item" to="/" onClick={() => {localStorage.removeItem('token');}}>
                        Logout
                    </Link>
                </div>
            )}
        </div>
    );
}