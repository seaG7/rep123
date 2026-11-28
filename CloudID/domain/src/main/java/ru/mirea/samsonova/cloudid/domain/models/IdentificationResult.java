package ru.mirea.samsonova.cloudid.domain.models;

import java.util.Collections;
import java.util.List;

public class IdentificationResult {
    private final CloudType cloudType;
    private final List<Classification> topMatches;

    public IdentificationResult(CloudType cloudType, List<Classification> topMatches) {
        this.cloudType = cloudType;
        this.topMatches = topMatches == null ? Collections.emptyList() : topMatches;
    }

    public CloudType getCloudType() {
        return cloudType;
    }

    public List<Classification> getTopMatches() {
        return topMatches;
    }
}
