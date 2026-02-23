package com.example.myapp.di

/**
 * Dependency Injection modülü.
 * Hilt, Koin veya manual DI için kullanılır.
 *
 * Hilt örneği:
 * ```
 * @Module
 * @InstallIn(SingletonComponent::class)
 * object AppModule {
 *
 *     @Provides
 *     @Singleton
 *     fun provideUserRepository(): UserRepository {
 *         return UserRepositoryImpl()
 *     }
 * }
 * ```
 *
 * Koin örneği:
 * ```
 * val appModule = module {
 *     single<UserRepository> { UserRepositoryImpl() }
 *     viewModel { HomeViewModel(get()) }
 * }
 * ```
 */
// TODO: DI modüllerini buraya ekleyin
