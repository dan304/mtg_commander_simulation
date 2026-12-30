package com.mtg.commander.service;

import com.mtg.commander.model.GameCardInstance;
import com.mtg.commander.repository.GameCardInstanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CardFaceSyncService {
    private final GameCardInstanceRepository instances;

    public CardFaceSyncService(GameCardInstanceRepository instances) {
        this.instances = instances;
    }

    /** Applies newly imported back faces to cards that are already part of a game. */
    @Transactional
    public void syncDoubleFacedCards() {
        instances.findAllByCatalogCardBackNameIsNotNull()
                .forEach((GameCardInstance card) -> card.syncFace(null));
    }
}
