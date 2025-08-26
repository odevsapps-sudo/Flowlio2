package com.odevs.flowlio.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val text: String,
    val emoji: String,
    val attachmentUri: String?,
    val date: String,
    val status: String,
    val time: String  // új mező!
)

