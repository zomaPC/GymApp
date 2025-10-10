package com.example.gymprogress.ui.utils

object WorkoutCalculator {
    /**
     * Calcula la Repetición Máxima (1RM) estimada usando la fórmula de Epley.
     * Es más precisa para repeticiones entre 1 y 10.
     *
     * @param weight El peso levantado (en kg o lbs).
     * @param reps Las repeticiones completadas.
     * @return El 1RM estimado, o null si las repeticiones son 0 o el peso es 0.
     */

    fun estimateOneRepMax(weight: Double, reps: Int): Double?{
        if (reps <= 0 || weight <= 0) {
            return null
        }
        if(reps == 1){
            return weight
        }
        return weight * (1.0 + reps.toDouble() / 30.0)
    }
    fun formatWeight(value: Double?): String {
        return value?.let { String.format("%.1f", it) } ?: "0.0"
    }
}