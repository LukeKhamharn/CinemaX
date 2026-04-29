import placeholderPoster from "./movie-placeholder.svg";

const movieImagesById: Record<number, string> = {};

const movieImagesByTitle: Record<string, string> = {};

function normalizeTitle(title: string) {
    return title.trim().toLowerCase();
}

export function getMovieImage(movieId: number, title: string) {
    return movieImagesById[movieId] ?? movieImagesByTitle[normalizeTitle(title)] ?? placeholderPoster;
}

export { movieImagesById, movieImagesByTitle };
