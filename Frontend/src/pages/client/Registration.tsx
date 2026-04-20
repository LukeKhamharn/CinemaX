import { useState } from "react";
import '../../styles/client/ClientRegistrationPage.css';

export default function ClientRegistrationPage() {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [address, setAddress] = useState('');
  const [password, setPassword] = useState('');
  const [inRewardProgram, setInRewardProgram] = useState(false);
  const url = import.meta.env.VITE_URL;

  type Account = {
    email: string;
    password: string;
  }

  type Client = {
    email: string;
    name: string;
    address: string;
    description: string;
    in_reward_program: boolean;
  }

  async function handleSubmit() {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (!emailRegex.test(email)) {
      alert('Please enter a valid email address.');
      return;
    }
    if (password.length < 6) {
      alert('Password must be at least 6 characters long.');
      return;
    }
    // Proceed with registration logic (e.g., API call)
    const response = await fetch(`${url}/api/auth/register`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        account: {
          email: email,
          password: password,
        } as Account,
        client: {
          email: email,
          name: name,
          address: address,
          description: "",
          in_reward_program: inRewardProgram,
        } as Client
      }),
    });

    if (response.ok) {
      console.log('Registration successful!');
      window.location.href = '/';
    } else {
      console.error('Registration failed.');
    }
  }

  return (
    <div className="client-registration-page">
      <div className="registration-form-area">
        <div className="registration-form-container">
          <form className="registration-form">
            <label htmlFor="name">Name:</label>
            <input type="text" id="name" value={name} autoComplete='name' onChange={(e) => setName(e.target.value)}/>
            <label htmlFor="email">Email:</label>
            <input type="email" id="email" value={email} autoComplete='email' onChange={(e) => setEmail(e.target.value)}/>
            <label htmlFor="password">Password:</label>
            <input type="password" id="password" value={password} autoComplete='current-password' onChange={(e) => setPassword(e.target.value)}/>
            <label htmlFor="address">Address:</label>
            <input type="text" id="address" value={address} autoComplete='address' onChange={(e) => setAddress(e.target.value)}/>
            <div className="flex-horizontal flex-center">
              <label htmlFor="reward-program-check-box" style={{ fontSize: "1rem", width: "fit-content" }}>Join Reward Program:</label>
              <input type="checkbox" id="reward-program-check-box" name="reward-program" checked={inRewardProgram} onChange={(e) => setInRewardProgram(e.target.checked)}/>
            </div>
          </form>
          <button id="register-button" onClick={handleSubmit}>Register</button>
        </div>
      </div>
  </div>
  );
}
