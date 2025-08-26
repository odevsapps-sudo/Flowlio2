package com.odevs.flowlio.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.odevs.flowlio.ui.components.AddTaskDialog
import com.odevs.flowlio.ui.viewmodel.CalendarViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import androidx.compose.runtime.getValue
import com.odevs.flowlio.data.model.CalendarTask



@Composable
fun CalendarScreen() {
    val showDialog = remember { mutableStateOf(false) }
    val selectedTaskIndex = remember { mutableStateOf(-1) }
    val showImageDialog = remember { mutableStateOf<Uri?>(null) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val selectedDate = rememberSaveable { mutableStateOf(LocalDate.now()) }
    val calendarViewModel: CalendarViewModel = viewModel()
    val tasks = calendarViewModel.tasks

    LaunchedEffect(true) {
        calendarViewModel.loadTasksForDate(LocalDate.now())
    }

    val sortedTasks = tasks.sortedWith(
        compareBy { task ->
            if (task.time.isNullOrBlank()) LocalTime.MIDNIGHT else LocalTime.parse(task.time)
        }
    )

    Box(Modifier.fillMaxSize()) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedDate.value = selectedDate.value.minusDays(1) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Előző nap")
                }

                Text(
                    text = selectedDate.value.toString(),
                    style = MaterialTheme.typography.titleMedium
                )

                IconButton(onClick = { selectedDate.value = selectedDate.value.plusDays(1) }) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Következő nap")
                }
            }

            LazyColumn(modifier = Modifier.padding(horizontal = 16.dp)) {
                val groupedTasks = sortedTasks.groupBy {
                    try {
                        LocalTime.parse(it.time, timeFormatter).hour
                    } catch (e: Exception) {
                        null
                    }
                }

                if (sortedTasks.isEmpty()) {
                    item {
                        Text(
                            "Nincs feladat erre a napra.",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }

                groupedTasks.forEach { (hour, tasksAtHour) ->
                    val hourLabel = String.format("%02d:00", hour ?: 0)

                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(60.dp)
                                    .heightIn(min = 60.dp)
                                    .background(Color(0xFF806134), shape = RoundedCornerShape(12.dp))
                                    .padding(vertical = 12.dp)
                                    .align(Alignment.CenterVertically),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = hourLabel,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.DarkGray
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                tasksAtHour.forEach { task ->
                                    TaskCard(
                                        task = task,
                                        onEdit = {
                                            selectedTaskIndex.value = tasks.indexOf(task)
                                            showDialog.value = true
                                        },
                                        onDelete = {
                                            calendarViewModel.deleteTask(task)
                                        },
                                        onAttachmentClick = {
                                            val uri = task.attachmentUri
                                            if (!uri.isNullOrBlank()) {
                                                // Ez garantáltan a Composable szálon történik
                                                showImageDialog.value = Uri.parse(uri)
                                            }
                                        }
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                selectedTaskIndex.value = -1
                showDialog.value = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = Color(0xFF806134)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add")
        }

        if (showDialog.value) {
            AddTaskDialog(
                existingTask = tasks.getOrNull(selectedTaskIndex.value),
                onDismiss = { showDialog.value = false },
                onSave = { task ->
                    calendarViewModel.saveTask(task)
                    showDialog.value = false
                },
                selectedDate = selectedDate.value // 💡 új paraméter
            )
        }

        showImageDialog.value?.let { uri ->
            AlertDialog(
                onDismissRequest = { showImageDialog.value = null },
                confirmButton = {
                    TextButton(onClick = { showImageDialog.value = null }) {
                        Text("Bezár")
                    }
                },
                title = { Text("Csatolmány megtekintése") },
                text = {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(uri)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    )
                }
            )
        }
    }
}

@Composable
fun TaskCard(
    task: CalendarTask,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    onAttachmentClick: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAE7C9)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(Modifier.fillMaxWidth()) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Törlés",
                    tint = Color.Red
                )
            }

            Row(modifier = Modifier.padding(16.dp)) {
                Image(
                    painter = painterResource(id = task.iconRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.CenterVertically)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        task.time,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        task.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                    task.description?.let {
                        Text(it, fontSize = 14.sp, color = Color.Black)
                    }
                    task.link?.let {
                        Text(it, fontSize = 12.sp, color = Color.Black)
                    }

                    task.attachmentUri?.takeIf { it.isNotBlank() }?.let { uriString ->
                        val parsedUri = try {
                            Uri.parse(uriString)
                        } catch (e: Exception) {
                            null
                        }

                        parsedUri?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(it)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Csatolmány",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(80.dp)
                                    .clickable { onAttachmentClick(uriString) }
                            )
                        }
                    }
                }
            }
        }
    }
}