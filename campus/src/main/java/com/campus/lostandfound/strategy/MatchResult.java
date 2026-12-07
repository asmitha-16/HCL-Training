package com.campus.lostandfound.strategy;

import com.campus.lostandfound.model.FoundItem;

import java.util.Objects;

/**
 * Immutable Java record representing a match evaluation result between a lost item
 * and a candidate found item (Day 17: DTO-like class converted to record).
 */
public record MatchResult(FoundItem foundItem, double score, String strategyUsed)
        implements Comparable<MatchResult> {

    public MatchResult {
        Objects.requireNonNull(foundItem, "foundItem must not be null");
        if (score < 0.0 || score > 1.0) {
            throw new IllegalArgumentException("Match score must be between 0.0 and 1.0, got: " + score);
        }
        strategyUsed = (strategyUsed == null || strategyUsed.isBlank())
                ? "DefaultMatchStrategy"
                : strategyUsed.strip();
    }

    // Backward-compatible accessor delegates for existing callers
    public FoundItem getFoundItem() {
        return foundItem;
    }

    public double getScore() {
        return score;
    }

    public String getStrategyUsed() {
        return strategyUsed;
    }

    public int getConfidencePercentage() {
        return (int) Math.round(score * 100);
    }

    public String getMatchTier() {
        if (score >= 0.80) return "HIGH CONFIDENCE MATCH";
        if (score >= 0.60) return "MODERATE MATCH";
        if (score >= 0.40) return "LOW / POSSIBLE MATCH";
        return "POOR MATCH";
    }

    @Override
    public int compareTo(MatchResult other) {
        return Double.compare(other.score, this.score);
    }

    @Override
    public String toString() {
        return String.format("[%d%% - %s] %s (Found: %s at %s, Locker: %s)",
                getConfidencePercentage(), getMatchTier(),
                foundItem.getTitle(), foundItem.getFoundDate(),
                foundItem.getLocation(), foundItem.getLockerNumber());
    }
}
