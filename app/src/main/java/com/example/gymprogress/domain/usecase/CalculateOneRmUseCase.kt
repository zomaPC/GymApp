package com.example.gymprogress.domain.usecase

import com.example.gymprogress.domain.model.OneRmResult
import kotlin.math.roundToInt

class CalculateOneRmUseCase : UseCase<Pair<Int, Int>, OneRmResult>() {

    override suspend fun execute(input: Pair<Int, Int>): OneRmResult {
        val (weight, reps) = input
        return if (weight <= 0 || reps <= 0 || reps > 6) {
            throw CalculateOneRmException.InvalidInputException()
        } else  {
            val brzycki = (weight / (1.0278 - (0.0278 * reps))).roundToInt()
            val epley = (weight * (1 + (0.0333 * reps))).roundToInt()
            val oConner = (weight * (1 + (0.025 * reps))).roundToInt()
            val average = ((brzycki + epley + oConner) / 3.0).roundToInt()
            OneRmResult(
                brzycki = brzycki,
                epley = epley,
                oConner = oConner,
                average = average
            )
        }
    }
    sealed class CalculateOneRmException(): Exception(){
        class InvalidInputException : CalculateOneRmException()
    }
}

