package org.Agregador.services.impl;


import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.Agregador.models.entities.SolicitudDeEliminacion.SpamStats;
import org.Agregador.models.repository.ISpamStatsRepository;
import org.Agregador.services.ISpamStatsService;
import org.springframework.stereotype.Service;

@Service

public class SpamStatsService implements ISpamStatsService {
    private final ISpamStatsRepository spamStatsRepository;

    public SpamStatsService(ISpamStatsRepository spamStatsRepository) {
        this.spamStatsRepository = spamStatsRepository;
    }

    @Transactional
    @Override
    public void incrementRejectedBySpam() {
        SpamStats stats = spamStatsRepository.findById(1L)
                .orElseGet(() -> spamStatsRepository.save(new SpamStats(1L, 0L)));

        stats.setRejectedBySpam(stats.getRejectedBySpam() + 1);
        // Como estamos en @Transactional, con JPA se hace flush solo;
        // si querés ser explícito:
        // spamStatsRepository.save(stats);
    }
    @Override
    public long getRejectedBySpamCount() {
        return spamStatsRepository.findById(1L)
                .map(SpamStats::getRejectedBySpam)
                .orElse(0L);
    }
}
