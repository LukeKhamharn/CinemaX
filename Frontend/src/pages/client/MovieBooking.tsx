import { useParams } from "react-router-dom";

export default function MovieBookingPage() {
  const { movieId } = useParams();

  return (
    <div className="movie-booking-page">
      <h1>Book Tickets</h1>
      <p>Movie ID: {movieId}</p>
    </div>
  );
}