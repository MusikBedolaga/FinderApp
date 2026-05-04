package com.finder.match.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "finder.match")
public class MatchAppProperties {

    private int candidateCacheTtlSeconds = 120;
    private int discoverOversampleFactor = 4;
    private int discoverMaxPool = 80;

    public int getCandidateCacheTtlSeconds() {
        return candidateCacheTtlSeconds;
    }

    public void setCandidateCacheTtlSeconds(int candidateCacheTtlSeconds) {
        this.candidateCacheTtlSeconds = candidateCacheTtlSeconds;
    }

    public int getDiscoverOversampleFactor() {
        return discoverOversampleFactor;
    }

    public void setDiscoverOversampleFactor(int discoverOversampleFactor) {
        this.discoverOversampleFactor = discoverOversampleFactor;
    }

    public int getDiscoverMaxPool() {
        return discoverMaxPool;
    }

    public void setDiscoverMaxPool(int discoverMaxPool) {
        this.discoverMaxPool = discoverMaxPool;
    }
}
