package com.odevs.flowlio.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.odevs.flowlio.R
import com.odevs.flowlio.data.database.AppDatabase
import com.odevs.flowlio.data.database.MIGRATION_1_2
import com.odevs.flowlio.data.entity.TaskEntity
import com.odevs.flowlio.data.model.CalendarTask
import com.odevs.flowlio.data.model.TaskStatus
import com.odevs.flowlio.data.repository.TaskRepository
import kotlinx.coroutines.launch
import java.time.LocalDate

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application.applicationContext,
        AppDatabase::class.java,
        "app_database"
    )
        .addMigrations(MIGRATION_1_2)
        .build()

    private val dao = db.taskDao()
    private val repository = TaskRepository(dao)

    private val _tasks = mutableStateListOf<CalendarTask>()
    val tasks: SnapshotStateList<CalendarTask> = _tasks

    fun loadTasksForDate(date: LocalDate) {
        viewModelScope.launch {
            _tasks.clear()
            _tasks.addAll(
                repository.getTasksForDate(date.toString()).map {
                    CalendarTask(
                        id = it.id,
                        hour = it.hour,
                        text = it.text,
                        emoji = it.emoji,
                        attachmentUri = it.attachmentUri,
                        date = it.date,
                        status = TaskStatus.valueOf(it.status),
                        title = it.text,
                        description = null,
                        link = null,
                        iconRes = R.drawable.clock, // vagy később logikusan választható
                        time = it.time
                    )
                }
            )
        }
    }

    fun saveTask(task: CalendarTask) {
        viewModelScope.launch {
            val entity = TaskEntity(
                id = task.id,
                hour = task.time.substringBefore(":").toIntOrNull() ?: 0,
                text = task.text,
                emoji = task.emoji,
                attachmentUri = task.attachmentUri,
                date = task.date,
                status = task.status.name,
                time = task.time
            )
            repository.addTask(entity)
            loadTasksForDate(LocalDate.parse(task.date))
        }
    }

    fun deleteTask(task: CalendarTask) {
        viewModelScope.launch {
            repository.deleteTask(
                TaskEntity(
                    id = task.id,
                    hour = task.hour,
                    text = task.text,
                    emoji = task.emoji,
                    attachmentUri = task.attachmentUri,
                    date = task.date,
                    status = task.status.name,
                    time = task.time
                )
            )
            loadTasksForDate(LocalDate.parse(task.date))
        }
    }
}
