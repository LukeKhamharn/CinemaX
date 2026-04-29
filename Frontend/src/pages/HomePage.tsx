import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import type { Movie } from '../types/movie';
import type { Theater } from '../types/theater';
import { convertMinutesToHours } from '../utils/time';
import ClientMenuBar from '../components/client/ClientMenuBar';
import AuthButtons from '../components/AuthButtons';
import MovieImage from '../components/movie_images/MovieImage';
import '../styles/HomePage.css';

export default function HomePage() {
  const navigate = useNavigate();

  const [hasToken] = useState(localStorage.getItem('token') != null);
  const [movies, setMovies] = useState<Movie[]>([]);
  const [theaters, setTheaters] = useState<Theater[]>([]);

  useEffect(() => {
    const url = import.meta.env.VITE_URL;

    fetch(`${url}/api/movie/all`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
    }).then(res => {
      if (res.ok) {
        res.json().then(data => setMovies(data));
      } else {
        console.error('Failed to fetch movies.');
      }
    });

    fetch(`${url}/api/theater/all`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
    }).then(res => {
      if (res.ok) {
        res.json().then(data => setTheaters(data));
      } else {
        console.error('Failed to fetch theaters.');
      }
    });
  }, []);

  return (
    <div className="home-page">
      {hasToken && <ClientMenuBar />}

      {!hasToken && (
        <div className="absolute-top-right">
          <AuthButtons />
        </div>
      )}

      <section className="home-hero">
        <h1 className="home-title">Movie Ticketing System App</h1>
        <h2 className="home-subtitle">Welcome to our movie ticketing system!</h2>
        <p className="home-description">
          Browse our selection of movies and theaters to find the perfect show for you.
          Then purchase your tickets with just a few clicks!
        </p>
      </section>

      <section className="home-section">
        <h2 className="home-section-title">Featured Movies</h2>

        {movies.length === 0 ? (
          <p className="home-empty-message">No movies available.</p>
        ) : (
          <div className="movie-row">
            {movies.slice(0, 9).map(movie => (
              <div
                className="movie-poster-card"
                key={movie.movieId}
                onClick={() => navigate(hasToken ? `/client/book/${movie.movieId}` : `/book/${movie.movieId}`)}
              >
                <MovieImage movieId={movie.movieId} title={movie.title} className="home-movie-poster" />

                <div className="movie-card-info">
                  <h3>{movie.title}</h3>
                  <p>Length: {convertMinutesToHours(movie.lengthMinutes)}</p>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      <section className="home-section">
        <h2 className="home-section-title">Our Theaters</h2>

        {theaters.length === 0 ? (
          <p className="home-empty-message">No theaters available.</p>
        ) : (
          <div className="home-list">
            {theaters.slice(0, 9).map((theater, index) => (
              <div className="home-card" key={index}>
                <h3>Theater ID: {theater.theaterId}</h3>

                <div className="theater-details">
                  <p>Fancy Sound: {theater.hasFancySound ? <span role="img" aria-label="green check mark">✅</span> : <span role="img" aria-label="red x">❌</span>}</p>
                  <p>3D: {theater.is3d ? <span role="img" aria-label="green check mark">✅</span> : <span role="img" aria-label="red x">❌</span>}</p>
                  <p>Occupancy: {theater.occupancy}</p>
                </div>
              </div>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
