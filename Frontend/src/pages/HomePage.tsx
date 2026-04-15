import { useState } from 'react';
import AuthButtons from '../components/AuthButtons';
import '../styles/AuthButtons.css';

function HomePage() {
  const [hasToken, setHasToken] = useState(localStorage.getItem('token') != null);

  return (
    <div className="home-page">
      {!hasToken && <AuthButtons />}
      {hasToken && (
        <button className="auth-button" style={{position: "absolute", top: "1rem", right: "1rem"}} onClick={() => {localStorage.removeItem('token'); setHasToken(false);}}>
          Logout
        </button>
      )}
      <h1>Welcome to the Home Page!</h1>
      <p>This is the main landing page of our application.</p>
    </div>
  );
}

export default HomePage;