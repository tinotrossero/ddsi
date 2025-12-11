package org.Agregador.models.entities.SolicitudDeEliminacion;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Entity
@Table(name = "spam_stats")
public class SpamStats {

    @Id
    private Long id = 1L; // siempre 1, así solo hay un registro

    @Setter
    private long rejectedBySpam;

    public SpamStats() {}

    public SpamStats(Long id, long rejectedBySpam) {
        this.id = id;
        this.rejectedBySpam = rejectedBySpam;
    }

}
