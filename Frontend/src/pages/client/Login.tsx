import React, { useState } from 'react';
import '../../styles/LoginPage.css';

export default function ClientLoginPage() {
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [loginStatus, setLoginStatus] = useState('');
    const url = import.meta.env.VITE_URL;

    async function handleLogin(e: React.SubmitEvent<HTMLFormElement>) {
        e.preventDefault();
        if(email === '' || password === '') {
            setLoginStatus('Email or password cannot be empty.');
            return;
        }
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
            if(data.token == null) {
                setLoginStatus('Login failed');
                console.log('Login failed: No token received');
                return;
            }
            localStorage.setItem('token', data.token);
            window.location.href = '/client/dashboard';
        } else {
            setLoginStatus('Invalid email or password.');
            console.error('Login failed.');
        }
    }

    return (
        <div className='login-page'>
            <div className='login-form-area'>
                <div className='login-form-wrapper'>
                    <h1 id="login-title">Login</h1>
                    <form className='login-form' autoComplete='on' onSubmit={handleLogin}>
                        <label htmlFor="email">Email:</label>
                        <input type="email" id="email" name="username" autoComplete='username' value={email} onChange={(e) => setEmail(e.target.value)} />
                        <label htmlFor="password">Password:</label>
                        <input type="password" id="password" name="password" autoComplete='current-password' value={password} onChange={(e) => setPassword(e.target.value)} />
                        <div className='login-button-area'>
                            <button 
                                className="login-button" 
                                type="submit">
                                    Login
                            </button>
                            <p className="error-text">{loginStatus}</p>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
}