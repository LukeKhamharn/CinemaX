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
    const ticketsTowardNextReward = reward ? reward.ticketsPurchased % 10 : 0;
    const ticketsUntilNextReward = 10 - ticketsTowardNextReward;
    const rewardProgressPercent = (ticketsTowardNextReward / 10) * 100;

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
                    <div className="reward-card">
                        <div className="reward-card-header">
                            <div>
                                <h2>Reward Program</h2>
                                <p>Earn 1 free ticket for every 10 tickets purchased.</p>
                            </div>
                            <div className="free-ticket-count">
                                <strong>{reward.freeTickets}</strong>
                                <span>free {reward.freeTickets === 1 ? 'ticket' : 'tickets'}</span>
                            </div>
                        </div>

                        <div className="reward-stats">
                            <div>
                                <span>Tickets purchased</span>
                                <strong>{reward.ticketsPurchased}</strong>
                            </div>
                            <div>
                                <span>Next reward</span>
                                <strong>{ticketsUntilNextReward} more</strong>
                            </div>
                        </div>

                        <div className="reward-progress">
                            <div className="reward-progress-label">
                                <span>{ticketsTowardNextReward} of 10 tickets</span>
                                <span>{Math.round(rewardProgressPercent)}%</span>
                            </div>
                            <div className="reward-progress-track" aria-label="Reward progress">
                                <div
                                    className="reward-progress-fill"
                                    style={{ width: `${rewardProgressPercent}%` }}
                                />
                            </div>
                        </div>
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
