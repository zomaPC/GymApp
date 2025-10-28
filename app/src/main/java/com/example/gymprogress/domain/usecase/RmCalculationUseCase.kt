package com.example.gymprogress.domain.usecase

import com.example.gymprogress.domain.model.WarmUpSet

class RmCalculationUseCase : UseCase<Double, List<WarmUpSet>>() {
    override suspend fun execute(input: Double): List<WarmUpSet> {

        return listOf(
            WarmUpSet(
                "1",
                "${(input * 0.2).toInt()} (solo barra)",
                "10-12",
                "60 s",
                "Calentamiento ligero"
            ),
            WarmUpSet("2", "${(input * 0.4).toInt()}", "8", "90 s", "Enfoque en la técnica"),
            WarmUpSet("3", "${(input * 0.6).toInt()}", "5", "120 s", "Aumenta la intensidad"),
            WarmUpSet("4", "${(input * 0.8).toInt()}", "3", "180 s", "Peso considerable"),
            WarmUpSet("5", "${(input * 0.9).toInt()}", "1", "240 s", "Aproximación final")
        )
    }
}