import { useEffect, useState } from 'react';
import ClientMenuBar from '../../components/client/ClientMenuBar';
import { decodeJwt } from '../../auth/jwt';
import { convertTo12HourFormat, convertToMMDDYYYY } from '../../utils/time';
import '../../styles/client/Dashboard.css';

interface RewardStatus {
    inRewardProgram: boolean;
    freeTickets: number;
    ticketsPurchased: number;
}

interface PurchasedTicket {
    saleId: number;
    screeningId: number;
    movieTitle: string;
    date: string;
    time: string;
    theaterId: number;
    purchaseQuantity: number;
    pricePerTicket: number;
    totalPrice: number;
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
    const [tickets, setTickets] = useState<PurchasedTicket[]>([]);
    const [ticketsError, setTicketsError] = useState('');

    useEffect(() => {
        fetch(`${url}/api/client/reward-status`, {
            headers: { Authorization: `Bearer ${token}` }
        })
            .then(r => r.json())
            .then(data => { if (data && typeof data.inRewardProgram === 'boolean') setReward(data); });

        fetch(`${url}/api/ticket-sale/my-tickets`, {
            headers: { Authorization: `Bearer ${token}` }
        })
            .then(r => {
                if (!r.ok) throw new Error('Could not load purchased tickets.');
                return r.json();
            })
            .then(data => setTickets(Array.isArray(data) ? data : []))
            .catch(e => setTicketsError(e instanceof Error ? e.message : 'Could not load purchased tickets.'));
    }, [token, url]);

    return (
        <div>
            <ClientMenuBar />
            <div className="client-dashboard-page">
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

                <section className="bought-tickets-section">
                    <h2>Bought Tickets</h2>

                    {ticketsError && <p className="bought-ticket-error">{ticketsError}</p>}

                    {!ticketsError && tickets.length === 0 && (
                        <p className="bought-ticket-empty">You have not bought any tickets yet.</p>
                    )}

                    {!ticketsError && tickets.length > 0 && (
                        <div className="bought-tickets-list">
                            {tickets.map(ticket => (
                                <article
                                    key={ticket.saleId}
                                    className="bought-ticket-card"
                                >
                                    <h3>{ticket.movieTitle}</h3>
                                    <p>
                                        {convertToMMDDYYYY(ticket.date)} at {convertTo12HourFormat(ticket.time)} · Theater {ticket.theaterId}
                                    </p>
                                    <p>
                                        Quantity: <strong>{ticket.purchaseQuantity}</strong>
                                    </p>
                                    <p>
                                        Total: <strong>${Number(ticket.totalPrice).toFixed(2)}</strong>
                                    </p>
                                </article>
                            ))}
                        </div>
                    )}
                </section>
            </div>
        </div>
    );
}
