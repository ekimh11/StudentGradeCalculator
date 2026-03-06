package com.example.kotlin_app.model

/**
 * Data class representing a Student and their scores.
 * Includes logic for automatic grade calculation.
 */
data class Student(
    val name: String,
    val matricule: String,
    val caScore: Double,           // Continuous Assessment (over 20)
    val attendanceScore: Double,    // Attendance (over 10)
    val finalExamScore: Double,     // Final Exam (over 70)
    val totalScore: Double = caScore + attendanceScore + finalExamScore,
    val grade: String = calculateGrade(totalScore)
) {
    companion object {
        /**
         * Assigns a grade based on the total score (0-100).
         */
        fun calculateGrade(score: Double): String {
            return when {
                score >= 90 -> "A"
                score >= 80 -> "B"
                score >= 70 -> "C"
                score >= 60 -> "D"
                score >= 50 -> "E"
                else -> "F"
            }
        }
    }
}
