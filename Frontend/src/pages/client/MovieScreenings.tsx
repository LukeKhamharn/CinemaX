import { useCallback, useEffect, useMemo, useState } from "react";
import { useParams } from "react-router-dom";
import ClientMenuBar from "../../components/client/ClientMenuBar";
import AuthButtons from "../../components/AuthButtons";
import MovieImage from "../../components/movie_images/MovieImage";
import type { Movie } from "../../types/movie";
import type { MovieSearchResult, ScreeningOption } from "../../types/searchResult";
import { convertMinutesToHours, convertTo12HourFormat, convertToMMDDYYYY } from "../../utils/time";

import "../../styles/components/ListComponent.css";
import "../../styles/client/MovieScreenings.css";
import type { PaymentMethod } from "../../types/paymentMethod";

type PurchaseState = "idle" | "submitting" | "success" | "error";

export default function MovieScreeningPage() {
  const token = localStorage.getItem("token");
  const url = import.meta.env.VITE_URL;
  const { movieId } = useParams();

  const parsedMovieId = useMemo(() => {
    const n = Number(movieId);
    return Number.isFinite(n) ? n : null;
  }, [movieId]);

  const [movie, setMovie] = useState<Movie | null>(null);
  const [movieDetails, setMovieDetails] = useState<MovieSearchResult | null>(null);
  const [screenings, setScreenings] = useState<ScreeningOption[]>([]);
  const [loading, setLoading] = useState(true);
  const [loadError, setLoadError] = useState("");

  const [selectedScreening, setSelectedScreening] = useState<ScreeningOption | null>(null);
  const [numTickets, setNumTickets] = useState(1);
  const [selectedCard, setSelectedCard] = useState<PaymentMethod | null>(null);
  const [paymentMethods, setPaymentMethods] = useState<PaymentMethod[]>([]);
  const [purchaseState, setPurchaseState] = useState<PurchaseState>("idle");
  const [purchaseMessage, setPurchaseMessage] = useState("");

  const fetchMovieAndScreenings = useCallback(async () => {
    if (parsedMovieId == null) {
      setLoadError("Invalid movie id.");
      setLoading(false);
      return;
    }

    setLoading(true);
    setLoadError("");

    try {
      const [moviesRes, screeningsRes] = await Promise.all([
        fetch(`${url}/api/movie/all`),
        fetch(`${url}/api/screening/by-movie/${parsedMovieId}`),
      ]);

      if (!moviesRes.ok) {
        throw new Error("Failed to load movie details.");
      }
      if (!screeningsRes.ok) {
        throw new Error("Failed to load screenings.");
      }

      const allMovies: Movie[] = await moviesRes.json();
      const found = allMovies.find((m) => m.movieId === parsedMovieId) || null;
      setMovie(found);
      setMovieDetails(null);

      const screeningsData: ScreeningOption[] = await screeningsRes.json();
      setScreenings(screeningsData);

      if (found) {
        const detailsRes = await fetch(`${url}/api/screening/movie/${parsedMovieId}/details`);
        if (detailsRes.ok) {
          const detailsData: MovieSearchResult = await detailsRes.json();
          setMovieDetails(detailsData);
        }
      }

      setSelectedScreening((prev) => {
        if (!prev) return null;
        const refreshed = screeningsData.find((s) => s.screeningId === prev.screeningId) || null;
        return refreshed;
      });
    } catch (e) {
      setLoadError(e instanceof Error ? e.message : "Could not connect to the server.");
    } finally {
      setLoading(false);
    }
  }, [parsedMovieId, url]);

  async function fetchPaymentMethods() {
    const res = await fetch(`${url}/api/payment/my-cards`, {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    });

    if (res.ok) {
      const paymentMethodsData = await res.json();
      setPaymentMethods(paymentMethodsData);
      setSelectedCard(paymentMethodsData.length > 0 ? paymentMethodsData[0] : null);
    }
  }

  useEffect(() => {
    fetchMovieAndScreenings();
  }, [fetchMovieAndScreenings]);

  const totalPrice = useMemo(() => {
    if (!selectedScreening) return 0;
    return numTickets * selectedScreening.pricePerTicket;
  }, [numTickets, selectedScreening]);

  const hasMovieCredits = Boolean(
    movieDetails &&
    (
      movieDetails.actors?.length ||
      movieDetails.producers?.length ||
      movieDetails.writers?.length ||
      movieDetails.directors?.length
    )
  );

  async function handleConfirmPurchase() {
    if (!selectedScreening) return;
    const token = localStorage.getItem("token");
    const isLoggedIn = Boolean(token);

    const maxTickets = selectedScreening.availableSeats;
    if (numTickets < 1) {
      setPurchaseState("error");
      setPurchaseMessage("Please select at least 1 ticket.");
      return;
    }

    if (!isLoggedIn && numTickets > maxTickets) {
      setPurchaseState("error");
      setPurchaseMessage(`Not enough seats available. Only ${maxTickets} left.`);
      return;
    }

    if (isLoggedIn && selectedCard == null) {
      setPurchaseState("error");
      setPurchaseMessage("Please select a payment method.");
      return;
    }

    if (numTickets > maxTickets) {
      setPurchaseState("error");
      setPurchaseMessage(`Not enough seats available. Only ${maxTickets} left.`);
      return;
    }

    setPurchaseState("submitting");
    setPurchaseMessage("");

    try {
      const endpoint = isLoggedIn
        ? `${url}/api/ticket-sale/book`
        : `${url}/api/ticket-sale/guest-book?screeningId=${selectedScreening.screeningId}&purchaseQuantity=${numTickets}`;

      const res = await fetch(endpoint, {
        method: "POST",
        headers: {
          ...(isLoggedIn ? { "Content-Type": "application/json", Authorization: `Bearer ${token}` } : {}),
        },
        body: isLoggedIn ? JSON.stringify({
          screeningId: selectedScreening.screeningId,
          cardNumber: selectedCard?.cardNumber,
          purchaseQuantity: numTickets,
          useRewardTicket: false,
        }) : undefined,
      });

      if (!res.ok) {
        const text = await res.text();
        throw new Error(text || "Purchase failed.");
      }

      setPurchaseState("success");
      setPurchaseMessage(`Purchased ${numTickets} ticket(s). Total: $${totalPrice.toFixed(2)}`);
      await fetchMovieAndScreenings();
    } catch (e) {
      setPurchaseState("error");
      setPurchaseMessage(e instanceof Error ? e.message : "Could not connect to the server.");
    }
  }

  function handleScreeningSelect(screening: ScreeningOption) {
    setSelectedScreening(screening);
    setNumTickets(1);
    setPurchaseState("idle");
    setPurchaseMessage("");
    fetchPaymentMethods();
  }

  return (
    <div>
      {token ? <ClientMenuBar /> : <div className="absolute-top-right"><AuthButtons /></div>}
      <div className="movie-screenings-page">
        <h1 className="movie-screenings-title">Movie Screenings</h1>

        {loading && <p className="screenings-message">Loading...</p>}
        {!loading && loadError && <p className="screenings-message">{loadError}</p>}

        {!loading && !loadError && (
          <div className="movie-screenings-layout">
            <div className="movie-screenings-left">
              <h2>Selected Movie</h2>
              {movie ? (
                <div className="list-container flex-vertical">
                  <div className="list-card flex-vertical selected" style={{ cursor: "default" }}>
                    <MovieImage movieId={movie.movieId} title={movie.title} className="movie-screenings-poster" />
                    <h1>{movie.title}</h1>
                    <div className="list-details flex-horizontal">
                      <p>Release date: {convertToMMDDYYYY(movie.releaseDate)},</p>
                      <p>Length: {convertMinutesToHours(movie.lengthMinutes)},</p>
                      <p>
                        Major Studio:{" "}
                        {movie.majorStudio ? (
                          <span role="img" aria-label="green check mark">
                            ✅
                          </span>
                        ) : (
                          <span role="img" aria-label="red x mark">
                            ❌
                          </span>
                        )}
                      </p>
                    </div>
                  </div>

                  {movieDetails && hasMovieCredits && (
                    <section className="movie-credits-card">
                      <h3>Cast & Crew</h3>
                      {movieDetails.actors?.length > 0 && (
                        <div className="movie-credit-row">
                          <span>Actors</span>
                          <p>
                            {movieDetails.actors
                              .slice(0, 5)
                              .map((actor) => `${actor.personName} as ${actor.characterName}`)
                              .join(", ")}
                          </p>
                        </div>
                      )}
                      {movieDetails.producers?.length > 0 && (
                        <div className="movie-credit-row">
                          <span>Producers</span>
                          <p>{movieDetails.producers.slice(0, 4).map((producer) => producer.personName).join(", ")}</p>
                        </div>
                      )}
                      {movieDetails.writers?.length > 0 && (
                        <div className="movie-credit-row">
                          <span>Writers</span>
                          <p>{movieDetails.writers.slice(0, 4).map((writer) => writer.personName).join(", ")}</p>
                        </div>
                      )}
                      {movieDetails.directors?.length > 0 && (
                        <div className="movie-credit-row">
                          <span>Directors</span>
                          <p>{movieDetails.directors.slice(0, 4).map((director) => director.personName).join(", ")}</p>
                        </div>
                      )}
                    </section>
                  )}
                </div>
              ) : (
                <p className="screenings-message">Movie not found.</p>
              )}
            </div>

            <div className="movie-screenings-right">
              <h2>Available Screenings</h2>

              {screenings.length === 0 ? (
                <p className="screenings-message">No screenings available for this movie.</p>
              ) : (
                <div className="screening-time-list">
                  {screenings.map((s) => {
                    const isSelected = selectedScreening?.screeningId === s.screeningId;
                    const features =
                      (s.is3d ? "3D" : "") + (s.hasFancySound ? (s.is3d ? " · Dolby" : "Dolby") : "") || "Standard";

                    return (
                      <button
                        key={s.screeningId}
                        type="button"
                        className={`screening-time-card ${isSelected ? "selected" : ""}`}
                        onClick={() => {
                          handleScreeningSelect(s);
                        }}
                      >
                        <div className="screening-time-card-main">
                          <h3>
                            {convertToMMDDYYYY(s.date)} · {convertTo12HourFormat(s.time)}
                          </h3>
                          <p>Theater {s.theaterId}</p>
                          <p>{features}</p>
                        </div>

                        <div className="screening-time-card-aside">
                          <div className="screening-metric">
                            <span className="screening-metric-label">Seats</span>
                            <span className="screening-metric-value">{s.availableSeats}</span>
                          </div>
                          <div className="screening-metric">
                            <span className="screening-metric-label">Price</span>
                            <span className="screening-metric-value">${Number(s.pricePerTicket).toFixed(2)}</span>
                          </div>
                        </div>
                      </button>
                    );
                  })}
                </div>
              )}

              {selectedScreening && (
                <div className="purchase-panel">
                  <h2>Confirm Purchase</h2>
                  <div className="purchase-summary">
                    <div className="purchase-row">
                      <span className="purchase-label">Screening</span>
                      <span className="purchase-value">
                        {convertToMMDDYYYY(selectedScreening.date)} · {convertTo12HourFormat(selectedScreening.time)} ·
                        Theater {selectedScreening.theaterId}
                      </span>
                    </div>
                    {token ? (
                      <div className="purchase-row">
                        <span className="purchase-label">Payment Method:</span>
                        <select
                          value={selectedCard?.cardNumber ?? ''}
                          onChange={e => {
                            const card = paymentMethods.find(c => c.cardNumber === e.target.value) ?? null;
                            setSelectedCard(card);
                          }}
                        >
                          {paymentMethods.length === 0 && <option value="">No saved cards</option>}
                          {paymentMethods.map((card, index) => (
                            <option key={index} value={card.cardNumber}>
                              {card.paymentType.toUpperCase()} ending in {card.cardNumber.slice(-4)}
                            </option>
                          ))}
                        </select>
                      </div>
                    ) : (
                      <div className="purchase-row">
                        <span className="purchase-label">Booking as</span>
                        <span className="purchase-value">Guest (no account required)</span>
                      </div>
                    )}
                    <div className="purchase-row">
                      <span className="purchase-label">Ticket price</span>
                      <span className="purchase-value">${selectedScreening.pricePerTicket.toFixed(2)}</span>
                    </div>
                    <div className="purchase-row">
                      <span className="purchase-label">Tickets</span>
                      <span className="purchase-value">
                        <input
                          className="purchase-qty"
                          type="number"
                          min={1}
                          max={selectedScreening.availableSeats}
                          value={numTickets}
                          onChange={(e) => setNumTickets(Number(e.target.value))}
                          disabled={purchaseState === "submitting"}
                        />
                        <span className="purchase-qty-max">max {selectedScreening.availableSeats}</span>
                      </span>
                    </div>
                    <div className="purchase-row total">
                      <span className="purchase-label">Total</span>
                      <span className="purchase-value">${totalPrice.toFixed(2)}</span>
                    </div>
                  </div>

                  {purchaseMessage && (
                    <p className={`screenings-message ${purchaseState === "success" ? "success" : "error"}`}>
                      {purchaseMessage}
                    </p>
                  )}

                  <div className="purchase-actions">
                    <button
                      type="button"
                      className="purchase-confirm"
                      onClick={handleConfirmPurchase}
                      disabled={purchaseState === "submitting"}
                    >
                      {purchaseState === "submitting" ? "Processing..." : "Confirm"}
                    </button>
                  </div>
                </div>
              )}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
