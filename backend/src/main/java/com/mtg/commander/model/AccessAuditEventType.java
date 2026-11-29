package com.mtg.commander.model;

public enum AccessAuditEventType {
    REQUEST_CREATED,
    REQUEST_APPROVED,
    REQUEST_DENIED,
    REQUEST_CANCELLED,
    REQUEST_EXPIRED,
    LEASE_ISSUED,
    LEASE_CONSUMED,
    LEASE_EXPIRED,
    LEASE_REVOKED
}
