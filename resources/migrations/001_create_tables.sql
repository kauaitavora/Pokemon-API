CREATE TABLE pokemons (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    types TEXT[] NOT NULL
);

CREATE TABLE trainers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL
);

CREATE TABLE captures (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    trainer_id UUID NOT NULL REFERENCES trainers(id),
    pokemon_id UUID NOT NULL REFERENCES pokemons(id),
    team BOOLEAN NOT NULL DEFAULT FALSE
);
