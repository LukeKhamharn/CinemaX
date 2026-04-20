import { Link } from 'react-router-dom';
import { useState } from 'react';
import AuthButtons from './AuthButtons';
import LogoutButton from './LogoutButton';
import '../styles/MenuBar.css';

export default function ClientMenuBar() {
    const [hasToken, setHasToken] = useState(localStorage.getItem('token') != null);
    return(
        <div className='menu-bar-container flex-horizontal'>
            <div className="menu-bar flex-horizontal">
                <Link className="menu-link" to="/">
                    Home
                </Link>
            </div>
            {!hasToken && <AuthButtons />}
            {hasToken && <LogoutButton setHasToken={setHasToken} />}
        </div>
    )
}