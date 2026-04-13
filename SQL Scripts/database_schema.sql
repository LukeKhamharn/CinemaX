CREATE TABLE IF NOT EXISTS account (
    email varchar(255) PRIMARY KEY,
    password varchar(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS theater (
    theater_id SERIAL PRIMARY KEY,
    occupancy int NOT NULL,
    is_3d boolean NOT NULL,
    has_fancy_sounds boolean NOT NULL
);

CREATE TABLE IF NOT EXISTS language (
    language_id SERIAL PRIMARY KEY,
    name varchar(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS Persons (
    person_id SERIAL PRIMARY KEY,
    name varchar(255) NOT NULL,
    date_of_birth DATE NOT NULL,
    biography text,
    awards text
);

CREATE TABLE IF NOT EXISTS client (
    email varchar(255) PRIMARY KEY,
    name varchar(255) NOT NULL,
    address varchar(255) NOT NULL,
    description text,
    in_reward_program boolean NOT NULL,
    FOREIGN KEY (email) REFERENCES account(email)
);

CREATE TABLE IF NOT EXISTS payment_method (
    card_number varchar(16) PRIMARY KEY,
    email varchar(255) NOT NULL,
    payment_type varchar(255) NOT NULL,
    billing_address varchar(255) NOT NULL,
    FOREIGN KEY (email) REFERENCES account(email)
);

CREATE TABLE IF NOT EXISTS admin (
    email varchar(255) PRIMARY KEY,
    FOREIGN KEY (email) REFERENCES account(email)
);

CREATE TABLE IF NOT EXISTS movie (
    movie_id SERIAL PRIMARY KEY,
    title varchar(255) NOT NULL,
    major_studio boolean NOT NULL,
    release_date DATE NOT NULL,
    length_minutes int NOT NULL,
    original_language SERIAL NOT NULL,
    FOREIGN KEY (original_language) REFERENCES language(language_id)
);

CREATE TABLE IF NOT EXISTS screening (
    screening_id SERIAL PRIMARY KEY,
    theater_id SERIAL NOT NULL,
    movie_id SERIAL NOT NULL,
    date DATE NOT NULL,
    time TIME NOT NULL,
    FOREIGN KEY (theater_id) REFERENCES theater(theater_id),
    FOREIGN KEY (movie_id) REFERENCES movie(movie_id)
);

CREATE TABLE IF NOT EXISTS movie_language (
    movie_id SERIAL NOT NULL,
    language_id SERIAL NOT NULL,
    PRIMARY KEY (movie_id, language_id),
    FOREIGN KEY (movie_id) REFERENCES movie(movie_id),
    FOREIGN KEY (language_id) REFERENCES language(language_id)
);

CREATE TABLE IF NOT EXISTS ticket (
    ticket_id SERIAL PRIMARY KEY,
    screening_id SERIAL NOT NULL,
    num_tickets int NOT NULL,
    price decimal(10, 2) NOT NULL,
    FOREIGN KEY (screening_id) REFERENCES screening(screening_id)
);

CREATE TABLE IF NOT EXISTS ticket_sale (
    sale_id SERIAL PRIMARY KEY,
    ticket_id SERIAL NOT NULL,
    email varchar(255) NOT NULL,
    payment_method varchar(255) NOT NULL,
    purchase_quantity int NOT NULL,
    FOREIGN KEY (ticket_id) REFERENCES ticket(ticket_id),
    FOREIGN KEY (email) REFERENCES account(email)
);

CREATE TABLE IF NOT EXISTS movie_actor (
    movie_id SERIAL NOT NULL,
    person_id SERIAL NOT NULL,
    character_name varchar(255) NOT NULL,
    PRIMARY KEY (movie_id, person_id),
    FOREIGN KEY (movie_id) REFERENCES movie(movie_id),
    FOREIGN KEY (person_id) REFERENCES Persons(person_id)
);

CREATE TABLE IF NOT EXISTS movie_producer (
    movie_id SERIAL NOT NULL,
    person_id SERIAL NOT NULL,
    PRIMARY KEY (movie_id, person_id),
    FOREIGN KEY (movie_id) REFERENCES movie(movie_id),
    FOREIGN KEY (person_id) REFERENCES Persons(person_id)
);

CREATE TABLE IF NOT EXISTS movie_director (
    movie_id SERIAL NOT NULL,
    person_id SERIAL NOT NULL,
    PRIMARY KEY (movie_id, person_id),
    FOREIGN KEY (movie_id) REFERENCES movie(movie_id),
    FOREIGN KEY (person_id) REFERENCES Persons(person_id)
);

CREATE TABLE IF NOT EXISTS movie_writer (
    movie_id SERIAL NOT NULL,
    person_id SERIAL NOT NULL,
    PRIMARY KEY (movie_id, person_id),
    FOREIGN KEY (movie_id) REFERENCES movie(movie_id),
    FOREIGN KEY (person_id) REFERENCES Persons(person_id)
);