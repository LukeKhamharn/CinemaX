import { useCallback, useEffect, useState } from "react";
import AdminMenuBar from "../../components/admin/AdminMenuBar";
import type { ScreeningInfo } from "../../types/screeningInfo";
import { convertTo12HourFormat, convertToMMDDYYYY } from "../../utils/time";
import '../../styles/admin/ViewScreening.css';


export default function ViewScreeningPage() {
    const url = import.meta.env.VITE_URL;
    const [screenings, setScreenings] = useState<ScreeningInfo[]>([]);

    const fetchAllScreenings = useCallback( async () => {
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
        fetchAllScreenings()
    }, [fetchAllScreenings]);

    return (
        <div className="margin-horizontal-1">
            <AdminMenuBar />
            <div className="flex-vertical gap-1">
                <h1>Screening Details</h1>
                {
                    screenings.map((screening) => (
                        <div className="screening-item flex-vertical" key={screening.screeningId}>
                            <p>Movie Title: {screening.movieTitle}</p>
                            <p>Theater Id: {screening.theaterId}</p>
                            <div className="flex-horizontal gap-1">
                                <p>Date: {convertToMMDDYYYY(screening.date)}</p>
                                <p>Time: {convertTo12HourFormat(screening.time)}</p>
                            </div>
                        </div>
                    ))
                }
            </div>
        </div>
    );
}