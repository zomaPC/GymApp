package com.example.gymprogress.domain.usecase

import com.example.gymprogress.domain.model.WarmUpSet
import kotlin.math.roundToInt

class RmCalculationUseCase : UseCase<Double, List<WarmUpSet>>() {

    private fun roundToNearestFive(number: Double): Int {
        return (number / 5.0).roundToInt() * 5
    }

    override suspend fun execute(input: Double): List<WarmUpSet> {

        val barWeight = 20
        return listOf(
            WarmUpSet(
                series = "1",
                weight = "$barWeight kg",
                reps = "10-12",
                rest = "60 s",
                notes = "Solo la barra"
            ),
            WarmUpSet(
                series = "2",
                weight = "${roundToNearestFive(input * 0.5)} kg",
                reps = "8",
                rest = "90 s",
                notes = "Primera serie con peso"
            ),
            WarmUpSet(
                series = "3",
                weight = "${roundToNearestFive(input * 0.65)} kg",
                reps = "5",
                rest = "120 s",
                notes = "Aumentando la carga"
            ),
            WarmUpSet(
                series = "4",
                weight = "${roundToNearestFive(input * 0.8)} kg",
                reps = "3",
                rest = "180 s",
                notes = "Serie pesada"
            ),
            WarmUpSet(
                series = "5",
                weight = "${roundToNearestFive(input * 0.9)} kg",
                reps = "1",
                rest = "240 s",
                notes = "Aproximación al 1RM"
            )
        )
    }
}
