
package com.aminyaseri21.karshomar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aminyaseri21.karshomar.core.data.AdvanceRepository
import com.aminyaseri21.karshomar.core.data.AttendanceRepository
import com.aminyaseri21.karshomar.core.data.SalarySettingsRepository
import com.aminyaseri21.karshomar.core.database.DatabaseProvider
import com.aminyaseri21.karshomar.core.designsystem.KarshomarAppTheme
import com.aminyaseri21.karshomar.feature.attendance.AdvanceViewModel
import com.aminyaseri21.karshomar.feature.attendance.AdvanceViewModelFactory
import com.aminyaseri21.karshomar.feature.attendance.AttendanceViewModel
import com.aminyaseri21.karshomar.feature.attendance.AttendanceViewModelFactory
import com.aminyaseri21.karshomar.feature.attendance.SalarySettingsViewModel
import com.aminyaseri21.karshomar.feature.attendance.SalarySettingsViewModelFactory
import com.aminyaseri21.karshomar.feature.dashboard.DashboardScreen
import com.aminyaseri21.karshomar.feature.dashboard.FinanceScreen
import com.aminyaseri21.karshomar.feature.dashboard.SalarySettingsScreen
import com.aminyaseri21.karshomar.feature.settings.SettingsScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = DatabaseProvider.getDatabase(this)

        val attendanceFactory = AttendanceViewModelFactory(
            AttendanceRepository(database.attendanceDao())
        )

        val salaryFactory = SalarySettingsViewModelFactory(
            SalarySettingsRepository(database.salarySettingsDao())
        )

        val advanceFactory = AdvanceViewModelFactory(
            AdvanceRepository(database.advanceDao())
        )

        val preferences = getSharedPreferences(
            "karshomar_preferences",
            MODE_PRIVATE
        )

        val appVersion = runCatching {
            packageManager.getPackageInfo(packageName, 0).versionName ?: "1.0.0"
        }.getOrDefault("1.0.0")

        setContent {
            var themeMode by remember {
                mutableStateOf(
                    preferences.getString("theme_mode", "system") ?: "system"
                )
            }

            val dark = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }

            KarshomarAppTheme(darkTheme = dark) {
                androidx.compose.runtime.CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl
                ) {
                    val attendanceVm: AttendanceViewModel =
                        viewModel(factory = attendanceFactory)

                    val salaryVm: SalarySettingsViewModel =
                        viewModel(factory = salaryFactory)

                    val advanceVm: AdvanceViewModel =
                        viewModel(factory = advanceFactory)

                    val records by attendanceVm.records.collectAsState()
                    val settings by salaryVm.settings.collectAsState()
                    val advances by advanceVm.advances.collectAsState()

                    var page by remember { mutableStateOf("home") }

                    when (page) {
                        "settings" -> SettingsScreen(
                            themeMode = themeMode,
                            onThemeModeChange = {
                                themeMode = it
                                preferences.edit()
                                    .putString("theme_mode", it)
                                    .apply()
                            },
                            onSalarySettingsClick = {
                                page = "salarySettings"
                            },
                            onBack = {
                                page = "home"
                            },
                            appVersion = appVersion
                        )

                        "salarySettings" -> SalarySettingsScreen(
                            settings = settings,
                            onSave = salaryVm::saveSettings,
                            onBack = {
                                page = "settings"
                            }
                        )

                        "salary", "summary" -> FinanceScreen(
                            records = records,
                            settings = settings,
                            advances = advances,
                            onAddAdvance = advanceVm::addAdvance,
                            onUpdateAdvance = advanceVm::updateAdvance,
                            onDeleteAdvance = advanceVm::deleteAdvance,
                            onBack = {
                                page = "home"
                            },
                            showSummaryInitially = page == "summary"
                        )

                        else -> DashboardScreen(
                            records = records,
                            onSaveWorkDay = attendanceVm::saveWorkDay,
                            onSaveStatus = attendanceVm::saveStatus,
                            onDeleteRecord = attendanceVm::deleteRecord,
                            onSettingsClick = {
                                page = "settings"
                            },
                            onSalaryClick = {
                                page = "salary"
                            },
                            onSummaryClick = {
                                page = "summary"
                            },
                            onAddAdvance = advanceVm::addAdvance,
                            themeMode = themeMode,
                            onThemeModeChange = {
                                themeMode = it
                                preferences.edit()
                                    .putString("theme_mode", it)
                                    .apply()
                            }
                        )
                    }
                }
            }
        }
    }
}
