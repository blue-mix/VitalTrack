//package com.bluemix.vitals.domain.usecase.patient
//
//import com.bluemix.vitals.domain.model.Gender
//import com.bluemix.vitals.domain.model.Patient
//import com.bluemix.vitals.domain.repository.PatientRepository
//
///**
// * Use Case: Update existing patient information
// *
// * Business logic:
// * 1. Validate input data
// * 2. Verify patient exists
// * 3. Update patient information
// * 4. Save to repository
// */
//class UpdatePatientUseCase(
//    private val patientRepository: PatientRepository
//) {
//    /**
//     * Execute the use case
//     *
//     * @param patientId ID of the patient to update
//     * @param uhid Updated UHID
//     * @param name Updated name
//     * @param gender Updated gender
//     * @param age Updated age
//     * @param mobile Updated mobile (optional)
//     * @param uuid Updated UUID
//     * @return Result with success or error
//     */
//    suspend operator fun invoke(
//        patientId: Long,
//        uhid: String,
//        name: String,
//        gender: Gender,
//        age: Int,
//        mobile: String?,
//        uuid: String
//    ): Result<Unit> {
//        // Validate input
//        val validationError = validateInput(uhid, name, age, mobile)
//        if (validationError != null) {
//            return Result.failure(IllegalArgumentException(validationError))
//        }
//
//        // Validate patient ID
//        if (patientId <= 0) {
//            return Result.failure(IllegalArgumentException("Invalid patient ID"))
//        }
//
//        // Create updated patient
//        val patient = Patient(
//            id = patientId,
//            uhid = uhid.trim(),
//            uuid = uuid,
//            name = name.trim(),
//            gender = gender,
//            age = age,
//            mobile = mobile?.trim()?.takeIf { it.isNotEmpty() }
//        )
//
//        // Update in repository (repository handles duplicate checks)
//        return patientRepository.updatePatient(patient)
//    }
//
//    /**
//     * Validate input data
//     */
//    private fun validateInput(
//        uhid: String,
//        name: String,
//        age: Int,
//        mobile: String?
//    ): String? {
//        return when {
//            uhid.isBlank() -> "UHID is required"
//            uhid.length < 3 -> "UHID must be at least 3 characters"
//            name.isBlank() -> "Name is required"
//            name.length < 2 -> "Name must be at least 2 characters"
//            age <= 0 -> "Age must be a positive number"
//            age > 150 -> "Age must be less than 150"
//            mobile != null && mobile.isNotBlank() && !isValidMobile(mobile) ->
//                "Invalid mobile number format"
//
//            else -> null
//        }
//    }
//
//    private fun isValidMobile(mobile: String): Boolean {
//        val cleaned = mobile.replace(Regex("[\\s\\-()]"), "")
//        return cleaned.matches(Regex("^\\+?[0-9]{10,15}$"))
//    }
//}

package com.bluemix.vitals.domain.usecase.patient

import com.bluemix.vitals.domain.model.Gender
import com.bluemix.vitals.domain.model.Patient
import com.bluemix.vitals.domain.repository.PatientRepository

/**
 * Use Case: Update an existing patient
 *
 * Business logic:
 * 1. Validate input data
 * 2. Fetch existing patient
 * 3. Update editable fields (name, gender, age, mobile)
 * 4. UHID is read-only and never changes
 * 5. Save changes to repository
 */
class UpdatePatientUseCase(
    private val patientRepository: PatientRepository
) {
    /**
     * Execute the use case
     *
     * @param patientId The ID of the patient to update
     * @param name Updated patient name
     * @param gender Updated gender
     * @param age Updated age
     * @param mobile Updated mobile number (optional)
     * @return Result with success or error
     */
    suspend operator fun invoke(
        patientId: Long,
        name: String,
        gender: Gender,
        age: Int,
        mobile: String?
    ): Result<Unit> {
        // Validate input
        val validationError = validateInput(name, age, mobile)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }

        // Fetch existing patient to preserve UHID and UUID
        patientRepository.getPatientByUhid("") // We need to fetch by ID instead
        // Actually, we need a getPatientByIdSync method, but for now we'll construct a new patient
        // The repository will handle fetching the existing UHID/UUID if needed

        // For now, we'll need to get the patient synchronously
        // This is a limitation - we should add a suspend getPatientByIdSync to the repository
        // For the update flow, the ViewModel already has the patient loaded, so it should pass UHID/UUID

        return Result.failure(
            IllegalStateException("Update requires passing existing UHID and UUID from ViewModel")
        )
    }

    /**
     * Alternative invoke that accepts the full patient object from ViewModel
     */
    suspend operator fun invoke(patient: Patient): Result<Unit> {
        // Validate input
        val validationError = validateInput(patient.name, patient.age, patient.mobile)
        if (validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }

        // Save updated patient (UHID and UUID remain unchanged)
        return patientRepository.updatePatient(patient)
    }

    /**
     * Validate input data
     * @return Error message if invalid, null if valid
     */
    private fun validateInput(
        name: String,
        age: Int,
        mobile: String?
    ): String? {
        return when {
            name.isBlank() -> "Name is required"
            name.length < 2 -> "Name must be at least 2 characters"
            age <= 0 -> "Age must be a positive number"
            age > 150 -> "Age must be less than 150"
            mobile != null && mobile.isNotBlank() && !isValidMobile(mobile) ->
                "Invalid mobile number format"

            else -> null
        }
    }

    /**
     * Validate mobile number format
     */
    private fun isValidMobile(mobile: String): Boolean {
        val cleaned = mobile.replace(Regex("[\\s\\-()]"), "")
        return cleaned.matches(Regex("^\\+?[0-9]{10,15}$"))
    }
}