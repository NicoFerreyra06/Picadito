package com.nicoferreyra.picadito.team;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "teams")
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, name = "invite_code", length = 8)
    private String inviteCode;

    @Column(nullable = false)
    private int votingHours;

    @Builder
    public Team (String name, String inviteCode) {
        this.name = name;
        this.inviteCode = inviteCode;
        this.votingHours = 48;
    }
}
