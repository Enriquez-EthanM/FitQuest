package com.example.fitquest.helpers

import android.content.Context
import android.icu.text.SimpleDateFormat
import android.os.Parcelable
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.navigation.NavHostController
import com.example.fitquest.dataclass.Exercise
import com.example.fitquest.ui.theme.Gray
import com.example.fitquest.ui.theme.NavBarColor
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.White
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDropdown(selectedCategory: String, onCategorySelected: (String) -> Unit) {
    val categories = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        TextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = { Text("Category") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            colors = TextFieldDefaults.textFieldColors(
                focusedIndicatorColor = White,
                unfocusedIndicatorColor = White,
                focusedLabelColor = White,
                unfocusedLabelColor = White
            )
        )

        ExposedDropdownMenu(
            modifier = Modifier.exposedDropdownSize(matchTextFieldWidth = true),
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 80.dp), //Caveman method for matching dropdown items to the textfield on top
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = category,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    },
                    onClick = {
                        onCategorySelected(category)
                        expanded = false
                    }
                )
            }
        }
    }
}

fun showToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}


@Composable
fun DaySelector(selectedDays: SnapshotStateList<String>, onDaysSelected: (List<String>) -> Unit) {
    val daysOfWeek = listOf(
        "S" to "Sunday",   // First S = Sunday
        "M" to "Monday",
        "T" to "Tuesday",
        "W" to "Wednesday",
        "TH" to "Thursday",
        "F" to "Friday",
        "S" to "Saturday"  // Second S = Saturday
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(daysOfWeek) { (abbreviation, fullDay) ->
            val isSelected = selectedDays.contains(fullDay)

            DayButton(
                abbreviation = abbreviation,
                fullDay = fullDay,
                isSelected = isSelected,
                selectedDays = selectedDays,
                onDaysSelected = onDaysSelected
            )
        }
    }
}

@Composable
fun DayButton(
    abbreviation: String,
    fullDay: String,
    isSelected: Boolean,
    selectedDays: SnapshotStateList<String>,
    onDaysSelected: (List<String>) -> Unit
) {
    Button(
        onClick = {
            if (isSelected) selectedDays.remove(fullDay) else selectedDays.add(fullDay)
            onDaysSelected(selectedDays)
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) SecondaryColor else Gray,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(50),
        modifier = Modifier
            .height(50.dp)
            .padding(horizontal = 4.dp)
    ) {
        Text(
            text = abbreviation,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
        )
    }
}

@Composable
fun ExerciseTable(exerciseList: List<Exercise>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        val nameWeight = 0.50f
        val setsWeight = 0.15f
        val repsWeight = 0.15f
        val weightWeight = 0.20f
        Column(modifier = Modifier.padding(12.dp)) {
            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Name", modifier = Modifier.weight(nameWeight), fontWeight = FontWeight.SemiBold, color = TertiaryColor)
                Text("Sets", modifier = Modifier.weight(setsWeight), fontWeight = FontWeight.SemiBold, color = TertiaryColor)
                Text("Reps", modifier = Modifier.weight(repsWeight), fontWeight = FontWeight.SemiBold, color = TertiaryColor)
                Text("Weight", modifier = Modifier.weight(weightWeight), fontWeight = FontWeight.SemiBold, color = TertiaryColor)
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Table Content
            exerciseList.forEachIndexed { index, exercise ->
                val backgroundColor = if (index % 2 == 0) Color(0xFFF9F9F9) else Color(0xFFFFFFFF)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(backgroundColor)
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(exercise.name, modifier = Modifier.weight(nameWeight), color = TertiaryColor)
                    Text(exercise.sets.toString(), modifier = Modifier.weight(setsWeight), textAlign = TextAlign.Center, color = TertiaryColor)
                    Text(exercise.reps.toString(), modifier = Modifier.weight(repsWeight), textAlign = TextAlign.Center, color = TertiaryColor)
                    Text("${exercise.weight}", modifier = Modifier.weight(weightWeight), textAlign = TextAlign.Center, color = TertiaryColor, fontSize = 14.sp)
                }
            }

            if (exerciseList.isEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "No exercises added yet.",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = Color.Gray
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String = "",
    selectedDate: String,
    onDateSelected: (Long) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    OutlinedTextField(
        value = selectedDate,
        onValueChange = {},
        label = { Text(label) },
        readOnly = true,
        trailingIcon = {
            IconButton(onClick = { showDatePicker = !showDatePicker },)
            {
                Icon(Icons.Default.DateRange, contentDescription = "Select date")
            }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = TextFieldDefaults.outlinedTextFieldColors(
            focusedBorderColor = SecondaryColor,
            unfocusedBorderColor = SecondaryColor,
            focusedLabelColor = TertiaryColor,
            unfocusedLabelColor = TertiaryColor
        )
    )

    if (showDatePicker) {
        Popup(
            alignment = Alignment.Center,
            onDismissRequest = { showDatePicker = false }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .shadow(4.dp, RoundedCornerShape(8.dp))
                    .background(PrimaryColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DatePicker(
                        state = datePickerState,
                        showModeToggle = false
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            showDatePicker = false
                            datePickerState.selectedDateMillis?.let { onDateSelected(it) }
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("OK")
                    }
                }
            }
        }
    }
}

fun convertMillisToDate(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return formatter.format(Date(millis))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerModal(
    onDateSelected: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                onDateSelected(datePickerState.selectedDateMillis)
                onDismiss()
            }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
fun PortalTile(
    icon: ImageVector,
    title: String,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .padding(6.dp)
            //.aspectRatio(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    maxLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        keyboardOptions = keyboardOptions, // Uses default if not provided
        colors = TextFieldDefaults.outlinedTextFieldColors(
            focusedTextColor = if (value.isNotEmpty()) SecondaryColor else White,
            unfocusedTextColor = if (value.isNotEmpty()) SecondaryColor else Gray,
            focusedBorderColor = SecondaryColor,
            unfocusedBorderColor = SecondaryColor,
            focusedLabelColor = SecondaryColor,
            unfocusedLabelColor = SecondaryColor
        ),
        maxLines = maxLines,
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomSearchOTF(
    value: String,
    onValueChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onClearClick: () -> Unit,
    label: String = "Search",
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    maxLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        keyboardOptions = keyboardOptions,
        trailingIcon = {
            Row {
                if (value.isNotEmpty()) {
                    IconButton(onClick = onClearClick) {
                        Icon(Icons.Default.Close, contentDescription = "Clear Search")
                    }
                }
                IconButton(onClick = onSearchClick) {
                    Icon(Icons.Default.Search, contentDescription = "Search Icon")
                }
            }
        },
        colors = TextFieldDefaults.outlinedTextFieldColors(
            focusedBorderColor = SecondaryColor,
            unfocusedBorderColor = SecondaryColor,
            focusedLabelColor = TertiaryColor,
            unfocusedLabelColor = TertiaryColor
        ),
        maxLines = maxLines,
        singleLine = true
    )
}


@Composable
fun <T : Parcelable> DetailScreenHandler(
    navController: NavHostController,
    key: String,
    onDataAvailable: @Composable (State<T?>) -> Unit
) {
    // Access data from SavedStateHandle
    val data = navController.previousBackStackEntry?.savedStateHandle?.get<T>(key)

    // Show data when available
    onDataAvailable((data ?: remember { mutableStateOf(null) }) as State<T?>)
}
