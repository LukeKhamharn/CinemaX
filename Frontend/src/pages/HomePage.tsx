import { useEffect, useState } from 'react';
import type { Movie } from '../types/movie';
import type { Theater } from '../types/theater';
import { convertMinutesToHours } from '../utils/time';
import ClientMenuBar from '../components/client/ClientMenuBar';
import AuthButtons from '../components/AuthButtons';
import '../styles/HomePage.css';

export default function HomePage() {
  const [hasToken] = useState(localStorage.getItem('token') != null);
  const [movies, setMovies] = useState<Movie[]>([]);
  const [theaters, setTheaters] = useState<Theater[]>([]);

  useEffect(() => {
    const url = import.meta.env.VITE_URL;
    fetch(`${url}/api/movie/all`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`,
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
        'Authorization': `Bearer ${localStorage.getItem('token')}`,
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
        <div className='absolute-top-right'>
          <AuthButtons />
        </div>
      )}
      <h1 style={{justifySelf: "center", fontSize: "3rem"}}>Movie Ticketing System App</h1>
      <h2>Welcome to our movie ticketing system!</h2>
      <p style={{fontSize: "1.5rem"}}>Browse our selection of movies and theaters to find the perfect show for you. Then purchase your tickets with just a few clicks!</p>
      <h2>Here are some of our featured movies:</h2>
      {movies.length === 0 ? (
        <p>No movies available.</p>
      ) : (
        <div className='home-list'>
          {movies.slice(0, 9).map(movie => (
            <div className='home-card' key={movie.movie_id}>
              <h3>{movie.title}</h3>
              <p>Length: {convertMinutesToHours(movie.length_minutes)}</p>
            </div>
          ))}
        </div>
      )}
      <h2>Here are some of our theaters:</h2>
      {theaters.length === 0 ? (
        <p>No theaters available.</p>
      ) : (
        <div className='home-list'>
          {theaters.slice(0, 9).map((theater, index) => (
            <div className='home-card' key={index}>
              <h3>Theater id: {theater.theater_id}</h3>
              <div className='flex-horizontal gap-1'>
                <p>Fancy Sound: {theater.has_fancy_sound ? 'Yes' : 'No'}</p>
                <p>3D: {theater.is_3d ? 'Yes' : 'No'}</p>
                <p>Occupancy: {theater.occupancy}</p>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}