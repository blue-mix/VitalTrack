package com.bluemix.vitals.core.di

import androidx.room.Room
import com.bluemix.vitals.core.mock.DataSeeder
import com.bluemix.vitals.data.local.database.VitalsDatabase
import com.bluemix.vitals.data.repository.PatientRepositoryImpl
import com.bluemix.vitals.data.repository.VitalRecordRepositoryImpl
import com.bluemix.vitals.domain.repository.PatientRepository
import com.bluemix.vitals.domain.repository.VitalRecordRepository
import com.bluemix.vitals.domain.usecase.patient.AddPatientUseCase
import com.bluemix.vitals.domain.usecase.patient.DeletePatientUseCase
import com.bluemix.vitals.domain.usecase.patient.GetPatientsUseCase
import com.bluemix.vitals.domain.usecase.patient.UpdatePatientUseCase
import com.bluemix.vitals.domain.usecase.vitals.AddVitalRecordUseCase
import com.bluemix.vitals.domain.usecase.vitals.DeleteVitalRecordUseCase
import com.bluemix.vitals.domain.usecase.vitals.GetDashboardSummaryUseCase
import com.bluemix.vitals.domain.usecase.vitals.GetVitalRecordsUseCase
import com.bluemix.vitals.presentation.dashboard.DashboardViewModel
import com.bluemix.vitals.presentation.patient.vm.AddEditPatientViewModel
import com.bluemix.vitals.presentation.patient.vm.PatientDetailViewModel
import com.bluemix.vitals.presentation.patient.vm.PatientListViewModel
import com.bluemix.vitals.presentation.vitalrecord.AddVitalRecordViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // ========== DATABASE ==========

    single {
        Room.databaseBuilder(
            androidContext(),
            VitalsDatabase::class.java,
            VitalsDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    // ========== SEEDER ==========

    single {
        DataSeeder(
            patientRepository = get(),
            addPatientUseCase = get(),
            addVitalRecordUseCase = get()
        )
    }

    // ========== DAOs ==========

    single { get<VitalsDatabase>().patientDao() }
    single { get<VitalsDatabase>().vitalRecordDao() }

    // ========== REPOSITORIES ==========

    single<PatientRepository> {
        PatientRepositoryImpl(patientDao = get())
    }

    single<VitalRecordRepository> {
        VitalRecordRepositoryImpl(vitalRecordDao = get(), patientDao = get())
    }

    // ========== USE CASES — PATIENT ==========

    factory { AddPatientUseCase(patientRepository = get()) }
    factory { UpdatePatientUseCase(patientRepository = get()) }
    factory { DeletePatientUseCase(patientRepository = get(), vitalRecordRepository = get()) }
    factory { GetPatientsUseCase(patientRepository = get()) }

    // ========== USE CASES — VITAL RECORDS ==========

    factory { AddVitalRecordUseCase(vitalRecordRepository = get()) }
    factory { GetVitalRecordsUseCase(vitalRecordRepository = get()) }
    factory { GetDashboardSummaryUseCase(vitalRecordRepository = get()) }
    factory { DeleteVitalRecordUseCase(vitalRecordRepository = get()) }

    // ========== VIEW MODELS ==========

    viewModel {
        PatientListViewModel(
            getPatientsUseCase = get(),
            deletePatientUseCase = get()
        )
    }

    viewModel {
        AddEditPatientViewModel(
            addPatientUseCase = get(),
            updatePatientUseCase = get(),
            getPatientsUseCase = get()
        )
    }

    viewModel {
        PatientDetailViewModel(
            getPatientsUseCase = get(),
            getVitalRecordsUseCase = get()
        )
    }

    viewModel {
        AddVitalRecordViewModel(
            addVitalRecordUseCase = get(),
            getPatientsUseCase = get()
        )
    }

    viewModel {
        DashboardViewModel(
            getDashboardSummaryUseCase = get(),
            getPatientsUseCase = get()
        )
    }
}