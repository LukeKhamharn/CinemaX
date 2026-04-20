INSERT INTO theater (occupancy, is_3d, has_fancy_sound) VALUES 
(150, true, true),
(80, true, false),
(100, false, true),
(50, false, false);

INSERT INTO language (name, language_id) VALUES
('English', 1),
('Japanese', 2),
('Korean', 3);

INSERT INTO movie (movie_id, title, major_studio, release_date, length_minutes, original_language_id) VALUES 
(1, 'Saving Private Ryan', true, '1998-07-24', 169, 1),
(2, 'Demon Slayer: Kimetsu No Yaiba Infinity Castle', true, '2025-06-18', 155, 2),
(3, 'Train to Busan', false, '2016-07-20', 118, 3);

INSERT INTO movie_language (movie_id, language_id) VALUES
(1, 1),
(2, 1),
(2, 2),
(3, 1),
(3, 3);

INSERT INTO person (person_id, name, date_of_birth, biography, awards) VALUES
-- Directors of private ryan, kimetsu no yaiba, and train to busan
(1, 'Steven Spielberg', '1946-12-18', 'Steven Allan Spielberg is an American film director, producer, and screenwriter. He is considered one of the founding pioneers of the New Hollywood era and one of the most popular directors and producers in film history.', 'Academy Award for Best Director, Golden Globe Award for Best Director, BAFTA Award for Best Direction'),
(2, 'Haruo Sotozaki', '1974-02-01', 'Haruo Sotozaki is a Japanese anime director known for his work on the Demon Slayer: Kimetsu no Yaiba series.', 'Tokyo Anime Award for Best Director For Demon Slayer: Kimetsu no Yaiba – The Movie: Mugen Train'),
(3, 'Yeon Sang-ho', '1977-12-25', 'Yeon Sang-ho is a South Korean film director and screenwriter, known for his work in both live-action and animated films.', 'Blue Dragon Film Award for Best Director For Train to Busan'),

-- Persons related to Saving Private Ryan
-- Writer of Saving Private Ryan
(4, 'Robert Rodat', '1955-06-29', 'Robert Rodat is an American screenwriter and film producer, best known for writing the screenplay for Saving Private Ryan.', 'Academy Award for Best Original Screenplay, Writers Guild of America Award for Best Original Screenplay'),
-- Producers of Saving Private Ryan
(5, 'Ian Bryce', '1970-11-15', 'Ian Bryce is a British film producer, known for his work on films such as Saving Private Ryan and Gladiator.', 'BAFTA Award for Best Film For Saving Private Ryan'),
(6, 'Mark Gordon', '1956-08-10', 'Mark Gordon is an American film and television producer, known for his work on films such as Saving Private Ryan and The Day After Tomorrow.', 'Academy Award for Best Picture For Saving Private Ryan'),
(7, 'Gary Levinsohn', '1962-11-28', 'Gary Levinsohn is an American film producer, known for his work on films such as Saving Private Ryan and The Patriot.', 'Academy Award for Best Picture For Saving Private Ryan'),
-- Actors related to Saving Private Ryan
(8, 'Matt Damon', '1970-10-08', 'Matthew Paige Damon is an American actor, film producer, and screenwriter. He has received various accolades, including an Academy Award and two Golden Globe Awards.', 'Academy Award for Best Actor For Good Will Hunting, Golden Globe Award for Best Actor – Motion Picture Drama For The Martian'),
(9, 'Tom Hanks', '1956-07-09', 'Thomas Jeffrey Hanks is an American actor and filmmaker. He is known for his comedic and dramatic roles in films such as Forrest Gump, Saving Private Ryan, and Cast Away.', 'Academy Award for Best Actor For Forrest Gump, Golden Globe Award for Best Actor – Motion Picture Drama For Cast Away'),

