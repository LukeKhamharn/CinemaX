import { useCallback, useEffect, useState } from "react";
import toast, { Toaster } from "react-hot-toast";
import { convertTo12HourFormat } from "../../utils/time.ts";

// Project imports
import AdminMenuBar from "../../components/admin/AdminMenuBar";
import '../../styles/admin/AddSreeningPage.css';
import type { Movie } from "../../types/movie";
import type { Theater } from "../../types/theater";
import MovieList from "../../components/MovieList";
import TheaterList from "../../components/TheaterList";
import TimeList from "../../components/TimeList";

export default function AddScreeningPage() {
    const url = import.meta.env.VITE_URL;
    const [movies, setMovies] = useState<Movie[]>([]);
    const [currentMovie, setCurrentMovie] = useState<Movie | null>(null);
    const [selectedMovieId, setSelectedMovieId] = useState<number | null>(null);

    const [theaters, setTheaters] = useState<Theater[]>([]);
    const [currentTheater, setCurrentTheater] = useState<Theater | null>(null);
    const [selectedTheaterId, setSelectedTheaterId] = useState<number | null>(null);

    const [takenTimes, setTakenTimes] = useState<string[]>([]);
    const [selectedTime, setSelectedTime] = useState<string | null>(null);
    const [selectedDate, setSelectedDate] = useState<string>(new Date().toISOString().split('T')[0]); // Default to today's date
    // step 1: select movie, step 2: select theater, step 3: select time, step 4: confirm
    const [step, setStep] = useState(1);

    const fetchMovies = useCallback(async () => {
        try {
            const response = await fetch(`${url}/api/movie/all`, {
                method: 'GET',
                headers: {
                    'Authorization': `Bearer ${localStorage.getItem('token')}`,
                }
            });

            if (!response.ok) {
                console.error('Failed to fetch movies.');
                return;
            }

            const data = await response.json();
            setMovies(data);
        } catch (error) {
            console.error('Failed to fetch movies.', error);
        }
    }, [url]);

    const fetchTheaters = useCallback(async () => {
        try {
            const response = await fetch(`${url}/api/theater/all`, {
                method: 'GET',
                headers: {
                    'Authorization': `Bearer ${localStorage.getItem('token')}`,
                }
            });

            if (!response.ok) {
                console.error('Failed to fetch theaters.');
                return;
            }

            const data = await response.json();
            setTheaters(data);
        } catch (error) {
            console.error('Failed to fetch theaters.', error);
        }
    }, [url]);

    const fetchTakenScreeningTimes = useCallback(async () => {
        if (selectedMovieId == null || selectedTheaterId == null) {
            return;
        }
        try {
            const response = await fetch(`${url}/api/screening/taken-times?date=${selectedDate}&movie_id=${selectedMovieId}&theater_id=${selectedTheaterId}`, {
                method: 'GET',
                headers: {
                    'Authorization': `Bearer ${localStorage.getItem('token')}`,
                }
            });
            
            if (!response.ok) {
                console.error('Failed to fetch taken screening times.');
                return;
            }

            const data = await response.json();
            setTakenTimes(data);
        } catch (error) {
            console.error('Failed to fetch taken screening times.', error);
        }
    }, [url, selectedDate, selectedMovieId, selectedTheaterId]);


    useEffect(() => {
        // Initial data load for this page; response updates local component state.
        // eslint-disable-next-line react-hooks/set-state-in-effect
        fetchMovies();
    }, [fetchMovies]);

    useEffect(() => {
        switch (step) {
            case 1:
                //eslint-disable-next-line react-hooks/set-state-in-effect
                fetchMovies();
                break;
            case 2:
                fetchTheaters();
                break;
            case 3:
                fetchTakenScreeningTimes();
                break;
            default:
                break;
        }
    }, [step, fetchMovies, fetchTheaters, fetchTakenScreeningTimes]);

    useEffect(() => {
        //eslint-disable-next-line react-hooks/set-state-in-effect
        fetchTakenScreeningTimes();
    }, [selectedDate, fetchTakenScreeningTimes]);

    function handleNext() {
        if(step === 1 && selectedMovieId == null) {
            toast.error('Please select a movie before proceeding.');
            return;
        }
        if(step === 2 && selectedTheaterId == null) {
            toast.error('Please select a theater before proceeding.');
            return;
        }
        if(step === 3 && selectedTime == null) {
            toast.error('Please select a time before proceeding.');
            return;
        }
        setStep(step + 1);
    }

    async function handleConfirm() {
        const response = await fetch(`${url}/api/screening/add-screening`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${localStorage.getItem('token')}`
            },
            body: JSON.stringify({
                theater_id: selectedTheaterId,
                movie_id: selectedMovieId,
                date: selectedDate,
                time: selectedTime
            })
        });


        if (response.ok) {
            toast.success('Screening created successfully!');
            // Reset state to start creating another screening if desired
            setCurrentMovie(null);
            setSelectedMovieId(null);
            setCurrentTheater(null);
            setSelectedTheaterId(null);
            setSelectedTime(null);
            setSelectedDate(new Date().toISOString().split('T')[0]);
            setStep(1);
        } else {
            toast.error('Failed to create screening');
        }
    }
    
    function convertToMMDDYYYY(date: string): string {
        const [year, month, day] = date.split('-');
        return `${month}/${day}/${year}`;
    }

    return (
        <div className="flex-vertical full-width-height">
            <AdminMenuBar />
            <Toaster />
            {
                // Render title based on step in screening creation process
            }
            {step === 1 && <h1 className="centered">Select Movie</h1>}
            {step === 2 && <h1 className="centered">Select Theater</h1>}

            {
                // Render components based on step in screening creation process
            }
            {step === 1 && <MovieList 
                                movies={movies} 
                                setCurrentMovie={setCurrentMovie} 
                                selectedMovieId={selectedMovieId} 
                                setSelectedMovieId={setSelectedMovieId} />}
            {step === 2 && <TheaterList 
                                theaters={theaters}
                                setCurrentTheater={setCurrentTheater}
                                selectedTheaterId={selectedTheaterId} 
                                setSelectedTheaterId={setSelectedTheaterId} />}
            { step === 3 && <TimeList 
                                movieLength={currentMovie?.length_minutes || 0} 
                                takenTimes={takenTimes}
                                selectedTime={selectedTime} 
                                setSelectedTime={setSelectedTime} 
                                selectedDate={selectedDate}
                                setSelectedDate={setSelectedDate} />}
            { step === 4 && (
                <div>
                    <h1>Confirm Screening Details</h1>
                    <p><strong>Movie:</strong> {currentMovie?.title}</p>
                    <p><strong>Theater:</strong> {currentTheater?.theater_id}</p>
                    <p><strong>Date:</strong> {convertToMMDDYYYY(selectedDate)}</p>
                    <p><strong>Time:</strong> {convertTo12HourFormat(selectedTime)}</p>
                </div>)}

            {
                // Render next/back buttons based on step in screening creation process
            }
            {step < 4 && <button className="absolute-bottom-right" onClick={() => handleNext()}>Next</button>}
            {step > 1 && <button className="absolute-bottom-left" onClick={() => setStep(step - 1)}>Back</button>}
            {step === 4 && <button className="absolute-bottom-right" onClick={() => handleConfirm()}>Confirm</button>}
        </div>
    )
}