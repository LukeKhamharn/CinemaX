import type { MovieCast, MovieActor } from "./movieCast";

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

export interface Actor {
    name: string;
    characterName: string;
}

export interface MovieSearchResult {
    movieId: number;
    title: string;
    majorStudio: boolean;
    releaseDate: string;
    lengthMinutes: number;
    originalLanguageId: number;
    originalLanguage: string;
    availableLanguages: string[];
    directors: MovieCast[];
    writers: MovieCast[];
    producers: MovieCast[];
    actors: MovieActor[];
    screenings: ScreeningOption[];
}
