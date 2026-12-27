
package com.aminyaseri21.karshomar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aminyaseri21.karshomar.core.data.AttendanceRepository
import com.aminyaseri21.karshomar.core.database.DatabaseProvider
import com.aminyaseri21.karshomar.feature.attendance.AttendanceViewModel
import com.aminyaseri21.karshomar.feature.attendance.AttendanceViewModelFactory
import com.aminyaseri21.karshomar.feature.dashboard.DashboardScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = DatabaseProvider.getDatabase(this)
        val repository = AttendanceRepository(database.attendanceDao())
        val factory = AttendanceViewModelFactory(repository)

        setContent {
            val attendanceViewModel: AttendanceViewModel = viewModel(
                factory = factory
            )

            val records by attendanceViewModel.records.collectAsState()

            DashboardScreen(
                records = records,
                onSaveWorkDay = { date, minutes ->
                    attendanceViewModel.saveWorkDay(date, minutes)
                },
                onSaveStatus = { date, status ->
                    attendanceViewModel.saveStatus(date, status)
                }
            )
        }
    }
}
