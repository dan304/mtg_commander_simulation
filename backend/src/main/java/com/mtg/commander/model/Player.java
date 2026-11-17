/**
 * Current player-state model. The planned game persistence refactor will normalize its zones and
 * mutable card state into game/player/zone records instead of persisting these arrays directly.
 */
@Getter
@Setter
public class Player {
    private int lifePoints;
    private Card[] deck;
    private Card[] hand;
    private Card[] graveyard;
    private Card[] exile;
    private Card[] battlefield;
    private Card commander;
    private String name;
    private int playerId;

}
