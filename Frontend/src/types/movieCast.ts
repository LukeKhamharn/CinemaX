export interface MovieCast {
    movieId: number;
    personId: number;
    personName: string;
}

export interface MovieActor extends MovieCast {
    characterName: string;
}