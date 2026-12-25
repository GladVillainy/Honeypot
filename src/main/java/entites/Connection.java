package entites;


import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

@Entity @AllArgsConstructor
@NoArgsConstructor @Builder
@Getter @Setter @ToString
public class Connection implements IEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    Long id;

    LocalDateTime timeStamp;
    String ip;
    String loginName;
    String password;


    @Override
    public Connection getID() {
        return null;
    }
}
