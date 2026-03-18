package com.bluemix.vitals.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bluemix.vitals.presentation.dashboard.DashboardScreen
import com.bluemix.vitals.presentation.patient.ui.AddEditPatientScreen
import com.bluemix.vitals.presentation.patient.ui.PatientDetailScreen
import com.bluemix.vitals.presentation.patient.ui.PatientListScreen
import com.bluemix.vitals.presentation.vitalrecord.AddVitalRecordScreen

/**
 * App navigation routes
 */
sealed class Screen(val route: String) {
    object PatientList : Screen("patient_list")
    object AddPatient : Screen("add_patient")
    object EditPatient : Screen("edit_patient/{patientId}") {
        fun createRoute(patientId: Long) = "edit_patient/$patientId"
    }

    object PatientDetail : Screen("patient_detail/{patientId}") {
        fun createRoute(patientId: Long) = "patient_detail/$patientId"
    }

    object AddVitalRecord : Screen("add_vital/{patientId}") {
        fun createRoute(patientId: Long) = "add_vital/$patientId"
    }

    object Dashboard : Screen("dashboard/{patientId}") {
        fun createRoute(patientId: Long) = "dashboard/$patientId"
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.PatientList.route,

        ) {
        // Patient List
        composable(Screen.PatientList.route) {
            PatientListScreen(
                onAddPatient = { navController.navigate(Screen.AddPatient.route) },
                onPatientClick = { patientId ->
                    navController.navigate(Screen.PatientDetail.createRoute(patientId))
                }
            )
        }

        // Add Patient
        composable(Screen.AddPatient.route) {
            AddEditPatientScreen(
                patientId = null,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Edit Patient
        composable(
            route = Screen.EditPatient.route,
            arguments = listOf(navArgument("patientId") { type = NavType.LongType })
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getLong("patientId")
            AddEditPatientScreen(
                patientId = patientId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Patient Detail
        composable(
            route = Screen.PatientDetail.route,
            arguments = listOf(navArgument("patientId") { type = NavType.LongType })
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getLong("patientId") ?: return@composable
            PatientDetailScreen(
                patientId = patientId,
                onNavigateBack = { navController.popBackStack() },
                onAddVitals = { navController.navigate(Screen.AddVitalRecord.createRoute(patientId)) },
                onEditPatient = { navController.navigate(Screen.EditPatient.createRoute(patientId)) },
                onViewDashboard = { navController.navigate(Screen.Dashboard.createRoute(patientId)) }
            )
        }

        // Add Vital Record
        composable(
            route = Screen.AddVitalRecord.route,
            arguments = listOf(navArgument("patientId") { type = NavType.LongType })
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getLong("patientId") ?: return@composable
            AddVitalRecordScreen(
                patientId = patientId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Dashboard
        composable(
            route = Screen.Dashboard.route,
            arguments = listOf(navArgument("patientId") { type = NavType.LongType })
        ) { backStackEntry ->
            val patientId = backStackEntry.arguments?.getLong("patientId") ?: return@composable
            DashboardScreen(
                patientId = patientId,
                onNavigateBack = { navController.popBackStack() },
                onAddVitals = { navController.navigate(Screen.AddVitalRecord.createRoute(patientId)) }
            )
        }
    }
}