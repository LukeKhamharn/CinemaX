import { useCallback, useEffect, useState } from "react";
import AdminMenuBar from "../../components/admin/AdminMenuBar";
import type { ScreeningInfo } from "../../types/screeningInfo";
import { convertTo12HourFormat, convertToMMDDYYYY } from "../../utils/time";
import '../../styles/admin/ViewScreening.css';

interface ScreeningAnalytics {
    screeningId: number;
    movieTitle: string;
    date: string;
    time: string;
    theaterId: number;
    capacity: number;
    ticketsSold: number;
    occupancyRate: number;
}

export default function ViewScreeningPage() {
    const url = import.meta.env.VITE_URL;
    const [screenings, setScreenings] = useState<ScreeningInfo[]>([]);
    const [analytics, setAnalytics] = useState<ScreeningAnalytics | null>(null);

    const fetchAllScreenings = useCallback(async () => {
        const response = await fetch(`${url}/api/screening/all`, {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${localStorage.getItem('token')}`,
            },
        });
        const data = await response.json();
        setScreenings(data);
    }, [url]);

    useEffect(() => {
        fetchAllScreenings();
    }, [fetchAllScreenings]);

    async function openAnalytics(screeningId: number) {
        const res = await fetch(`${url}/api/analytics/screening/${screeningId}`, {
            headers: { Authorization: `Bearer ${localStorage.getItem('token')}` },
        });
        if (res.ok) {
            setAnalytics(await res.json());
        }
    }

    return (
        <div className="margin-horizontal-1">
            <AdminMenuBar />
            <div className="flex-vertical gap-1">
                <h1>Screening Details</h1>
                {screenings.map((screening) => (
                    <div className="screening-item flex-vertical" key={screening.screeningId}>
                        <p>Movie Title: {screening.movieTitle}</p>
                        <p>Theater Id: {screening.theaterId}</p>
                        <div className="flex-horizontal gap-1">
                            <p>Date: {convertToMMDDYYYY(screening.date)}</p>
                            <p>Time: {convertTo12HourFormat(screening.time)}</p>
                        </div>
                        <button className="analytics-btn" onClick={() => openAnalytics(screening.screeningId)}>
                            View Analytics
                        </button>
                    </div>
                ))}
            </div>

            {analytics && (
                <div className="modal-overlay" onClick={() => setAnalytics(null)}>
                    <div className="modal" onClick={e => e.stopPropagation()}>
                        <h2>Screening Analytics</h2>
                        <p><strong>{analytics.movieTitle}</strong><br />
                            {convertToMMDDYYYY(analytics.date)} at {convertTo12HourFormat(analytics.time)} &mdash; Theater {analytics.theaterId}
                        </p>
                        <div className="analytics-stats">
                            <div className="stat-row"><span>Tickets Sold</span><strong>{analytics.ticketsSold}</strong></div>
                            <div className="stat-row"><span>Capacity</span><strong>{analytics.capacity}</strong></div>
                            <div className="stat-row"><span>Occupancy Rate</span><strong>{analytics.occupancyRate}%</strong></div>
                        </div>
                        <button className="analytics-btn" style={{ marginTop: '1rem' }} onClick={() => setAnalytics(null)}>Close</button>
                    </div>
                </div>
            )}
        </div>
    );
}
