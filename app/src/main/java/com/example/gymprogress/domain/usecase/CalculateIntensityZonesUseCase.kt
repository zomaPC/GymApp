package com.example.gymprogress.domain.usecase

import com.example.gymprogress.domain.model.IntensityZone
import com.example.gymprogress.domain.model.TrainingObjective
import javax.inject.Inject
import kotlin.math.roundToInt

class CalculateIntensityZonesUseCase @Inject constructor() {

    operator fun invoke(oneRm: Int): Map<TrainingObjective, List<IntensityZone>> {
        if (oneRm <= 0) return emptyMap()

        return mapOf(
            TrainingObjective.STRENGTH to listOf(
                IntensityZone(
                    reps = "1-3",
                    percentage = "90-100%",
                    weightRange = "${(oneRm * 0.90).roundToInt()} - $oneRm kg"
                ),
                IntensityZone(
                    reps = "4-5",
                    percentage = "85-89%",
                    weightRange = "${(oneRm * 0.85).roundToInt()} - ${(oneRm * 0.89).roundToInt()} kg"
                )
            ),
            TrainingObjective.HYPERTROPHY to listOf(
                IntensityZone(
                    reps = "6-8",
                    percentage = "79-84%",
                    weightRange = "${(oneRm * 0.79).roundToInt()} - ${(oneRm * 0.84).roundToInt()} kg"
                ),
                IntensityZone(
                    reps = "9-12",
                    percentage = "70-78%",
                    weightRange = "${(oneRm * 0.70).roundToInt()} - ${(oneRm * 0.78).roundToInt()} kg"
                )
            ),
            TrainingObjective.ENDURANCE to listOf(
                IntensityZone(
                    reps = "13-15+",
                    percentage = "60-69%",
                    weightRange = "${(oneRm * 0.60).roundToInt()} - ${(oneRm * 0.69).roundToInt()} kg"
                )
            )
        )
    }
}