package com.mtg.commander.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AccessControlService {
    
    private static final Logger logger = LoggerFactory.getLogger(AccessControlService.class);
    
    private final Map<String, AccessToken> accessTokens = new ConcurrentHashMap<>();
    private final Map<String, String> generatedCodes = new ConcurrentHashMap<>();
    
    public static class AccessToken {
        private final String token;
        private final String endpoint;
        private final int playerId;
        private final String targetPlayerId;
        private final long expiryTime;
        private final boolean used;
        
        public AccessToken(String token, String endpoint, int playerId, String targetPlayerId, long expiryTime) {
            this.token = token;
            this.endpoint = endpoint;
            this.playerId = playerId;
            this.targetPlayerId = targetPlayerId;
            this.expiryTime = expiryTime;
            this.used = false;
        }
        
        // Getters
        public String getToken() { return token; }
        public String getEndpoint() { return endpoint; }
        public int getPlayerId() { return playerId; }
        public String getTargetPlayerId() { return targetPlayerId; }
        public long getExpiryTime() { return expiryTime; }
        public boolean isUsed() { return used; }
        
        public boolean isValid() {
            return !used && System.currentTimeMillis() < expiryTime;
        }
    }
    
    /**
     * Generates a new access code for specific endpoint with parameters
     */
    public String generateAccessCode(String endpoint, int playerId, String targetPlayerId) {
        // Generate a random token
        String token = UUID.randomUUID().toString();
        
        // Set expiry time (e.g., 1 hour)
        long expiryTime = System.currentTimeMillis() + (60 * 60 * 1000);
        
        AccessToken accessToken = new AccessToken(token, endpoint, playerId, targetPlayerId, expiryTime);
        accessTokens.put(token, accessToken);
        
        // Store the generated code for later retrieval
        String code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        generatedCodes.put(code, token);
        
        return code;
    }
    
    /**
     * Validates if a given access code is valid and returns the corresponding token
     */
    public AccessToken validateAccessCode(String code) {
        String token = generatedCodes.get(code);
        if (token != null) {
            AccessToken accessToken = accessTokens.get(token);
            if (accessToken != null && accessToken.isValid()) {
                return accessToken;
            } else if (accessToken != null && !accessToken.isValid()) {
                // Log expired access attempts
                logger.warn("Access code {} attempted but is expired", code);
            }
        } else {
            // Log invalid access attempts
            logger.warn("Invalid access code {} attempted", code);
        }
        return null;
    }
    
    /**
     * Marks an access code as used (one-time use) and removes it from tracking
     */
    public boolean markAsUsed(String code) {
        String token = generatedCodes.get(code);
        if (token != null) {
            AccessToken accessToken = accessTokens.get(token);
            if (accessToken != null && !accessToken.isUsed()) {
                // Mark as used in the access tokens map
                accessToken = new AccessToken(accessToken.getToken(), accessToken.getEndpoint(), 
                    accessToken.getPlayerId(), accessToken.getTargetPlayerId(), accessToken.getExpiryTime());
                accessTokens.put(token, accessToken);
                
                // Remove from generated codes (one-time use)
                generatedCodes.remove(code);
                
                logger.info("Access code {} successfully used and removed", code);
                return true;
            } else if (accessToken != null && accessToken.isUsed()) {
                logger.warn("Access code {} already used", code);
            }
        } else {
            logger.warn("Attempted to use non-existent access code: {}", code);
        }
        return false;
    }
    
    /**
     * Logs unauthorized attempts
     */
    public void logUnauthorizedAttempt(String endpoint, String attemptedBy) {
        logger.warn("Unauthorized attempt to access endpoint {} by {}", endpoint, attemptedBy);
    }
}