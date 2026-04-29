import { getMovieImage } from "./movieImages";

interface MovieImageProps {
    movieId: number;
    title: string;
    className?: string;
}

export default function MovieImage({ movieId, title, className }: MovieImageProps) {
    return (
        <img
            className={className}
            src={getMovieImage(movieId, title)}
            alt={`${title} poster`}
            loading="lazy"
        />
    );
}
