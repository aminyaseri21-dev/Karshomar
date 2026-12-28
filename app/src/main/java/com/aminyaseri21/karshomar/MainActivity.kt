
package com.aminyaseri21.karshomar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aminyaseri21.karshomar.core.data.AttendanceRepository
import com.aminyaseri21.karshomar.core.data.SalarySettingsRepository
import com.aminyaseri21.karshomar.core.database.DatabaseProvider
import com.aminyaseri21.karshomar.feature.attendance.AttendanceViewModel
import com.aminyaseri21.karshomar.feature.attendance.AttendanceViewModelFactory
import com.aminyaseri21.karshomar.feature.attendance.SalarySettingsViewModel
import com.aminyaseri21.karshomar.feature.attendance.SalarySettingsViewModelFactory
import com.aminyaseri21.karshomar.feature.dashboard.DashboardScreen
import com.aminyaseri21.karshomar.feature.dashboard.MonthlySalaryScreen
import com.aminyaseri21.karshomar.feature.dashboard.SalarySettingsScreen
import com.aminyaseri21.karshomar.feature.reports.ReportsScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = DatabaseProvider.getDatabase(this)

        val attendanceRepository =
            AttendanceRepository(database.attendanceDao())

        val salarySettingsRepository =
            SalarySettingsRepository(database.salarySettingsDao())

        val attendanceFactory =
            AttendanceViewModelFactory(attendanceRepository)

        val salarySettingsFactory =
            SalarySettingsViewModelFactory(salarySettingsRepository)

        setContent {
            val attendanceViewModel: AttendanceViewModel = viewModel(
                factory = attendanceFactory
            )

            val salarySettingsViewModel: SalarySettingsViewModel = viewModel(
                factory = salarySettingsFactory
            )

            val records by attendanceViewModel.records.collectAsState()
            val settings by salarySettingsViewModel.settings.collectAsState()

            var currentPage by remember {
                mutableStateOf("dashboard")
            }

            when (currentPage) {

                "settings" -> {
                    SalarySettingsScreen(
                        settings = settings,
                        onSave = { newSettings ->
                            salarySettingsViewModel.saveSettings(
                                newSettings
                            )
                        },
                        onBack = {
                            currentPage = "dashboard"
                        }
                    )
                }

                "salary" -> {
                    MonthlySalaryScreen(
                        records = records,
                        settings = settings,
                        onBack = {
                            currentPage = "dashboard"
                        }
                    )
                }

                "reports" -> {
                    ReportsScreen(
                        records = records,
                        settings = settings,
                        onBack = {
                            currentPage = "dashboard"
                        }
                    )
                }

                else -> {
                    DashboardScreen(
                        records = records,

                        onSaveWorkDay = { date, minutes ->
                            attendanceViewModel.saveWorkDay(
                                date,
                                minutes
                            )
                        },

                        onSaveStatus = { date, status ->
                            attendanceViewModel.saveStatus(
                                date,
                                status
                            )
                        },

                        onDeleteRecord = { date ->
                            attendanceViewModel.deleteRecord(date)
                        },

                        onSettingsClick = {
                            currentPage = "settings"
                        },

                        onReportsClick = {
                            currentPage = "reports"
                        },

                        onSalaryClick = {
                            currentPage = "salary"
                        }
                    )
                }
            }
        }
    }
}
