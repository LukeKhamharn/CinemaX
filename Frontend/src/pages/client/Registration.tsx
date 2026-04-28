import { useState } from "react";
import { useNavigate } from "react-router-dom";
import '../../styles/client/ClientRegistrationPage.css';
import HomeButton from "../../components/HomeButton";

type Account = {
  email: string;
  password: string;
}

type Client = {
  email: string;
  name: string;
  address: string;
  description: string;
  inRewardProgram: boolean;
}

export default function ClientRegistrationPage() {
  const url = import.meta.env.VITE_URL;

  // States
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [address, setAddress] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [inRewardProgram, setInRewardProgram] = useState<boolean>(false);
  const [statusMessage, setStatusMessage] = useState('');
  const [isError, setIsError] = useState(false);
  const navigate = useNavigate();


  async function handleSubmit(e: React.SubmitEvent<HTMLFormElement>) {
    e.preventDefault();
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (!emailRegex.test(email)) {
      setIsError(true);
      setStatusMessage('Please enter a valid email address.');
      return;
    }
    if (password.length < 6) {
      setIsError(true);
      setStatusMessage('Password must be at least 6 characters long.');
      return;
    }
    if (password !== confirmPassword) {
      setIsError(true);
      setStatusMessage('Passwords do not match.');
      return;
    }
    try {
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
            inRewardProgram: inRewardProgram,
          } as Client
        }),
      });

      if (response.ok) {
        setIsError(false);
        setStatusMessage('Registration successful! Redirecting to home...');
        setTimeout(() => { navigate('/'); }, 1500);
      } else {
        const msg = await response.text();
        setIsError(true);
        setStatusMessage(msg || 'Registration failed. Please try again.');
      }
    } catch {
      setIsError(true);
      setStatusMessage('Could not connect to the server. Is server down?');
    }
  }

  return (
    <div className="client-registration-page">
      <HomeButton />
      <div className="registration-form-area">
        <div className="registration-form-container">
          <form className="registration-form" onSubmit={handleSubmit}>
            <label htmlFor="name">Name:</label>
            <input 
              type="text" 
              id="name" 
              name="name"
              value={name} 
              autoComplete='name' 
              onChange={(e) => setName(e.target.value)}
              placeholder="John Doe"
              required
              />
            <label htmlFor="email">Email:</label>
            <input 
              type="email" 
              id="email" 
              name="email"
              value={email} 
              autoComplete='email' 
              onChange={(e) => setEmail(e.target.value)}
              placeholder="johndoe@example.com"
              required
              />
            <label htmlFor="password">Password:</label>
            <input 
              type="password" 
              id="password" 
              name="password"
              value={password} 
              autoComplete='new-password' 
              onChange={(e) => setPassword(e.target.value)}
              placeholder="Password"
              required
              />
            <label htmlFor="confirm-password">Confirm Password:</label>
            <input
              type="password"
              id="confirm-password"
              name="confirm-password"
              value={confirmPassword}
              autoComplete='new-password'
              onChange={(e) => setConfirmPassword(e.target.value)}
              placeholder="Confirm Password"
              required
            />
            <label htmlFor="address">Address:</label>
            <input 
              type="text" 
              id="address" 
              name="address"
              value={address} 
              autoComplete='street-address' 
              onChange={(e) => setAddress(e.target.value)}
              placeholder="123 Main Street"
              required
              />
            <div className="flex-horizontal flex-center">
              <label htmlFor="reward-program-check-box" style={{ fontSize: "1rem", width: "fit-content" }}>Join Reward Program:</label>
              <input 
                type="checkbox" 
                id="reward-program-check-box" 
                name="reward-program" 
                checked={inRewardProgram} 
                onChange={(e) => setInRewardProgram(e.target.checked)}/>
            </div>
            <button id="register-button" type="submit">Register</button>
          </form>
          {statusMessage && isError && (
            <p style={{ color: 'red', textAlign: 'center', marginTop: '0.5rem' }}>{statusMessage}</p>
          )}
          {statusMessage && !isError && (
            <p style={{ color: 'green', textAlign: 'center', marginTop: '0.5rem' }}>{statusMessage}</p>
          )}
        </div>
      </div>
  </div>
  );
}
