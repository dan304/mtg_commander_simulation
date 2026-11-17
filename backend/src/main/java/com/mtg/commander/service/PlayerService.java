package com.mtg.commander.service;

import com.mtg.commander.model.Card;
import com.mtg.commander.model.Player;

/** Planned owner of transactional player and zone state operations after persistence is implemented. */
public class PlayerService {

    Player[] players = null;
    // manages a few player related things, game state, 4 decks, etc.

    public Player[] initialize4Players() {
        // The implementation plan is documented in README.md; avoid creating partial persistent state here.
        // Implementation for initializing 4 players,
        // give them each a deck, and set up the game state.
    }

    public Player[] getPlayers(){
        return this.players;
    }

    public Card[] getCardsForBattlefieldForPlayer(int playerId){

    }

    public Card[] getDeckForPlayer(int playerId){

    }

}
