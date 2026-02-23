package com.example.myapp.domain.usecase

/**
 * Use Case katmanı - İş mantığını kapsüller.
 * Her Use Case tek bir iş kuralını temsil eder (Single Responsibility).
 *
 * Örnek:
 * ```
 * class GetUsersUseCase(
 *     private val repository: UserRepository
 * ) {
 *     suspend operator fun invoke(): Result<List<User>> {
 *         return try {
 *             Result.success(repository.getUsers())
 *         } catch (e: Exception) {
 *             Result.failure(e)
 *         }
 *     }
 * }
 * ```
 */
// TODO: Use Case sınıflarını buraya ekleyin
