import { useState } from 'react';
import '../../styles/LoginPage.css';

export default function ClientLoginPage() {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const url = import.meta.env.VITE_URL;

    async function handleLogin() {
        const response = await fetch(`${url}/api/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                email: email,
                password: password,
            }),
        });
        // Need to store token in local storage and redirect to home page
        if (response.ok) {            
            const data = await response.json();
            localStorage.setItem('token', data.token);
            window.location.href = '/';
        } else {
            console.error('Login failed.');
        }
    }

    return (
        <div className='login-page'>
            <div className='login-form-area'>
                <div className='login-form-wrapper'>
                    <h1 id="login-title">Login</h1>
                    <form className='login-form'>
                        <label htmlFor="email">Email:</label>
                        <input type="email" id="email" name="email" autoComplete='email' value={email} onChange={(e) => setEmail(e.target.value)} />
                        <label htmlFor="password">Password:</label>
                        <input type="password" id="password" name="password" autoComplete='current-password' value={password} onChange={(e) => setPassword(e.target.value)} />
                    </form>
                    <button id="login-button" type="submit" onClick={handleLogin}>Login</button>
                </div>
            </div>
        </div>
    );
}