import { Link } from 'react-router-dom';
import '../../styles/components/MenuBar.css';
import ProfileButton from '../ProfileButton';

export default function ClientMenuBar() {

    return(
        <div className='menu-bar-container flex-horizontal'>
            <div className="menu-bar flex-horizontal">
                <Link className="menu-link" to="/">
                    Home
                </Link>
                <Link className="menu-link" to="/client/dashboard">
                    Dashboard
                </Link>
                <Link className="menu-link" to="/client/browse">
                    Browse Movies
                </Link>
            </div>
            <ProfileButton />
        </div>
    )
}