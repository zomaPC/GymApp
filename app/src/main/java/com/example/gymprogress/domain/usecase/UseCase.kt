package com.example.gymprogress.domain.usecase

abstract class UseCase<in Input, out Output> {
    abstract suspend fun execute(input: Input): Output

    suspend operator fun invoke(input: Input): Result<Output> =
        try {
            Result.success(execute(input))
        } catch (e: Exception) {
            Result.failure(e)
        }
}