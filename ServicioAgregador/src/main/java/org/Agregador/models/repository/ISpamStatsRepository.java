package org.Agregador.models.repository;

import org.Agregador.models.entities.SolicitudDeEliminacion.SpamStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ISpamStatsRepository extends JpaRepository<SpamStats, Long> {
}
