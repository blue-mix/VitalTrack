package com.bluemix.vitals.domain.model

enum class AgeGroup {
    CHILD,  // < 12 years
    ADULT;  // >= 12 years

    companion object {
        fun fromAge(age: Int): AgeGroup {
            return if (age < 12) {
                CHILD
            } else {
                ADULT
            }
        }
    }
}