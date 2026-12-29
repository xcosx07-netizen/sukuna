package com.srtking11.jujutsu.state;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerJujutsuState {
    public static final int MAX_FINGERS = 20;

    private static final Map<UUID, Data> STATES = new ConcurrentHashMap<>();

    public static Data get(UUID playerId) {
        return STATES.computeIfAbsent(playerId, id -> new Data());
    }

    public static final class Data {
        public int fingers = 0;
        public boolean sukunaForm = false;
        public long domainCooldownUntilMs = 0L;
        public long activeDomainUntilMs = 0L;
        public boolean gojoDomainActive = false;

        public void addFinger() {
            if (fingers < MAX_FINGERS) {
                fingers++;
            }
            sukunaForm = true;
            gojoDomainActive = false;
        }

        public void toggleForm() {
            if (fingers > 0) {
                sukunaForm = !sukunaForm;
            }
        }
    }
}
