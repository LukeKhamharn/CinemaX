import { Link } from 'react-router-dom';
import LogoutButton from '../LogoutButton';
import { useState } from 'react';
import '../../styles/components/MenuBar.css';

export default function AdminMenuBar() {
    const [hasToken, setHasToken] = useState(localStorage.getItem('token') != null);
    return(
        <div className='menu-bar-container flex-horizontal'>
            <div className="menu-bar flex-horizontal">
                <Link className="menu-link" to="/admin/dashboard">
                    Admin Dashboard
                </Link>
                <Link className="menu-link" to="/admin/add-screening">
                    Add Screening
                </Link>
                <Link className="menu-link" to="/admin/view-screenings">
                    View Screenings
                </Link>
                <Link className="menu-link" to="/admin/analytics">
                    Analytics
                </Link>
            </div>
            {hasToken && <LogoutButton setHasToken={setHasToken} />}
        </div>
    )
}