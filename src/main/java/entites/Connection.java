package entites;


import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity @AllArgsConstructor
@NoArgsConstructor @Builder
@Getter @Setter @ToString
/**
 * Represents a single login attempt registered by the honeypot
 */
public class Connection implements IEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    Long id;

    @Column(columnDefinition = "TIMESTAMP(0)")
    LocalDateTime timeStamp;
    String ip;
    String loginName;
    String password;


    @Override
    public Long getID() {
        return id;
    }
}
