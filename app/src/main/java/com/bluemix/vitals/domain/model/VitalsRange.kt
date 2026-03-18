package com.bluemix.vitals.domain.model

/**
 * Represents a range for vital signs with hard validation and warning thresholds
 *
 * Hard limits prevent impossible/typo values (e.g., SpO2 > 100%)
 * Clinical thresholds flag medical concerns based on age/gender
 */
data class VitalRange(
    // Hard validation limits (universal - prevent typos/impossible values)
    val hardMin: Double,      // Below this = Invalid/Block save
    val hardMax: Double,      // Above this = Invalid/Block save

    // Clinical thresholds (age/gender specific)
    val criticalLow: Double,  // Below this = CRITICAL severity
    val warningLow: Double,   // Below this = WARNING severity
    val normalMin: Double,    // Normal range start
    val normalMax: Double,    // Normal range end
    val warningHigh: Double,  // Above this = WARNING severity
    val criticalHigh: Double  // Above this = CRITICAL severity
) {
    /**
     * Check if value passes hard validation (prevents impossible values)
     * @return true if valid, false if should be blocked
     */
    fun isValid(value: Double): Boolean {
        return value in hardMin..hardMax
    }

    /**
     * Evaluate the clinical severity for a given value
     * @return AlertSeverity based on clinical thresholds
     */
    fun evaluate(value: Double): AlertSeverity {
        return when {
            value < criticalLow || value > criticalHigh -> AlertSeverity.CRITICAL
            value < warningLow || value > warningHigh -> AlertSeverity.WARNING
            value in normalMin..normalMax -> AlertSeverity.NORMAL
            else -> AlertSeverity.WARNING // In between warning and normal
        }
    }

    /**
     * Get a human-readable validation message
     */
    fun getValidationMessage(value: Double): String? {
        return when {
            value < hardMin -> "Value too low. Minimum allowed: $hardMin"
            value > hardMax -> "Value too high. Maximum allowed: $hardMax"
            else -> null
        }
    }

    /**
     * Get a human-readable severity message
     */
    fun getSeverityMessage(value: Double): String {
        return when (evaluate(value)) {
            AlertSeverity.CRITICAL -> when {
                value < criticalLow -> "Critically low (< $criticalLow)"
                else -> "Critically high (> $criticalHigh)"
            }

            AlertSeverity.WARNING -> when {
                value < warningLow -> "Below normal range (< $warningLow)"
                else -> "Above normal range (> $warningHigh)"
            }

            AlertSeverity.NORMAL -> "Normal range ($normalMin - $normalMax)"
        }
    }
}

/**
 * Integer version for vital signs that use whole numbers
 * (Pulse, Respiratory Rate, SpO2, Blood Pressure)
 */
data class VitalRangeInt(
    // Hard validation limits (universal)
    val hardMin: Int,
    val hardMax: Int,

    // Clinical thresholds (age/gender specific)
    val criticalLow: Int,
    val warningLow: Int,
    val normalMin: Int,
    val normalMax: Int,
    val warningHigh: Int,
    val criticalHigh: Int
) {
    /**
     * Check if value passes hard validation
     */
    fun isValid(value: Int): Boolean {
        return value in hardMin..hardMax
    }

    /**
     * Evaluate the clinical severity for a given value
     */
    fun evaluate(value: Int): AlertSeverity {
        return when {
            value < criticalLow || value > criticalHigh -> AlertSeverity.CRITICAL
            value < warningLow || value > warningHigh -> AlertSeverity.WARNING
            value in normalMin..normalMax -> AlertSeverity.NORMAL
            else -> AlertSeverity.WARNING
        }
    }

    /**
     * Get a human-readable validation message
     */
    fun getValidationMessage(value: Int): String? {
        return when {
            value < hardMin -> "Value too low. Minimum allowed: $hardMin"
            value > hardMax -> "Value too high. Maximum allowed: $hardMax"
            else -> null
        }
    }

    /**
     * Get a human-readable severity message
     */
    fun getSeverityMessage(value: Int): String {
        return when (evaluate(value)) {
            AlertSeverity.CRITICAL -> when {
                value < criticalLow -> "Critically low (< $criticalLow)"
                else -> "Critically high (> $criticalHigh)"
            }

            AlertSeverity.WARNING -> when {
                value < warningLow -> "Below normal range (< $warningLow)"
                else -> "Above normal range (> $warningHigh)"
            }

            AlertSeverity.NORMAL -> "Normal range ($normalMin - $normalMax)"
        }
    }
}