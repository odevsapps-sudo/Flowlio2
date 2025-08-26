package com.odevs.flowlio.data.mapper


import com.odevs.flowlio.R
import com.odevs.flowlio.data.entity.TaskEntity
import com.odevs.flowlio.data.model.CalendarTask
import com.odevs.flowlio.data.model.TaskStatus

fun TaskEntity.toCalendarTask(): CalendarTask {
    return CalendarTask(
        id = id,
        hour = hour,
        text = text,
        emoji = emoji,
        attachmentUri = attachmentUri,
        date = date,
        status = TaskStatus.valueOf(status),
        title = text, // vagy akár "" ha nincs külön címed
        description = null,
        link = null,
        iconRes = R.drawable.work,
        time = String()
    )
}


fun CalendarTask.toEntity(): TaskEntity {
    return TaskEntity(
        id = id,
        hour = hour,
        text = text,
        emoji = emoji ?: "",
        attachmentUri = attachmentUri ?: "",
        date = date,
        status = status.name,
        time = time ?: "00:00" // hibamentes, ha `time` nullable
    )
}


