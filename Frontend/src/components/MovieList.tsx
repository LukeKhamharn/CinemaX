import type { Movie } from "../types/movie";
import '../styles/components/ListComponent.css';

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
        setCurrentMovie(movies.find(movie => movie.movie_id === id) || null);
    }

    return (
        <div className="list-container flex-vertical">
            {movies.map(movie => (
                <div 
                    className={`list-card flex-vertical ${selectedMovieId === movie.movie_id ? 'selected' : ''}`} 
                    key={movie.movie_id} onClick={() => handleMovieSelect(movie.movie_id)}
                >
                    <h1>{movie.title}</h1>
                    <div className="list-details flex-horizontal">
                        <p>Release date: {movie.release_date},</p>
                        <p>Length: {movie.length_minutes} minutes,</p>
                        <p>Major Studio: {movie.major_studio ? 'Yes' : 'No'}</p>
                    </div>
                </div>
            ))}
        </div>
    );
}