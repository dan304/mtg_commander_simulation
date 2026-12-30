package com.mtg.commander.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "actions")
@Getter
@Setter
public class GameAction {
    public enum Type {
        SCRY, SURVEIL, EXPLORE, DRAW, CREATE_TOKEN, SACRIFICE, SEARCH_IN_DECK, DISCARD,
        GAIN_LIFE, PAY_LIFE, RETURN_FROM_GRAVEYARD, BOUNCE, EXILE, DESTROY, COUNTERS,
        HAND_VIEW, LIBRARY_VIEW, COMMANDER_RETURN, DECLARE_ATTACKERS, DECLARE_BLOCKERS
    }

    public enum State {
        PROPOSED, LEASED, RESPONDED, COMPLETED, TRY_AGAIN, DISMISSED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_session_id", nullable = false)
    private Long gameSessionId;

    @Column(name = "player_seat", nullable = false)
    private int playerSeat;

    @Column(nullable = false)
    private int amount;

    @Column(name = "minimum_amount", nullable = false)
    private int minimumAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 30)
    private Type type;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_state", nullable = false, length = 20)
    private State state;

    @Column(name = "preview_ids", nullable = false, columnDefinition = "text")
    private String previewIds = "";

    @Column(name = "stack_ids", nullable = false, columnDefinition = "text")
    private String stackIds = "";

    @Column(name = "top_ids", nullable = false, columnDefinition = "text")
    private String topIds = "";

    @Column(name = "bottom_ids", nullable = false, columnDefinition = "text")
    private String bottomIds = "";

    @Column(name = "graveyard_ids", nullable = false, columnDefinition = "text")
    private String graveyardIds = "";

    @Column(name = "search_spec", columnDefinition = "text")
    private String searchSpec;

    @Column(name = "search_primary_ids", nullable = false, columnDefinition = "text")
    private String searchPrimaryIds = "";

    @Column(name = "search_fallback_ids", nullable = false, columnDefinition = "text")
    private String searchFallbackIds = "";

    @Column(name = "search_fallback_limit", nullable = false)
    private int searchFallbackLimit;

    @Column(name = "search_request_id")
    private Long searchRequestId;

    @Column(name = "search_requester_seat")
    private Integer searchRequesterSeat;

    @Column(name = "message_id")
    private Long legacyQueueMessageId;

    @Column(name = "game_message_id")
    private Long gameMessageId;

    @Column(name = "response_message_id")
    private Long responseMessageId;

    @Column(name = "lease_id")
    private Long leaseId;

    @Column(name = "lease_use")
    private Integer leaseUse;

    @Column(name = "resolution_reason", columnDefinition = "text")
    private String resolutionReason;

    @Column(name = "cleanup_turn")
    private Integer cleanupTurn;

    @Column(name = "cleanup_waived", nullable = false)
    private boolean cleanupWaived;

    @Column(name = "commander_id")
    private Long commanderId;

    @Column(name = "source_zone", length = 20)
    private String sourceZone;

    @Column(name = "destination_zone", length = 20)
    private String destinationZone;

    @Column(name = "return_to_command_zone")
    private Boolean returnToCommandZone;

    @Column(name = "draw_may_be_declined", nullable = false)
    private boolean drawMayBeDeclined;

    @Column(name = "draw_result_acknowledged", nullable = false)
    private boolean drawResultAcknowledged;

    @Column(name = "life_request_id")
    private Long lifeRequestId;

    @Column(name = "life_may_be_declined", nullable = false)
    private boolean lifeMayBeDeclined;

    @Column(name = "life_result_acknowledged", nullable = false)
    private boolean lifeResultAcknowledged;

    @Column(name = "counter_request_id")
    private Long counterRequestId;

    @Column(name = "counter_requester_seat")
    private Integer counterRequesterSeat;

    @Column(name = "counter_type", length = 40)
    private String counterType;

    @Column(name = "counter_name", length = 100)
    private String counterName;

    @Column(name = "counter_target_ids", columnDefinition = "text")
    private String counterTargetIds;

    /** JSON token stack quantities (name, selected, total) of the targeted tokens. */
    @Column(name = "counter_stacks", columnDefinition = "text")
    private String counterStacks;

    @Column(name = "counter_may_be_declined", nullable = false)
    private boolean counterMayBeDeclined;

    @Column(name = "counter_result_acknowledged", nullable = false)
    private boolean counterResultAcknowledged;

    @Column(name = "counter_removal", nullable = false)
    private boolean counterRemoval;

    @Column(name = "counter_recipient_independent", nullable = false)
    private boolean counterRecipientIndependent;

    /** JSON payload of attacker and blocker declarations. */
    @Column(name = "combat_data", columnDefinition = "text")
    private String combatData;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Version
    private long version;
}
