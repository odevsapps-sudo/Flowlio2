package com.odevs.flowlio.data.model

import androidx.compose.ui.graphics.Color
import com.odevs.flowlio.ui.theme.*

enum class TaskStatus(val color: Color) {
    TODO(WarmSandyBeige),
    IN_PROGRESS(OceanDeepBlue),
    DONE(Color(0xFF81C784)), // zöld árnyalat
    ACTIVE(Color(0xFFFFA726)) // narancs árnyalat, vagy amit szeretnél
}
