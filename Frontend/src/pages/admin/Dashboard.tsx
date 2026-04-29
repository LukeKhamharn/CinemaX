import { useEffect, useState } from 'react';
import AdminMenuBar from '../../components/admin/AdminMenuBar';
import '../../styles/AnalyticsPage.css';

interface RevenueRow {
    label: string;
    ticketsSold: number;
    revenue: number;
}

interface OccupancyRow {
    screeningId: number;
    movieTitle: string;
    date: string;
    time: string;
    theaterId: number;
    capacity: number;
    ticketsSold: number;
    occupancyRate: number;
}

export default function AdminDashboardPage() {
    const url = import.meta.env.VITE_URL;
    const token = localStorage.getItem('token');
    const headers = { Authorization: `Bearer ${token}` };

    const [revenueByMovie, setRevenueByMovie] = useState<RevenueRow[]>([]);
    const [revenueByTheater, setRevenueByTheater] = useState<RevenueRow[]>([]);
    const [revenueByDate, setRevenueByDate] = useState<RevenueRow[]>([]);
    const [occupancy, setOccupancy] = useState<OccupancyRow[]>([]);

    useEffect(() => {
        fetch(`${url}/api/analytics/revenue/movie`, { headers })
            .then(r => r.json()).then(data => { if (Array.isArray(data)) setRevenueByMovie(data); });
        fetch(`${url}/api/analytics/revenue/theater`, { headers })
            .then(r => r.json()).then(data => { if (Array.isArray(data)) setRevenueByTheater(data); });
        fetch(`${url}/api/analytics/revenue/date`, { headers })
            .then(r => r.json()).then(data => { if (Array.isArray(data)) setRevenueByDate(data); });
        fetch(`${url}/api/analytics/occupancy`, { headers })
            .then(r => r.json()).then(data => { if (Array.isArray(data)) setOccupancy(data); });
    }, []);

    const totalRevenue = revenueByMovie.reduce((sum, r) => sum + r.revenue, 0);
    const totalTickets = revenueByMovie.reduce((sum, r) => sum + r.ticketsSold, 0);

    let avgOccupancy = 0;
    let maxOccupancy = 0;
    let minOccupancy = 0;
    if (occupancy.length > 0) {
        avgOccupancy = occupancy.reduce((sum, r) => sum + r.occupancyRate, 0) / occupancy.length;
        maxOccupancy = Math.max(...occupancy.map(r => r.occupancyRate));
        minOccupancy = Math.min(...occupancy.map(r => r.occupancyRate));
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

    return (
        <div>
            <AdminMenuBar />
            <div className="analytics-page">
                <h1>Admin Dashboard</h1>

                <div className="analytics-section">
                    <h2>Summary</h2>
                    <div className="summary-cards">
                        <div className="summary-card">
                            <div className="value">${totalRevenue.toFixed(2)}</div>
                            <div className="label">Total Revenue</div>
                        </div>
                        <div className="summary-card">
                            <div className="value">{totalTickets}</div>
                            <div className="label">Tickets Sold</div>
                        </div>
                        <div className="summary-card">
                            <div className="value">{avgOccupancy.toFixed(1)}%</div>
                            <div className="label">Avg Occupancy</div>
                        </div>
                        <div className="summary-card">
                            <div className="value">{maxOccupancy.toFixed(1)}%</div>
                            <div className="label">Max Occupancy</div>
                        </div>
                        <div className="summary-card">
                            <div className="value">{minOccupancy.toFixed(1)}%</div>
                            <div className="label">Min Occupancy</div>
                        </div>
                    </div>
                </div>

                <div className="analytics-section">
                    <h2>Revenue by Movie</h2>
                    <table className="analytics-table">
                        <thead>
                            <tr><th>Movie</th><th>Tickets Sold</th><th>Revenue</th></tr>
                        </thead>
                        <tbody>
                            {revenueByMovie.map(r => (
                                <tr key={r.label}>
                                    <td>{r.label}</td>
                                    <td>{r.ticketsSold}</td>
                                    <td>${r.revenue.toFixed(2)}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>

                <div className="analytics-section">
                    <h2>Revenue by Theater</h2>
                    <table className="analytics-table">
                        <thead>
                            <tr><th>Theater</th><th>Tickets Sold</th><th>Revenue</th></tr>
                        </thead>
                        <tbody>
                            {revenueByTheater.map(r => (
                                <tr key={r.label}>
                                    <td>{r.label}</td>
                                    <td>{r.ticketsSold}</td>
                                    <td>${r.revenue.toFixed(2)}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>

                <div className="analytics-section">
                    <h2>Revenue by Date</h2>
                    <table className="analytics-table">
                        <thead>
                            <tr><th>Date</th><th>Tickets Sold</th><th>Revenue</th></tr>
                        </thead>
                        <tbody>
                            {revenueByDate.map(r => (
                                <tr key={r.label}>
                                    <td>{r.label}</td>
                                    <td>{r.ticketsSold}</td>
                                    <td>${r.revenue.toFixed(2)}</td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>

                <div className="analytics-section">
                    <h2>Occupancy per Screening</h2>
                    <table className="analytics-table">
                        <thead>
                            <tr><th>Movie</th><th>Date</th><th>Time</th><th>Theater</th><th>Sold / Capacity</th><th>Occupancy</th></tr>
                        </thead>
                        <tbody>
                            {occupancy.map(r => (
                                <tr key={r.screeningId}>
                                    <td>{r.movieTitle}</td>
                                    <td>{r.date}</td>
                                    <td>{formatTime(r.time)}</td>
                                    <td>Theater {r.theaterId}</td>
                                    <td>{r.ticketsSold} / {r.capacity}</td>
                                    <td>
                                        <span className="occupancy-bar" style={{ width: `${r.occupancyRate}px` }} />
                                        {r.occupancyRate}%
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    );
}
