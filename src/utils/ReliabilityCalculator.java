package utils;

import models.*;

/**
 * ReliabilityCalculator class for calculating member reliability scores.
 * 
 * Scoring Algorithm:
 * - Base Score: 50 points
 * - Task Completion Bonus: 40% of total score from completed tasks
 * - Login Frequency Bonus: 25% of total score from frequent logins
 * - Activity Consistency Bonus: 20% of total score from regular activity
 * - Inactivity Penalty: 15% deduction for prolonged inactivity
 */
public class ReliabilityCalculator {
    
    private static final double BASE_SCORE = 50.0;
    private static final double MAX_SCORE = 100.0;
    private static final double MIN_SCORE = 0.0;
    
    // Scoring weights
    private static final double COMPLETION_WEIGHT = 0.40; // 40%
    private static final double LOGIN_WEIGHT = 0.25;      // 25%
    private static final double ACTIVITY_WEIGHT = 0.20;   // 20%
    private static final double INACTIVITY_PENALTY = 0.15; // 15%
    
    // Activity thresholds (in milliseconds)
    private static final long ONE_DAY = 24 * 60 * 60 * 1000;
    private static final long ONE_WEEK = 7 * ONE_DAY;
    private static final long TWO_WEEKS = 14 * ONE_DAY;
    
    /**
     * Calculate the reliability score for a member.
     * @param member the member to calculate score for
     * @param totalTasksInRoom total tasks available in the room
     * @param logEntries list of recent activity logs for this member
     * @return calculated reliability score (0-100)
     */
    public static double calculateReliabilityScore(Member member, int totalTasksInRoom, java.util.List<ActivityLog> logEntries) {
        double score = BASE_SCORE;
        
        // Component 1: Task completion rate (40%)
        double completionBonus = calculateCompletionBonus(member, totalTasksInRoom);
        score += completionBonus;
        
        // Component 2: Login frequency (25%)
        double loginBonus = calculateLoginBonus(logEntries);
        score += loginBonus;
        
        // Component 3: Activity consistency (20%)
        double activityBonus = calculateActivityBonus(logEntries);
        score += activityBonus;
        
        // Component 4: Inactivity penalty (15%)
        double inactivityPenalty = calculateInactivityPenalty(member);
        score -= inactivityPenalty;
        
        // Ensure score is within bounds
        return Math.max(MIN_SCORE, Math.min(MAX_SCORE, score));
    }
    
    /**
     * Calculate task completion bonus.
     * @param member the member
     * @param totalTasks total tasks in room
     * @return bonus points
     */
    private static double calculateCompletionBonus(Member member, int totalTasks) {
        if (totalTasks == 0) {
            return 0;
        }
        
        double completionRate = member.getCompletionRate() / 100.0;
        return completionRate * COMPLETION_WEIGHT * 50; // Max 20 points
    }
    
    /**
     * Calculate login frequency bonus.
     * @param logEntries activity logs for the member
     * @return bonus points
     */
    private static double calculateLoginBonus(java.util.List<ActivityLog> logEntries) {
        if (logEntries == null || logEntries.isEmpty()) {
            return 0;
        }
        
        // Count login events in the last week
        int loginCount = 0;
        long oneWeekAgo = System.currentTimeMillis() - ONE_WEEK;
        
        for (ActivityLog log : logEntries) {
            if (log.getActivityType() == ActivityType.LOGIN && log.getTimestamp() > oneWeekAgo) {
                loginCount++;
            }
        }
        
        // Maximum 7 logins per week gives full bonus
        double loginRate = Math.min(loginCount / 7.0, 1.0);
        return loginRate * LOGIN_WEIGHT * 50; // Max 12.5 points
    }
    
    /**
     * Calculate activity consistency bonus.
     * @param logEntries activity logs for the member
     * @return bonus points
     */
    private static double calculateActivityBonus(java.util.List<ActivityLog> logEntries) {
        if (logEntries == null || logEntries.isEmpty()) {
            return 0;
        }
        
        // Count all activities in the last two weeks
        int activityCount = 0;
        long twoWeeksAgo = System.currentTimeMillis() - TWO_WEEKS;
        
        for (ActivityLog log : logEntries) {
            if (log.getTimestamp() > twoWeeksAgo) {
                activityCount++;
            }
        }
        
        // At least one activity every 2 days is ideal
        double activityRate = Math.min(activityCount / 14.0, 1.0);
        return activityRate * ACTIVITY_WEIGHT * 50; // Max 10 points
    }
    
    /**
     * Calculate inactivity penalty.
     * @param member the member
     * @return penalty points
     */
    private static double calculateInactivityPenalty(Member member) {
        long timeSinceLastActivity = System.currentTimeMillis() - member.getLastLoginTime();
        
        // No penalty if active within the last day
        if (timeSinceLastActivity < ONE_DAY) {
            return 0;
        }
        
        // Increasing penalty based on inactivity duration
        if (timeSinceLastActivity < ONE_WEEK) {
            return INACTIVITY_PENALTY * 50 * 0.25; // 25% penalty
        } else if (timeSinceLastActivity < TWO_WEEKS) {
            return INACTIVITY_PENALTY * 50 * 0.50; // 50% penalty
        } else {
            return INACTIVITY_PENALTY * 50; // 100% penalty (7.5 points)
        }
    }
    
    /**
     * Get a reliability level based on score.
     * @param score the reliability score
     * @return reliability level as string
     */
    public static String getReliabilityLevel(double score) {
        if (score >= 90) {
            return "EXCELLENT";
        } else if (score >= 75) {
            return "GOOD";
        } else if (score >= 60) {
            return "SATISFACTORY";
        } else if (score >= 40) {
            return "NEEDS_IMPROVEMENT";
        } else {
            return "UNRELIABLE";
        }
    }
    
    /**
     * Get a color code for a reliability level (for UI purposes).
     * @param score the reliability score
     * @return color code
     */
    public static String getReliabilityColor(double score) {
        String level = getReliabilityLevel(score);
        switch(level) {
            case "EXCELLENT":
                return "GREEN";
            case "GOOD":
                return "BLUE";
            case "SATISFACTORY":
                return "YELLOW";
            case "NEEDS_IMPROVEMENT":
                return "ORANGE";
            case "UNRELIABLE":
                return "RED";
            default:
                return "GRAY";
        }
    }
}
