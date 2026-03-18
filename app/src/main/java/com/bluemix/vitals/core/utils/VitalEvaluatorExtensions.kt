package com.bluemix.vitals.core.utils

import com.bluemix.vitals.domain.model.AlertSeverity
import com.bluemix.vitals.domain.model.Patient
import com.bluemix.vitals.domain.model.VitalEvaluator
import com.bluemix.vitals.domain.model.VitalThresholdsProvider

/**
 * Extension functions on VitalEvaluator for per-vital live preview
 *
 * These are called from AddVitalRecordViewModel as the user types,
 * so the UI can show a colour-coded severity badge next to each field
 * in real time — before the full form is submitted.
 *
 * Each function returns null when thresholds cannot be resolved
 * (e.g. patient not yet loaded) so the UI can hide the badge cleanly.
 */

fun VitalEvaluator.evaluateTemperaturePreview(
    patient: Patient,
    temperature: Double
): AlertSeverity? = runCatching {
    VitalThresholdsProvider.getThresholds(patient).temperature.evaluate(temperature)
}.getOrNull()

fun VitalEvaluator.evaluatePulsePreview(
    patient: Patient,
    pulse: Int
): AlertSeverity? = runCatching {
    VitalThresholdsProvider.getThresholds(patient).pulse.evaluate(pulse)
}.getOrNull()

fun VitalEvaluator.evaluateRespRatePreview(
    patient: Patient,
    respiratoryRate: Int
): AlertSeverity? = runCatching {
    VitalThresholdsProvider.getThresholds(patient).respiratoryRate.evaluate(respiratoryRate)
}.getOrNull()

fun VitalEvaluator.evaluateSpo2Preview(
    patient: Patient,
    spo2: Int
): AlertSeverity? = runCatching {
    VitalThresholdsProvider.getThresholds(patient).spo2.evaluate(spo2)
}.getOrNull()

fun VitalEvaluator.evaluateSystolicPreview(
    patient: Patient,
    systolic: Int
): AlertSeverity? = runCatching {
    VitalThresholdsProvider.getThresholds(patient).systolic.evaluate(systolic)
}.getOrNull()

fun VitalEvaluator.evaluateDiastolicPreview(
    patient: Patient,
    diastolic: Int
): AlertSeverity? = runCatching {
    VitalThresholdsProvider.getThresholds(patient).diastolic.evaluate(diastolic)
}.getOrNull()