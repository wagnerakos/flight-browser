CREATE TABLE airline (
    id      UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    name    VARCHAR(50) NOT NULL
);

CREATE TABLE city (
    id              UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    name            VARCHAR(50) NOT NULL,
    population      INT NOT NULL
);

CREATE TABLE flight (
    id                      UUID DEFAULT RANDOM_UUID() PRIMARY KEY,
    airline_id              UUID NOT NULL REFERENCES airline (id),
    departure_city_id       UUID NOT NULL REFERENCES city (id),
    destination_city_id     UUID NOT NULL REFERENCES city (id),
    duration_minute         SMALLINT NOT NULL,
    distance_km             SMALLINT NOT NULL
);
