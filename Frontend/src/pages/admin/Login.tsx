import { useState } from 'react';
import '../../styles/LoginPage.css';
import { isAdminFromToken } from '../../auth/auth';

export default function AdminLoginPage() {
    const url = import.meta.env.VITE_URL
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [loginStatus, setLoginStatus] = useState('');

    async function handleLogin(e: React.SubmitEvent<HTMLFormElement>) {
        e.preventDefault();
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
        // Need to store token in local storage and redirect to admin dashboard
        if (response.ok) {            
            const data = await response.json();
            if(!isAdminFromToken(data.token)) {
                setLoginStatus('Not an admin user.');
                return;
            }
            localStorage.setItem('token', data.token);
            window.location.href = '/admin/dashboard';
        } else {
            console.error('Login failed.');
            setLoginStatus('Invalid email or password.');
        }
    }

    return (
        <div className='login-page'>
            <div className='login-form-area'>
                <div className='login-form-wrapper'>
                    <h1 id="login-title">Admin Login</h1>
                    <form className='login-form' autoComplete='on' onSubmit={handleLogin}>
                        <label htmlFor="email">Email:</label>
                        <input type="email" id="email" name="username" value={email} autoComplete='username' onChange={(e) => setEmail(e.target.value)} />
                        <label htmlFor="password">Password:</label>
                        <input type="password" id="password" name="password" value={password} autoComplete='current-password' onChange={(e) => setPassword(e.target.value)} />
                        <button className="login-button" type="submit">Login</button>
                    </form>
                    <p className="error-text">{loginStatus}</p>
                </div>
            </div>
        </div>
    );
}