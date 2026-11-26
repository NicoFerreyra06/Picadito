create table users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email VARCHAR(150) unique not null,
    name VARCHAR(50) not null,
    password_hash VARCHAR(255) NOT NULL
)