-- Persons related to Kimetsu no Yaiba 
-- Writers of Kimetsu no Yaiba
(10, 'Koyoharu Gotouge', '1989-05-05', 'Koyoharu Gotouge is a Japanese manga artist, best known for creating the manga series Demon Slayer: Kimetsu no Yaiba.', 'Kodansha Manga Award For Demon Slayer: Kimetsu no Yaiba'),
(11, 'Hikaru Kondo', '1985-03-12', 'Hikaru Kondo is a Japanese screenwriter, known for his work on the Demon Slayer: Kimetsu no Yaiba series.', 'Tokyo Anime Award for Best Screenplay For Demon Slayer: Kimetsu no Yaiba – The Movie: Mugen Train'),
-- Producers of Kimetsu no Yaiba
(12, 'Akifumi Fujio', '1975-09-20', 'Akifumi Fujio is a Japanese film producer, known for his work on the Demon Slayer: Kimetsu no Yaiba series.', 'Tokyo Anime Award for Best Film For Demon Slayer: Kimetsu no Yaiba – The Movie: Mugen Train'),
(13, 'Yuma Takahashi', '1980-11-30', 'Yuma Takahashi is a Japanese film producer, known for his work on the Demon Slayer: Kimetsu no Yaiba series.', 'Tokyo Anime Award for Best Film For Demon Slayer: Kimetsu no Yaiba – The Movie: Mugen Train'),
(14, 'Masanori Miyake', '1978-04-15', 'Masanori Miyake is a Japanese film producer, known for his work on the Demon Slayer: Kimetsu no Yaiba series.', 'Tokyo Anime Award for Best Film For Demon Slayer: Kimetsu no Yaiba – The Movie: Mugen Train'),
-- Actors related to Kimetsu no Yaiba
(15, 'Zack Aguillar', '1990-01-10', 'Zack Aguilar is an American voice actor, known for his work on the English dub of the Demon Slayer: Kimetsu no Yaiba series.', 'Behind the Voice Actors Award for Best Male Vocal Performance in an Anime Television Series/OVA For Demon Slayer: Kimetsu no Yaiba'),
(16, 'Natsuki Hanae', '1991-06-26', 'Natsuki Hanae is a Japanese voice actor, known for his work on the Demon Slayer: Kimetsu no Yaiba series.', 'Tokyo Anime Award for Best Voice Actor For Demon Slayer: Kimetsu no Yaiba – The Movie: Mugen Train'),

-- Persons related to Train to Busan
-- Writer of Train to Busan
(17, 'Park Joo-suk', '1975-10-15', 'Park Joo-suk is a South Korean screenwriter, known for his work on the Train to Busan series.', 'Blue Dragon Film Award for Best Screenplay For Train to Busan'),
-- Producers of Train to Busan
(18, 'Lee Dong-ha', '1970-05-20', 'Lee Dong-ha is a South Korean film producer, known for his work on the Train to Busan series.', 'Blue Dragon Film Award for Best Film For Train to Busan'),
(19, 'Kim Woo-taek', '1972-08-30', 'Kim Woo-taek is a South Korean film producer, known for his work on the Train to Busan series.', 'Blue Dragon Film Award for Best Film For Train to Busan'),
(20, 'Yeon-ho Kim', '1978-12-05', 'Yeon-ho Kim is a South Korean film producer, known for his work on the Train to Busan series.', 'Blue Dragon Film Award for Best Film For Train to Busan'),
-- Actors related to Train to Busan
(21, 'Gong Yoo', '1979-07-10', 'Gong Ji-cheol, known professionally as Gong Yoo, is a South Korean actor, known for his work in both television and film.', 'Baeksang Arts Award for Best Actor For Train to Busan'),
(22, 'Ma Dong-seok', '1971-03-01', 'Ma Dong-seok, also known as Don Lee, is a South Korean actor, known for his work in both television and film.', 'Blue Dragon Film Award for Best Supporting Actor For Train to Busan');

INSERT INTO movie_director (movie_id, person_id) VALUES
(1, 1),
(2, 2),
(3, 3);

INSERT INTO movie_writer (movie_id, person_id) VALUES
(1,4),
(2,10),
(2,11),
(3,3),
(3,17);

INSERT INTO movie_producer (movie_id, person_id) VALUES
(1,5),
(1,6),
(1,7),
(2,12),
(2,13),
(2,14),
(3,18),
(3,19),
(3,20);

INSERT INTO movie_actor (movie_id, person_id, character_name) VALUES
(1,8, 'Private Ryan'),
(1,9, 'Captain Miller'),
(2,21, 'Tanjiro Kamado'),
(2,22, 'Tanjiro Kamado'),
(3,21, 'Seok-woo'),
(3,22, 'Sang-hwa');
