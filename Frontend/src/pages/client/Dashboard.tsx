import { useEffect, useState } from 'react';
import ClientMenuBar from '../../components/client/ClientMenuBar';
import { decodeJwt } from '../../auth/jwt';

interface RewardStatus {
    inRewardProgram: boolean;
    freeTickets: number;
    ticketsPurchased: number;
}

export default function ClientDashboardPage() {
    const payload = decodeJwt();
    const url = import.meta.env.VITE_URL;
    const token = localStorage.getItem('token');

    let welcomeMessage = 'Welcome!';
    if (payload) {
        welcomeMessage = `Welcome, ${payload.sub}!`;
    }

    const [reward, setReward] = useState<RewardStatus | null>(null);

    useEffect(() => {
        fetch(`${url}/api/client/reward-status`, {
            headers: { Authorization: `Bearer ${token}` }
        })
            .then(r => r.json())
            .then(data => { if (data && typeof data.inRewardProgram === 'boolean') setReward(data); });
    }, []);

    return (
        <div>
            <ClientMenuBar />
            <div style={{ padding: '2rem' }}>
                <h1>{welcomeMessage}</h1>
                <p>Use the menu above to manage your account and book tickets.</p>

                {reward && reward.inRewardProgram && (
                    <div style={{
                        marginTop: '1.5rem',
                        padding: '1.25rem',
                        borderRadius: '0.75rem',
                        background: 'hsl(214, 100%, 97%)',
                        border: '1px solid hsl(214, 100%, 85%)',
                        maxWidth: '400px'
                    }}>
                        <h2 style={{ fontSize: '1.1rem', marginBottom: '0.5rem' }}>Reward Program</h2>
                        <p>Tickets purchased: <strong>{reward.ticketsPurchased}</strong></p>
                        <p>Free tickets available: <strong>{reward.freeTickets}</strong></p>
                        <p style={{ fontSize: '0.85rem', color: '#555', marginTop: '0.5rem' }}>
                            Earn 1 free ticket for every 10 tickets purchased.
                        </p>
                    </div>
                )}

                {reward && !reward.inRewardProgram && (
                    <p style={{ marginTop: '1rem', color: '#777' }}>
                        You are not enrolled in the reward program.
                    </p>
                )}
            </div>
        </div>
    );
}
