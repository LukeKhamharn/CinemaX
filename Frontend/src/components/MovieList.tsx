import type { Movie } from "../types/movie";
import '../styles/components/ListComponent.css';
import { convertMinutesToHours, convertToMMDDYYYY } from "../utils/time";

interface MovieListProps {
    movies: Movie[];
    setCurrentMovie: (movie: Movie | null) => void;
    selectedMovieId: number | null;
    setSelectedMovieId: (id: number | null) => void;
}    
export default function MovieList(props: MovieListProps) {
    const { movies, selectedMovieId, setSelectedMovieId, setCurrentMovie } = props;

    function handleMovieSelect(id: number) {
        setSelectedMovieId(id === selectedMovieId ? null : id);
        setCurrentMovie(movies.find(movie => movie.movieId === id) || null);
    }

    return (
        <div className="list-container flex-vertical">
            {movies.map(movie => (
                <div 
                    className={`list-card flex-vertical ${selectedMovieId === movie.movieId ? 'selected' : ''}`} 
                    key={movie.movieId} onClick={() => handleMovieSelect(movie.movieId)}
                >
                    <h1>{movie.title}</h1>
                    <div className="list-details flex-horizontal">
                        <p>Release date: {convertToMMDDYYYY(movie.releaseDate)},</p>
                        <p>Length: {convertMinutesToHours(movie.lengthMinutes)},</p>
                        <p>Major Studio: {movie.majorStudio ? <span role="img" aria-label="green check mark">✅</span> : <span role="img" aria-label="red x mark">❌</span>}</p>
                    </div>
                </div>
            ))}
        </div>
    );
}