package com.example.clarifica.core.di

import com.example.clarifica.features.achievements.data.AchievementRepository
import com.example.clarifica.features.achievements.data.AchievementRepositoryImpl
import com.example.clarifica.features.learn.data.LearnRepository
import com.example.clarifica.features.learn.data.LearnRepositoryImpl
import com.example.clarifica.features.learn.data.datasource.LearnDataSource
import com.example.clarifica.features.learn.data.datasource.LearnDataSourceImpl
import com.example.clarifica.features.learn.data.datasource.ArticleProgressDataSource
import com.example.clarifica.features.learn.data.datasource.ArticleProgressDataSourceImpl
import com.example.clarifica.features.medications.data.MedicationRepository
import com.example.clarifica.features.medications.data.MedicationRepositoryImpl
import com.example.clarifica.features.medications.data.MedicationAssistantRepository
import com.example.clarifica.features.medications.data.MedicationAssistantRepositoryImpl
import com.example.clarifica.features.medications.data.datasource.MedicationDataSource
import com.example.clarifica.features.medications.data.datasource.MedicationDataSourceImpl
import com.example.clarifica.features.medications.data.datasource.SavedMedicationDataSource
import com.example.clarifica.features.medications.data.datasource.SavedMedicationDataSourceImpl
import com.example.clarifica.features.procedures.data.ProcedureRepository
import com.example.clarifica.features.procedures.data.ProcedureRepositoryImpl
import com.example.clarifica.features.procedures.data.datasource.ProcedureDataSource
import com.example.clarifica.features.procedures.data.datasource.ProcedureDataSourceImpl
import com.example.clarifica.features.procedures.data.datasource.ProcedureChecklistProgressDataSource
import com.example.clarifica.features.procedures.data.datasource.ProcedureChecklistProgressDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMedicationAssistantRepository(
        impl: MedicationAssistantRepositoryImpl
    ): MedicationAssistantRepository

    @Binds
    @Singleton
    abstract fun bindArticleProgressDataSource(
        impl: ArticleProgressDataSourceImpl
    ): ArticleProgressDataSource

    @Binds
    @Singleton
    abstract fun bindLearnDataSource(
        impl: LearnDataSourceImpl
    ): LearnDataSource

    @Binds
    @Singleton
    abstract fun bindLearnRepository(
        impl: LearnRepositoryImpl
    ): LearnRepository

    @Binds
    @Singleton
    abstract fun bindMedicationDataSource(
        impl: MedicationDataSourceImpl
    ): MedicationDataSource

    @Binds
    @Singleton
    abstract fun bindSavedMedicationDataSource(
        impl: SavedMedicationDataSourceImpl
    ): SavedMedicationDataSource

    @Binds
    @Singleton
    abstract fun bindMedicationRepository(
        impl: MedicationRepositoryImpl
    ): MedicationRepository

    @Binds
    @Singleton
    abstract fun bindProcedureRepository(
        impl: ProcedureRepositoryImpl
    ): ProcedureRepository

    @Binds
    @Singleton
    abstract fun bindProcedureDataSource(
        impl: ProcedureDataSourceImpl
    ): ProcedureDataSource

    @Binds
    @Singleton
    abstract fun bindProcedureChecklistProgressDataSource(
        impl: ProcedureChecklistProgressDataSourceImpl
    ): ProcedureChecklistProgressDataSource

    @Binds
    @Singleton
    abstract fun bindAchievementRepository(
        impl: AchievementRepositoryImpl
    ): AchievementRepository
}
