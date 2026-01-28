-- Insert default admin user (password: admin123)
INSERT INTO users (username, password, email, role) VALUES 
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin@musicapi.com', 'ADMIN');

-- Insert test user (password: user123)
INSERT INTO users (username, password, email, role) VALUES 
('testuser', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi6', 'user@musicapi.com', 'USER');

-- Insert artists
INSERT INTO artists (name, type) VALUES
('Serj Tankian', 'SINGER'),
('Mike Shinoda', 'SINGER'),
('Michel Teló', 'SINGER'),
('Guns N'' Roses', 'BAND');

-- Insert albums
INSERT INTO albums (title, release_year) VALUES
-- Serj Tankian albums
('Harakiri', 2012),
('Black Blooms', 2018),
('The Rough Dog', 2022),
-- Mike Shinoda albums
('The Rising Tied', 2005),
('Post Traumatic', 2018),
('Post Traumatic EP', 2018),
('Where''d You Go', 2006),
-- Michel Teló albums
('Bem Sertanejo', 2011),
('Bem Sertanejo - O Show (Ao Vivo)', 2012),
('Bem Sertanejo - (1ª Temporada) - EP', 2011),
-- Guns N' Roses albums
('Use Your Illusion I', 1991),
('Use Your Illusion II', 1991),
('Greatest Hits', 2004);

-- Link albums to artists
-- Serj Tankian albums (artist_id = 1)
INSERT INTO album_artists (album_id, artist_id) VALUES
(1, 1),  -- Harakiri
(2, 1),  -- Black Blooms
(3, 1);  -- The Rough Dog

-- Mike Shinoda albums (artist_id = 2)
INSERT INTO album_artists (album_id, artist_id) VALUES
(4, 2),  -- The Rising Tied
(5, 2),  -- Post Traumatic
(6, 2),  -- Post Traumatic EP
(7, 2);  -- Where'd You Go

-- Michel Teló albums (artist_id = 3)
INSERT INTO album_artists (album_id, artist_id) VALUES
(8, 3),  -- Bem Sertanejo
(9, 3),  -- Bem Sertanejo - O Show (Ao Vivo)
(10, 3); -- Bem Sertanejo - (1ª Temporada) - EP

-- Guns N' Roses albums (artist_id = 4)
INSERT INTO album_artists (album_id, artist_id) VALUES
(11, 4), -- Use Your Illusion I
(12, 4), -- Use Your Illusion II
(13, 4); -- Greatest Hits
