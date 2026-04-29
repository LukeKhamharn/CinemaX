import placeholderPoster from "./movie-placeholder.svg";
import demonSlayerPoster from "./demon_slayer.jpg";
import savingPrivateRyanPoster from "./saving_private.jpg";
import trainToBusanPoster from "./train_to_busan.png";

const movieImagesById: Record<number, string> = {
    1: savingPrivateRyanPoster,
    2: demonSlayerPoster,
    3: trainToBusanPoster,
};

const movieImagesByTitle: Record<string, string> = {
    "saving private ryan": savingPrivateRyanPoster,
    "demon slayer: kimetsu no yaiba infinity castle": demonSlayerPoster,
    "train to busan": trainToBusanPoster,
};

function normalizeTitle(title: string) {
    return title.trim().toLowerCase();
}

export function getMovieImage(movieId: number, title: string) {
    return movieImagesById[movieId] ?? movieImagesByTitle[normalizeTitle(title)] ?? placeholderPoster;
}

export { movieImagesById, movieImagesByTitle };
