package com.mtg.commander.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

/** Single row written by browsers that have auto-save switched on. */
@Entity
@Table(name = "auto_save_heartbeats")
@Getter
@Setter
public class AutoSaveHeartbeat {
    public static final long SINGLETON_ID = 1;

    @Id
    private Long id = SINGLETON_ID;

    @Column(name = "seen_at", nullable = false)
    private Instant seenAt;

    /** Random id of the only browser that currently may auto save. */
    @Column(name = "holder", length = 64)
    private String holder;

    /** Latest board with moves the browser has not saved yet. */
    @Column(name = "board_json", columnDefinition = "text")
    private String boardJson;

    @Column(name = "board_at")
    private Instant boardAt;
}
