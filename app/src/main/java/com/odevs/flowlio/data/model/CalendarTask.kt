package com.odevs.flowlio.data.model

import java.time.LocalDate

data class CalendarTask(
    val id: Int = 0,
    val hour: Int,
    val text: String,
    val emoji: String,
    val attachmentUri: String?,
    val date: String,
    val status: TaskStatus,
    val title: String,
    val description: String? = null,
    val link: String? = null,
    val iconRes: Int,
    val time: String
)
