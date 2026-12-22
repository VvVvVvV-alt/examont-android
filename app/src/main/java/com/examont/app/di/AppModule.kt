package com.examont.app.di

import com.examont.core.repository.AiHintRepository
import com.examont.core.repository.AiHintRepositoryStub
import com.examont.core.repository.CollectionRepository
import com.examont.core.repository.CollectionRepositoryStub
import com.examont.core.repository.TaskRepository
import com.examont.core.repository.TaskRepositoryStub
import com.examont.core.usecase.RequestAiHintUseCase
import com.examont.core.usecase.SubmitAttemptUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Связывание интерфейсов репозиториев с заглушками.
 * Когда появится БД/бэкенд — заменить на реальные реализации.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideTaskRepository(): TaskRepository = TaskRepositoryStub()

    @Provides
    @Singleton
    fun provideCollectionRepository(): CollectionRepository = CollectionRepositoryStub()

    @Provides
    @Singleton
    fun provideAiHintRepository(): AiHintRepository = AiHintRepositoryStub()

    @Provides
    @Singleton
    fun provideRequestAiHintUseCase(
        aiHintRepository: AiHintRepository,
        taskRepository: TaskRepository
    ): RequestAiHintUseCase = RequestAiHintUseCase(aiHintRepository, taskRepository)

    @Provides
    @Singleton
    fun provideSubmitAttemptUseCase(): SubmitAttemptUseCase = SubmitAttemptUseCase()
}
