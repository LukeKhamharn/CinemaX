export interface ScreeningOption {
    screeningId: number;
    theaterId: number;
    date: string;
    time: string;
    is3d: boolean;
    hasFancySound: boolean;
    availableSeats: number;
    pricePerTicket: number;
}

export interface MovieSearchResult {
    movieId: number;
    title: string;
    majorStudio: boolean;
    releaseDate: string;
    lengthMinutes: number;
    screenings: ScreeningOption[];
}
