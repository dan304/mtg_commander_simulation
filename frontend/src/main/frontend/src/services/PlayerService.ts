import { Player } from '../entities/Player';
import { Card } from '../entities/Card';

/**
 * This service manages the players in the game, including their life points, battlefield, graveyard, and other relevant information. It provides methods to initialize players, retrieve player information by ID, and access specific areas of a player's game state.
 * This should help to offload code from the game page component, and also allow for future endpoints for AI players to be implemented, as they will need access to the same player information.
 */
export class PlayerService {
    private players: Player[] = [];

    constructor() {
    }

    public initialize4Players():  void {
        this.players = [];
        for (let i = 1; i <= 4; i++) {
            const player = new Player(`Player ${i}`, i);
            player.initTestData();
            this.players.push(player);
        }
    }

    getPlayerById(playerId: number): Player | undefined {
        return this.players.find(player => player.playerId === playerId);
    }

    /**
     * careful where we use this one, not only returns this 4 * 100 cards, plus counters and tokens, which costs memory,  
     * but also contains basically all the information any AI player attempting to cheat wishes for. Use with caution.
     */
    getPlayers(): Player[] {
        return this.players;
    }

    public getPlayerBattlefieldById(playerId: number): Card[] {
        let player: Player | undefined = this.players.find(player => player.playerId === playerId);
        return player ? player.battlefield : [];
    }

    /** needed later for lots of graveyard cards */
    public getPlayerGraveyardById(playerId: number): Card[] | undefined {
        return this.players.find(player => player.playerId === playerId)?.graveyard;
    }

}