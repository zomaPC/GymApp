package com.example.gymprogress.domain.usecase

import com.example.gymprogress.domain.model.BilboRoutine
import com.example.gymprogress.domain.model.BilboSet
import javax.inject.Inject
import kotlin.math.roundToInt

class CalculateBilboRoutineUseCase @Inject constructor() {

    operator fun invoke(oneRm: Int): BilboRoutine {
        if (oneRm <= 0) return BilboRoutine(emptyList())

        val activationWeight = (oneRm * 0.50).roundToInt()
        val mainSeriesWeight = (oneRm * 0.72).roundToInt() // Usamos un promedio (70-75%)

        val sets = listOf(
            BilboSet(
                title = "Serie de Activación (Bilbo)",
                weight = "$activationWeight kg",
                reps = "15-50 (Máximas posibles)",
                description = "Realiza repeticiones explosivas, dejando 1-3 en reserva."
            ),
            BilboSet(
                title = "Series Principales",
                weight = "$mainSeriesWeight kg",
                reps = "3-4 series de 6-12 reps",
                description = "Después de un descanso adecuado, enfócate en el volumen."
            )
        )
        return BilboRoutine(sets)
    }
}