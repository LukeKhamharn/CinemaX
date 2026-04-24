import { useEffect, useState } from 'react';
import ClientMenuBar from '../../components/client/ClientMenuBar';
import type { MovieSearchResult, ScreeningOption, Actor } from '../../types/searchResult';
import type { MovieCast, MovieActor} from '../../types/movieCast';
import type { PaymentMethod } from '../../types/paymentMethod';
import '../../styles/BrowsePage.css';

interface RewardStatus {
    inRewardProgram: boolean;
    freeTickets: number;
    ticketsPurchased: number;
}

export default function BrowsePage() {
    const url = import.meta.env.VITE_URL;
    const token = localStorage.getItem('token');

    const [titleFilter, setTitleFilter] = useState('');
    const [dateFilter, setDateFilter] = useState('');
    const [timeAfterFilter, setTimeAfterFilter] = useState('');
    const [results, setResults] = useState<MovieSearchResult[]>([]);
    const [searched, setSearched] = useState(false);
    const [searchError, setSearchError] = useState('');

    const [selectedScreening, setSelectedScreening] = useState<ScreeningOption | null>(null);
    const [selectedMovieTitle, setSelectedMovieTitle] = useState('');
    const [numTickets, setNumTickets] = useState(1);
    const [paymentMethods, setPaymentMethods] = useState<PaymentMethod[]>([]);
    const [selectedCard, setSelectedCard] = useState('');
    const [bookingError, setBookingError] = useState('');
    const [bookingSuccess, setBookingSuccess] = useState('');
    const [rewardStatus, setRewardStatus] = useState<RewardStatus | null>(null);
    const [useRewardTicket, setUseRewardTicket] = useState(false);

    useEffect(() => {
        if (!token) return;
        fetch(`${url}/api/client/reward-status`, {
            headers: { Authorization: `Bearer ${token}` }
        })
            .then(r => r.json())
            .then(data => { if (data && typeof data.inRewardProgram === 'boolean') setRewardStatus(data); });
    }, []);

    function refreshRewardStatus() {
        if (!token) return;
        fetch(`${url}/api/client/reward-status`, {
            headers: { Authorization: `Bearer ${token}` }
        })
            .then(r => r.json())
            .then(data => { if (data && typeof data.inRewardProgram === 'boolean') setRewardStatus(data); });
    }

    async function handleSearch(e: React.FormEvent) {
        e.preventDefault();
        setSearchError('');
        setSearched(true);

        const params = new URLSearchParams();
        if (titleFilter) params.append('title', titleFilter);
        if (dateFilter) params.append('date', dateFilter);
        if (timeAfterFilter) params.append('timeAfter', timeAfterFilter);

        try {
            const res = await fetch(`${url}/api/screening/search?${params.toString()}`);
            if (res.ok) {
                setResults(await res.json());
            } else {
                setSearchError('Search failed. Please try again.');
            }
        } catch {
            setSearchError('Could not connect to the server.');
        }
    }

    async function openBookingModal(movie: MovieSearchResult, screening: ScreeningOption) {
        setSelectedScreening(screening);
        setSelectedMovieTitle(movie.title);
        setNumTickets(1);
        setBookingError('');
        setBookingSuccess('');
        setSelectedCard('');
        setUseRewardTicket(false);

        if (token) {
            const res = await fetch(`${url}/api/payment/my-cards`, {
                headers: { Authorization: `Bearer ${token}` },
            });
            if (res.ok) {
                const cards: PaymentMethod[] = await res.json();
                setPaymentMethods(cards);
                if (cards.length > 0) {
                    setSelectedCard(cards[0].cardNumber);
                }
            }
        }
    }

    function closeModal() {
        setSelectedScreening(null);
        setBookingError('');
        setBookingSuccess('');
        setUseRewardTicket(false);
    }

    async function handleBook() {
        if (!selectedCard) {
            setBookingError('Please select a payment method. You can add one in the Payment Methods page.');
            return;
        }
        setBookingError('');

        try {
            const res = await fetch(`${url}/api/ticket/book`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
                body: JSON.stringify({
                    screeningId: selectedScreening!.screeningId,
                    numTickets: numTickets,
                    cardNumber: selectedCard,
                    useRewardTicket: useRewardTicket,
                }),
            });

            if (res.ok) {
                let paidTickets = numTickets;
                if (useRewardTicket) {
                    paidTickets = numTickets - 1;
                }
                const total = paidTickets * selectedScreening!.pricePerTicket;
                setBookingSuccess(`Booked ${numTickets} ticket(s)! Total: $${total.toFixed(2)}`);
                refreshRewardStatus();
                handleSearch({ preventDefault: () => {} } as React.FormEvent);
            } else {
                setBookingError(await res.text());
            }
        } catch {
            setBookingError('Could not connect to the server.');
        }
    }

    function formatTime(time: string) {
        const [h, m] = time.split(':');
        const hour = parseInt(h);
        let ampm = 'AM';
        if (hour >= 12) {
            ampm = 'PM';
        }
        let displayHour = hour % 12;
        if (displayHour === 0) {
            displayHour = 12;
        }
        return `${displayHour}:${m} ${ampm}`;
    }

    function calculateTotal() {
        if (!selectedScreening) return 0;
        let paidTickets = numTickets;
        if (useRewardTicket) {
            paidTickets = numTickets - 1;
        }
        return paidTickets * selectedScreening.pricePerTicket;
    }

    const canUseReward = rewardStatus != null
        && rewardStatus.inRewardProgram
        && rewardStatus.freeTickets > 0;

    return (
        <div>
            <ClientMenuBar />
            <div className="browse-page">
                <h1>Browse Movies</h1>

                <form className="search-form" onSubmit={handleSearch}>
                    <div className="form-row">
                        <label>Movie Title</label>
                        <input
                            type="text"
                            value={titleFilter}
                            onChange={e => setTitleFilter(e.target.value)}
                            placeholder="Search by title..."
                        />
                    </div>
                    <div className="form-row">
                        <label>Date</label>
                        <input
                            type="date"
                            value={dateFilter}
                            onChange={e => setDateFilter(e.target.value)}
                        />
                    </div>
                    <div className="form-row">
                        <label>Time After</label>
                        <input
                            type="time"
                            value={timeAfterFilter}
                            onChange={e => setTimeAfterFilter(e.target.value)}
                        />
                    </div>
                    <button type="submit" className="search-btn">Search</button>
                </form>

                {searchError && <p className="error-text">{searchError}</p>}

                {searched && results.length === 0 && !searchError && (
                    <p>No screenings found matching your search.</p>
                )}

                {results.map(movie => (
                    <div key={movie.movieId} className="movie-card">
                        <div className="movie-card-header">
                            <h2>{movie.title}</h2>
                            <div className="movie-meta">
                                <span>Released: {movie.releaseDate}</span>
                                <span>{movie.lengthMinutes} min</span>
                                {movie.majorStudio && <span className="badge">Major Studio</span>}
                            </div>
                            <div className="movie-details">
                                {movie.directors && movie.directors.length > 0 && (
                                    <div className="movie-detail-row"><span className="detail-label">Director(s):</span> {movie.directors.map((d: MovieCast) => d.personName).join(', ')}</div>
                                )}
                                {movie.writers && movie.writers.length > 0 && (
                                    <div className="movie-detail-row"><span className="detail-label">Writer(s):</span> {movie.writers.map((w: MovieCast) => w.personName).join(', ')}</div>
                                )}
                                {movie.producers && movie.producers.length > 0 && (
                                    <div className="movie-detail-row"><span className="detail-label">Producer(s):</span> {movie.producers.map((p: MovieCast) => p.personName).join(', ')}</div>
                                )}
                                {movie.actors && movie.actors.length > 0 && (
                                    <div className="movie-detail-row"><span className="detail-label">Cast:</span> {movie.actors.map((a: MovieActor) => `${a.personName} as ${a.characterName}`).join(', ')}</div>
                                )}
                                {movie.originalLanguage && (
                                    <div className="movie-detail-row"><span className="detail-label">Original Language:</span> {movie.originalLanguage}</div>
                                )}
                                {movie.availableLanguages && movie.availableLanguages.length > 0 && (
                                    <div className="movie-detail-row"><span className="detail-label">Available In:</span> {movie.availableLanguages.join(', ')}</div>
                                )}
                            </div>
                        </div>
                        <table className="screening-table">
                            <thead>
                                <tr>
                                    <th>Date</th>
                                    <th>Time</th>
                                    <th>Theater</th>
                                    <th>Features</th>
                                    <th>Seats Left</th>
                                    <th>Price</th>
                                    <th></th>
                                </tr>
                            </thead>
                            <tbody>
                                {movie.screenings.map(s => (
                                    <tr key={s.screeningId}>
                                        <td>{s.date}</td>
                                        <td>{formatTime(s.time)}</td>
                                        <td>Theater {s.theaterId}</td>
                                        <td>
                                            {s.is3d && <span className="badge" style={{ marginRight: '0.3rem' }}>3D</span>}
                                            {s.hasFancySound && <span className="badge">Dolby</span>}
                                            {!s.is3d && !s.hasFancySound && '—'}
                                        </td>
                                        <td>{s.availableSeats}</td>
                                        <td>${s.pricePerTicket.toFixed(2)}</td>
                                        <td>
                                            {token && (
                                                <button className="book-btn" onClick={() => openBookingModal(movie, s)}>
                                                    Book
                                                </button>
                                            )}
                                            {!token && <span style={{ fontSize: '0.8rem', color: '#888' }}>Login to book</span>}
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                ))}
            </div>

            {selectedScreening && (
                <div className="modal-overlay" onClick={closeModal}>
                    <div className="modal" onClick={e => e.stopPropagation()}>
                        <h2>Book Tickets</h2>
                        <p><strong>{selectedMovieTitle}</strong><br />
                            {selectedScreening.date} at {formatTime(selectedScreening.time)}</p>

                        <div className="price-summary">
                            ${selectedScreening.pricePerTicket.toFixed(2)} per ticket
                            {selectedScreening.is3d && ' · 3D'}
                            {selectedScreening.hasFancySound && ' · Dolby Sound'}
                        </div>

                        <div className="form-row">
                            <label>Number of Tickets (max {selectedScreening.availableSeats})</label>
                            <input
                                type="number"
                                min={1}
                                max={selectedScreening.availableSeats}
                                value={numTickets}
                                onChange={e => setNumTickets(parseInt(e.target.value))}
                            />
                        </div>

                        <div className="form-row">
                            <label>Payment Method</label>
                            {paymentMethods.length === 0 && (
                                <p style={{ color: '#888', fontSize: '0.9rem' }}>
                                    No payment methods saved. Add one in the Payment Methods page.
                                </p>
                            )}
                            {paymentMethods.length > 0 && (
                                <select value={selectedCard} onChange={e => setSelectedCard(e.target.value)}>
                                    {paymentMethods.map(card => (
                                        <option key={card.cardNumber} value={card.cardNumber}>
                                            {card.paymentType.toUpperCase()} ending in {card.cardNumber.slice(-4)}
                                        </option>
                                    ))}
                                </select>
                            )}
                        </div>

                        {canUseReward && (
                            <div className="form-row" style={{ flexDirection: 'row', alignItems: 'center', gap: '0.5rem' }}>
                                <input
                                    type="checkbox"
                                    id="use-reward"
                                    checked={useRewardTicket}
                                    onChange={e => setUseRewardTicket(e.target.checked)}
                                />
                                <label htmlFor="use-reward" style={{ width: 'auto', marginBottom: 0 }}>
                                    Use 1 free reward ticket ({rewardStatus!.freeTickets} available)
                                </label>
                            </div>
                        )}

                        <div className="price-summary">
                            Total: <strong>${calculateTotal().toFixed(2)}</strong>
                            {useRewardTicket && <span style={{ color: 'green', fontSize: '0.85rem', marginLeft: '0.5rem' }}>1 free ticket applied</span>}
                        </div>

                        {bookingError && <p className="error-text">{bookingError}</p>}
                        {bookingSuccess && <p style={{ color: 'green' }}>{bookingSuccess}</p>}

                        <div className="modal-actions">
                            <button onClick={closeModal} style={{ background: 'hsl(0,0%,50%)' }}>Cancel</button>
                            {!bookingSuccess && (
                                <button onClick={handleBook}>Confirm Booking</button>
                            )}
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}
