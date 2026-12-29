create table teams (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(124) NOT NULL,
    invite_code VARCHAR(8) NOT NULL UNIQUE CHECK (char_length(invite_code) = 8),
    voting_hours INT not null default 48,
    check (voting_hours BETWEEN 12 AND 72)
);

create table memberships (
   id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
   user_id BIGINT NOT NULL,
   team_id BIGINT NOT NULL,
   role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'PLAYER')),
   constraint fk_user
       FOREIGN KEY (user_id)
           REFERENCES users(id),
   constraint fk_team
       FOREIGN KEY (team_id)
           REFERENCES teams(id),
   active BOOLEAN NOT NULL DEFAULT TRUE,
   joined_at TIMESTAMPTZ NOT NULL,
   UNIQUE (team_id, user_id)
);