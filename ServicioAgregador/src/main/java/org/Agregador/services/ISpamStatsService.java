package org.Agregador.services;

import org.springframework.stereotype.Service;


public interface ISpamStatsService {
    void incrementRejectedBySpam();
    long getRejectedBySpamCount();
}
