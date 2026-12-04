package com.example.fitquest.module5.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitquest.module6and7.dataclass.Exercise
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.jakartaFont

@Composable
fun PremadeExerciseCard(exercise: Exercise) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                exercise.name,
                fontFamily = jakartaFont,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TertiaryColor
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                "${exercise.weight}kg - ${exercise.sets} sets × ${exercise.reps} reps",
                fontFamily = jakartaFont,
                fontSize = 13.sp,
                color = TextSecondary
            )
        }
    }
}
