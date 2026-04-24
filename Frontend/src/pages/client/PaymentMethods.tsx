import { useCallback, useEffect, useState } from 'react';
import ClientMenuBar from '../../components/client/ClientMenuBar';
import '../../styles/client/PaymentMethodsPage.css';

interface PaymentMethod {
    cardNumber: string;
    paymentType: string;
    billingAddress: string | null;
}

export default function PaymentMethodsPage() {
    const url = import.meta.env.VITE_URL;
    const token = localStorage.getItem('token');

    const [cards, setCards] = useState<PaymentMethod[]>([]);
    const [error, setError] = useState('');
    const [editingCard, setEditingCard] = useState<string | null>(null);
    const [editAddress, setEditAddress] = useState('');

    const [newCardNumber, setNewCardNumber] = useState('');
    const [newCardType, setNewCardType] = useState('debit');
    const [newBillingAddress, setNewBillingAddress] = useState('');
    const [addError, setAddError] = useState('');

    const fetchCards = useCallback(() => {
        fetch(`${url}/api/payment/my-cards`, {
            headers: { Authorization: `Bearer ${token}` },
        }).then(res => {
            if (res.ok) {
                res.json().then(data => setCards(data));
            }
        });
    }, [url, token]);

    useEffect(() => { fetchCards(); }, [fetchCards]);

    async function handleAdd(e: React.SubmitEvent<HTMLFormElement>) {
        e.preventDefault();
        setAddError('');

        // Remove spaces from the formatted card number before sending to backend.
        const normalizedCardNumber = newCardNumber.replace(/\s/g, '');

        let billingAddress = null;
        if (newCardType === 'credit') {
            billingAddress = newBillingAddress;
        }

        const res = await fetch(`${url}/api/payment/add`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
            body: JSON.stringify({
                cardNumber: normalizedCardNumber,
                paymentType: newCardType,
                billingAddress: billingAddress,
            }),
        });
        if (res.ok) {
            setNewCardNumber('');
            setNewCardType('debit');
            setNewBillingAddress('');
            fetchCards();
        } else {
            setAddError(await res.text());
        }
    }

    async function handleDelete(cardNumber: string) {
        const res = await fetch(`${url}/api/payment/${cardNumber}`, {
            method: 'DELETE',
            headers: { Authorization: `Bearer ${token}` },
        });
        if (res.ok) {
            fetchCards();
        } else {
            setError(await res.text());
        }
    }

    async function handleUpdateAddress(cardNumber: string) {
        const res = await fetch(`${url}/api/payment/${cardNumber}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
            body: JSON.stringify({ billingAddress: editAddress }),
        });
        if (res.ok) {
            setEditingCard(null);
            fetchCards();
        } else {
            setError(await res.text());
        }
    }

    function startEditing(card: PaymentMethod) {
        setEditingCard(card.cardNumber);
        if (card.billingAddress) {
            setEditAddress(card.billingAddress);
        } else {
            setEditAddress('');
        }
    }

    function maskCard(cardNumber: string) {
        return '**** **** **** ' + cardNumber.slice(-4);
    }

    function formatCardNumber(value: string) {
        return value.replace(/\D/g, '').replace(/(\d{4})(?=\d)/g, '$1 ');
    }

    return (
        <div>
            <ClientMenuBar />
            <div className="payment-page">
                <h1>Payment Methods</h1>
                {error && <p className="error-text">{error}</p>}

                <div className="card-list">
                    {cards.length === 0 && <p>No payment methods saved yet.</p>}
                    {cards.map(card => (
                        <div key={card.cardNumber} className="card-item">
                            <div className="card-item-header">
                                <span><strong>{maskCard(card.cardNumber)}</strong></span>
                                <span className="card-type-badge">{card.paymentType}</span>
                            </div>

                            {card.paymentType === 'credit' && editingCard === card.cardNumber && (
                                <div className="flex-horizontal gap-1 flex-center-vertical">
                                    <input
                                        className="edit-input"
                                        value={editAddress}
                                        onChange={e => setEditAddress(e.target.value)}
                                        placeholder="New billing address"
                                    />
                                    <button onClick={() => handleUpdateAddress(card.cardNumber)}>Save</button>
                                    <button className="btn-secondary" onClick={() => setEditingCard(null)}>Cancel</button>
                                </div>
                            )}

                            {card.paymentType === 'credit' && editingCard !== card.cardNumber && (
                                <span style={{ fontSize: '0.9rem', color: '#555' }}>
                                    Billing: {card.billingAddress}
                                </span>
                            )}

                            <div className="card-actions">
                                {card.paymentType === 'credit' && editingCard !== card.cardNumber && (
                                    <button className="btn-secondary" onClick={() => startEditing(card)}>
                                        Edit Address
                                    </button>
                                )}
                                <button className="btn-danger" onClick={() => handleDelete(card.cardNumber)}>
                                    Remove
                                </button>
                            </div>
                        </div>
                    ))}
                </div>

                <form className="add-card-form" onSubmit={handleAdd}>
                    <h2>Add New Card</h2>
                    <div className="form-row">
                        <label>Card Number (16 digits)</label>
                        <input
                            type="text"
                            autoComplete='cc-number'
                            maxLength={19}
                            pattern='\d{4}\s\d{4}\s\d{4}\s\d{4}'
                            value={newCardNumber}
                            onChange={e => setNewCardNumber(formatCardNumber(e.target.value))}
                            placeholder="xxxx xxxx xxxx xxxx"
                            required
                        />
                    </div>
                    <div className="form-row">
                        <label>Card Type</label>
                        <select value={newCardType} onChange={e => setNewCardType(e.target.value)}>
                            <option value="debit">Debit</option>
                            <option value="credit">Credit</option>
                        </select>
                    </div>
                    {newCardType === 'credit' && (
                        <div className="form-row">
                            <label>Billing Address</label>
                            <input
                                type="text"
                                value={newBillingAddress}
                                onChange={e => setNewBillingAddress(e.target.value)}
                                placeholder="123 Main St, City, State"
                                required
                            />
                        </div>
                    )}
                    {addError && <p className="error-text">{addError}</p>}
                    <button type="submit" style={{ alignSelf: 'flex-start', width: 'auto', padding: '0.5rem 1.5rem' }}>
                        Add Card
                    </button>
                </form>
            </div>
        </div>
    );
}
