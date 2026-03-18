package com.bluemix.vitals.domain.model

/**
 * Utility object for comparing vital records to determine "best" and "worst" readings
 *
 * Used primarily for dashboard summary to find:
 * - Best reading: Lowest overall severity (more NORMAL statuses)
 * - Worst reading: Highest overall severity (more CRITICAL statuses)
 */
object VitalRecordComparator {

    /**
     * Severity order mapping for comparison
     * Lower score = better health status
     */
    private val severityOrder = mapOf(
        AlertSeverity.NORMAL to 0,
        AlertSeverity.WARNING to 1,
        AlertSeverity.CRITICAL to 2
    )

    /**
     * Calculate a composite score for a vital record
     * Lower score = better overall health
     *
     * Score is calculated by:
     * 1. Summing severity scores of all vitals
     * 2. Weighing CRITICAL statuses more heavily
     */
    private fun calculateScore(record: VitalRecord): Int {
        val status = record.vitalStatus
        val statuses = listOf(
            status.temperatureStatus,
            status.pulseStatus,
            status.respiratoryRateStatus,
            status.spo2Status,
            status.systolicStatus,
            status.diastolicStatus
        )

        return statuses.sumOf { severityOrder[it] ?: 0 }
    }

    /**
     * Returns the better reading (lower severity / healthier)
     *
     * @param record1 First vital record
     * @param record2 Second vital record
     * @return The record with better (lower) overall severity, or null if both null
     */
    fun getBetter(record1: VitalRecord?, record2: VitalRecord?): VitalRecord? {
        return when {
            record1 == null -> record2
            record2 == null -> record1
            else -> {
                val score1 = calculateScore(record1)
                val score2 = calculateScore(record2)
                if (score1 <= score2) record1 else record2
            }
        }
    }

    /**
     * Returns the worse reading (higher severity / less healthy)
     *
     * @param record1 First vital record
     * @param record2 Second vital record
     * @return The record with worse (higher) overall severity, or null if both null
     */
    fun getWorse(record1: VitalRecord?, record2: VitalRecord?): VitalRecord? {
        return when {
            record1 == null -> record2
            record2 == null -> record1
            else -> {
                val score1 = calculateScore(record1)
                val score2 = calculateScore(record2)
                if (score1 >= score2) record1 else record2
            }
        }
    }

    /**
     * Compare two vital records
     *
     * @return Negative if record1 is better, positive if record2 is better, 0 if equal
     */
    fun compare(record1: VitalRecord, record2: VitalRecord): Int {
        val score1 = calculateScore(record1)
        val score2 = calculateScore(record2)
        return score1.compareTo(score2)
    }

    /**
     * Find the best (healthiest) reading from a list
     *
     * @param records List of vital records
     * @return The record with the lowest severity score, or null if list is empty
     */
    fun findBest(records: List<VitalRecord>): VitalRecord? {
        return records.minByOrNull { calculateScore(it) }
    }

    /**
     * Find the worst (least healthy) reading from a list
     *
     * @param records List of vital records
     * @return The record with the highest severity score, or null if list is empty
     */
    fun findWorst(records: List<VitalRecord>): VitalRecord? {
        return records.maxByOrNull { calculateScore(it) }
    }

    /**
     * Sort records from best to worst
     *
     * @param records List of vital records
     * @return Sorted list with best (healthiest) readings first
     */
    fun sortByHealth(records: List<VitalRecord>): List<VitalRecord> {
        return records.sortedBy { calculateScore(it) }
    }

    /**
     * Sort records from worst to best
     *
     * @param records List of vital records
     * @return Sorted list with worst (least healthy) readings first
     */
    fun sortBySeverity(records: List<VitalRecord>): List<VitalRecord> {
        return records.sortedByDescending { calculateScore(it) }
    }

    /**
     * Get a human-readable comparison result
     *
     * @param record1 First vital record
     * @param record2 Second vital record
     * @return Description of which record is better/worse
     */
    fun getComparisonDescription(record1: VitalRecord, record2: VitalRecord): String {
        val score1 = calculateScore(record1)
        val score2 = calculateScore(record2)

        return when {
            score1 < score2 -> "First reading is healthier"
            score1 > score2 -> "Second reading is healthier"
            else -> "Both readings have similar health status"
        }
    }

    /**
     * Calculate the health improvement/decline between two readings
     *
     * @param earlier Earlier vital record
     * @param later Later vital record
     * @return Positive if health improved, negative if declined, 0 if same
     */
    fun calculateHealthChange(earlier: VitalRecord, later: VitalRecord): Int {
        val earlierScore = calculateScore(earlier)
        val laterScore = calculateScore(later)
        return earlierScore - laterScore // Positive = improvement (lower score is better)
    }

    /**
     * Check if health has improved between two readings
     *
     * @param earlier Earlier vital record
     * @param later Later vital record
     * @return true if health improved (score decreased)
     */
    fun hasImproved(earlier: VitalRecord, later: VitalRecord): Boolean {
        return calculateHealthChange(earlier, later) > 0
    }

    /**
     * Check if health has declined between two readings
     *
     * @param earlier Earlier vital record
     * @param later Later vital record
     * @return true if health declined (score increased)
     */
    fun hasDeclined(earlier: VitalRecord, later: VitalRecord): Boolean {
        return calculateHealthChange(earlier, later) < 0
    }
}