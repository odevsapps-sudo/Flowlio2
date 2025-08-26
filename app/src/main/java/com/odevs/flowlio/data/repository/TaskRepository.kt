package com.odevs.flowlio.data.repository

import com.odevs.flowlio.data.dao.TaskDao
import com.odevs.flowlio.data.entity.TaskEntity

class TaskRepository(private val dao: TaskDao) {

    suspend fun getTasksForDate(date: String): List<TaskEntity> {
        return dao.getTasksByDate(date)
    }

    suspend fun addTask(task: TaskEntity) {
        dao.insertTask(task)
    }

    suspend fun deleteTask(task: TaskEntity) {
        dao.deleteTask(task)
    }
}
