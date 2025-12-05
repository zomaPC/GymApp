package com.example.gymprogress.domain.usecase

import com.example.gymprogress.domain.model.TrainingObjective
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test

class CalculateIntensityZonesUseCaseTest {

    private lateinit var calculateIntensityZonesUseCase: CalculateIntensityZonesUseCase

    @Before
    fun setUp() {
        calculateIntensityZonesUseCase = CalculateIntensityZonesUseCase()
    }

    @Test
    fun `invoke with valid 1RM returns correct zones and weights`() {
        // GIVEN (Dado) un 1RM de 100kg (fácil de calcular)
        val oneRm = 100

        // WHEN (Cuando) llamamos al UseCase
        val result = calculateIntensityZonesUseCase(oneRm)

        // THEN (Entonces) verificamos los resultados

        // 1. Verificamos que el mapa no esté vacío y tenga las 3 categorías
        assertThat(result).isNotEmpty()
        assertThat(result.keys).containsExactly(
            TrainingObjective.STRENGTH,
            TrainingObjective.HYPERTROPHY,
            TrainingObjective.ENDURANCE
        )

        // 2. Verificamos los cálculos específicos para FUERZA (STRENGTH)
        val strengthZones = result[TrainingObjective.STRENGTH]
        assertThat(strengthZones).isNotNull()
        // La primera zona de fuerza es 90-100% (1-3 reps)
        assertThat(strengthZones!![0].weightRange).isEqualTo("90 - 100 kg")
        // La segunda zona de fuerza es 85-89% (4-5 reps)
        assertThat(strengthZones[1].weightRange).isEqualTo("85 - 89 kg")

        // 3. Verificamos los cálculos para HIPERTROFIA (HYPERTROPHY)
        val hypertrophyZones = result[TrainingObjective.HYPERTROPHY]
        assertThat(hypertrophyZones).isNotNull()
        // La primera zona de hipertrofia es 79-84% (6-8 reps)
        assertThat(hypertrophyZones!![0].weightRange).isEqualTo("79 - 84 kg")

        // 4. Verificamos los cálculos para RESISTENCIA (ENDURANCE)
        val enduranceZones = result[TrainingObjective.ENDURANCE]
        assertThat(enduranceZones).isNotNull()
        // La zona de resistencia es 60-69% (13-15+ reps)
        assertThat(enduranceZones!![0].weightRange).isEqualTo("60 - 69 kg")
    }

    @Test
    fun `invoke with zero or negative 1RM returns empty map`() {
        // GIVEN un 1RM inválido (0)
        val oneRm = 0

        // WHEN llamamos al UseCase
        val result = calculateIntensityZonesUseCase(oneRm)

        // THEN el resultado debe ser un mapa vacío
        assertThat(result).isEmpty()
    }
}