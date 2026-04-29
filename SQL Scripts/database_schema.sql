CREATE TABLE IF NOT EXISTS account (
    email varchar(255) PRIMARY KEY,
    password varchar(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS client (
    email varchar(255) PRIMARY KEY,
    name varchar(255) NOT NULL,
    address varchar(255) NOT NULL,
    description text,
    in_reward_program boolean NOT NULL,
    free_tickets INT NOT NULL DEFAULT 0,
    FOREIGN KEY (email) REFERENCES account(email) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS admin (
    email varchar(255) PRIMARY KEY,
    FOREIGN KEY (email) REFERENCES account(email) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS payment_method (
    card_number varchar(16) PRIMARY KEY,
    email varchar(255) NOT NULL,
    payment_type varchar(255) NOT NULL,
    billing_address varchar(255),
    FOREIGN KEY (email) REFERENCES client(email) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS language (
    language_id SERIAL PRIMARY KEY,
    name varchar(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS movie (
    movie_id SERIAL PRIMARY KEY,
    title varchar(255) NOT NULL,
    major_studio boolean NOT NULL,
    release_date DATE NOT NULL,
    length_minutes int NOT NULL,
    original_language_id INT NOT NULL,
    FOREIGN KEY (original_language_id) REFERENCES language(language_id)
);

CREATE TABLE IF NOT EXISTS theater (
    theater_id SERIAL PRIMARY KEY,
    occupancy int NOT NULL,
    is_3d boolean NOT NULL,
    has_fancy_sound boolean NOT NULL
);

CREATE TABLE IF NOT EXISTS screening (
    screening_id SERIAL PRIMARY KEY,
    theater_id INT NOT NULL,
    movie_id INT NOT NULL,
    date DATE NOT NULL,
    time TIME NOT NULL,
    UNIQUE(theater_id, date, time),
    FOREIGN KEY (theater_id) REFERENCES theater(theater_id) ON DELETE CASCADE,
    FOREIGN KEY (movie_id) REFERENCES movie(movie_id) ON DELETE CASCADE
);


CREATE TABLE IF NOT EXISTS movie_language (
    movie_id INT NOT NULL,
    language_id INT NOT NULL,
    PRIMARY KEY (movie_id, language_id),
    FOREIGN KEY (movie_id) REFERENCES movie(movie_id) ON DELETE CASCADE,
    FOREIGN KEY (language_id) REFERENCES language(language_id)
);

CREATE TABLE IF NOT EXISTS ticket (
    ticket_id SERIAL PRIMARY KEY,
    screening_id INT NOT NULL,
    num_tickets int NOT NULL,
    price decimal(10, 2) NOT NULL,
    FOREIGN KEY (screening_id) REFERENCES screening(screening_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS ticket_sale (
    sale_id SERIAL PRIMARY KEY,
    screening_id INT NOT NULL,
    ticket_id INT NOT NULL,
    email varchar(255),
    card_number varchar(16),
    purchase_quantity int NOT NULL,
    FOREIGN KEY (screening_id) REFERENCES screening(screening_id),
    FOREIGN KEY (ticket_id) REFERENCES ticket(ticket_id),
    FOREIGN KEY (email) REFERENCES client(email),
    FOREIGN KEY (card_number) REFERENCES payment_method(card_number)
);

CREATE TABLE IF NOT EXISTS person (
    person_id SERIAL PRIMARY KEY,
    name varchar(255) NOT NULL,
    date_of_birth DATE NOT NULL,
    biography text
);

CREATE TABLE IF NOT EXISTS award (
    award_id SERIAL PRIMARY KEY,
    person_id INT NOT NULL,
    title varchar(255) NOT NULL,
    year INT NOT NULL,
    role varchar(255) NOT NULL,
    movie_name varchar(255) NOT NULL,
    FOREIGN KEY (person_id) REFERENCES person(person_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS movie_actor (
    movie_id INT NOT NULL,
    person_id INT NOT NULL,
    character_name varchar(255) NOT NULL,
    PRIMARY KEY (movie_id, person_id, character_name),
    FOREIGN KEY (movie_id) REFERENCES movie(movie_id),
    FOREIGN KEY (person_id) REFERENCES person(person_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS movie_producer (
    movie_id INT NOT NULL,
    person_id INT NOT NULL,
    PRIMARY KEY (movie_id, person_id),
    FOREIGN KEY (movie_id) REFERENCES movie(movie_id),
    FOREIGN KEY (person_id) REFERENCES person(person_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS movie_director (
    movie_id INT NOT NULL,
    person_id INT NOT NULL,
    PRIMARY KEY (movie_id, person_id),
    FOREIGN KEY (movie_id) REFERENCES movie(movie_id),
    FOREIGN KEY (person_id) REFERENCES person(person_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS movie_writer (
    movie_id INT NOT NULL,
    person_id INT NOT NULL,
    PRIMARY KEY (movie_id, person_id),
    FOREIGN KEY (movie_id) REFERENCES movie(movie_id),
    FOREIGN KEY (person_id) REFERENCES person(person_id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_payment_method_email ON payment_method(email);
CREATE INDEX IF NOT EXISTS idx_screening_theater_date ON screening(theater_id, date);
CREATE INDEX IF NOT EXISTS idx_screening_movie ON screening(movie_id);
CREATE INDEX IF NOT EXISTS idx_ticket_screening ON ticket(screening_id);
CREATE INDEX IF NOT EXISTS idx_ticket_sale_email ON ticket_sale(email);
CREATE INDEX IF NOT EXISTS idx_ticket_sale_ticket ON ticket_sale(ticket_id);
CREATE INDEX IF NOT EXISTS idx_movie_title ON movie(title);
CREATE INDEX IF NOT EXISTS idx_movie_release_date ON movie(release_date);
CREATE INDEX IF NOT EXISTS idx_movie_actor_person ON movie_actor(person_id);
CREATE INDEX IF NOT EXISTS idx_movie_director_person ON movie_director(person_id);