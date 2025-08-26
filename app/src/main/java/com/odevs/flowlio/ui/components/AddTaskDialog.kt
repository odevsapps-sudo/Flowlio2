package com.odevs.flowlio.ui.components

import android.app.TimePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.odevs.flowlio.R
import com.odevs.flowlio.data.model.CalendarTask
import com.odevs.flowlio.data.model.TaskStatus
import com.odevs.flowlio.ui.theme.Crema
import java.time.LocalDate
import java.util.*

@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onSave: (CalendarTask) -> Unit,
    existingTask: CalendarTask? = null,
    selectedDate: LocalDate
) {
    val context = LocalContext.current

    var title by remember(existingTask) { mutableStateOf(existingTask?.title ?: "") }
    var description by remember(existingTask) { mutableStateOf(existingTask?.description ?: "") }
    var link by remember(existingTask) { mutableStateOf(existingTask?.link ?: "") }
    var selectedTime by remember(existingTask) { mutableStateOf(existingTask?.time ?: "12:00") }
    var selectedIcon by remember(existingTask) { mutableStateOf(existingTask?.iconRes ?: R.drawable.work) }
    var attachmentUri by remember(existingTask) { mutableStateOf(existingTask?.attachmentUri) }
    val hourInt = selectedTime.substringBefore(":").toIntOrNull() ?: 0

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { attachmentUri = it.toString() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    CalendarTask(
                        hour = hourInt,
                        text = title,
                        emoji = "🙂",
                        attachmentUri = attachmentUri,
                        date = selectedDate.toString(), // 🔁 dinamikusan beállított dátum
                        status = TaskStatus.TODO,
                        title = title,
                        description = description.ifEmpty { null },
                        link = link.ifEmpty { null },
                        iconRes = selectedIcon,
                        time = selectedTime
                    )
                )
                onDismiss()
            }) {
                Text("Mentés", color = Color.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Mégse", color = Color.DarkGray)
            }
        },
        title = { Text(if (existingTask == null) "Új teendő hozzáadása" else "Teendő szerkesztése", color = Color.Black) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {

                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Gray,
                    focusedLabelColor = Color.Black,
                    unfocusedLabelColor = Color.DarkGray,
                    cursorColor = Color.Black,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Cím") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Leírás") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = link,
                    onValueChange = { link = it },
                    label = { Text("Link") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Időpont: $selectedTime", color = Color.Black, fontSize = 14.sp)
                Button(
                    onClick = {
                        val calendar = Calendar.getInstance()
                        val hour = calendar.get(Calendar.HOUR_OF_DAY)
                        val minute = calendar.get(Calendar.MINUTE)

                        TimePickerDialog(
                            context,
                            { _, selectedHour: Int, selectedMinute: Int ->
                                selectedTime = String.format("%02d:%02d", selectedHour, selectedMinute)
                            },
                            hour,
                            minute,
                            true
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF806134))
                ) {
                    Text("Idő kiválasztása", color = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Ikon kiválasztása:", color = Color.Black)
                LazyRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(
                        listOf(
                            R.drawable.work,
                            R.drawable.coffee,
                            R.drawable.read,
                            R.drawable.sun,
                            R.drawable.meal,
                            R.drawable.bicycle,
                            R.drawable.clock,
                            R.drawable.joga,
                            R.drawable.kids,
                            R.drawable.leasure,
                            R.drawable.shower,
                            R.drawable.friends,
                            R.drawable.sleep
                        )
                    ) { icon ->
                        Image(
                            painter = painterResource(id = icon),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(40.dp)
                                .clickable { selectedIcon = icon }
                                .background(
                                    if (selectedIcon == icon) Color.Gray else Color.Transparent,
                                    shape = RoundedCornerShape(6.dp)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Csatolmány kiválasztása:", color = Color.Black)
                Button(
                    onClick = {
                        launcher.launch("*/*")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF806134))
                ) {
                    Text("Fájl kiválasztása", color = Color.White)
                }

                attachmentUri?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Kiválasztva: ${Uri.parse(it).lastPathSegment}", fontSize = 12.sp, color = Color.DarkGray)
                }
            }
        },
        containerColor = Crema,
        shape = RoundedCornerShape(16.dp)
    )
}
