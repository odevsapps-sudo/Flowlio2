package com.odevs.flowlio.ui.state

import com.odevs.flowlio.data.entity.TaskEntity

data class TaskUiState(
    val tasks: Map<Int, List<TaskEntity>> = emptyMap() // kulcs: óra (7–21)
)
