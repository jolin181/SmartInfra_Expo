package com.smartinfra.util;

/**
 * Replicates the priority scoring logic from InfrastructureAsset.js exactly:
 *
 *   const CONDITION_WEIGHTS = { Good: 1, Moderate: 2, Poor: 3 };
 *   priorityScore = weight + complaintCount * 2
 *   priorityLevel: High if score >= 6, Medium if score >= 3, else Low
 */
public final class PriorityUtil {

    private PriorityUtil() {}

    public static int computeScore(String condition, int complaintCount) {
        int weight = switch (condition) {
            case "Good"     -> 1;
            case "Poor"     -> 3;
            default         -> 2; // Moderate or unknown
        };
        return weight + complaintCount * 2;
    }

    public static String computeLevel(int score) {
        if (score >= 6) return "High";
        if (score >= 3) return "Medium";
        return "Low";
    }

    public static String computeLevel(String condition, int complaintCount) {
        return computeLevel(computeScore(condition, complaintCount));
    }
}
