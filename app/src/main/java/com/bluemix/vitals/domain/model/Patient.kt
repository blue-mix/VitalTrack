package com.bluemix.vitals.domain.model

data class Patient(
    val id: Long,
    val uhid: String,
    val uuid: String,
    val name: String,
    val gender: Gender,
    val age: Int,
    val mobile: String?,
) {
    // This allows you to call patient.ageGroup just like a normal variable
    val ageGroup: AgeGroup
        get() = AgeGroup.fromAge(age)
}