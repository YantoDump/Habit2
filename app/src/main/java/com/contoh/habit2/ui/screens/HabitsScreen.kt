package com.contoh.habit2.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.contoh.habit2.data.model.Habit
import com.contoh.habit2.ui.theme.PrimaryGreen
import com.contoh.habit2.ui.theme.StreakOrange
import com.contoh.habit2.ui.theme.StreakText
import com.contoh.habit2.utils.Resource
import com.contoh.habit2.viewmodel.HabitViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    userId: String,
    viewModel: HabitViewModel,
    onNavigateToCreate: () -> Unit
) {
    val habitsState by viewModel.habitsState.collectAsState()

    LaunchedEffect(userId) {
        viewModel.getMyHabits(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("My Habits", fontWeight = FontWeight.Bold)
                        if (habitsState is Resource.Success) {
                            val habits = (habitsState as Resource.Success).data ?: emptyList()
                            val completed = 0 // Placeholder logic for today's completion
                            Text("${completed} of ${habits.size} completed today", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCreate,
                containerColor = PrimaryGreen,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Habit")
            }
        },
        containerColor = Color.White
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (habitsState) {
                is Resource.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is Resource.Success -> {
                    val habits = habitsState.data ?: emptyList()
                    if (habits.isEmpty()) {
                        EmptyState("No habits yet. Start by creating one!")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(habits) { habit ->
                                HabitItem(
                                    habit = habit,
                                    onComplete = { viewModel.completeHabit(userId, habit) }
                                )
                            }
                        }
                    }
                }
                is Resource.Error -> {
                    Text(
                        text = habitsState.message ?: "Error",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.Red
                    )
                }
            }
        }
    }
}

@Composable
fun HabitItem(habit: Habit, onComplete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Status Checkbox Icon
        // In a real app, we'd check if it's completed today via habit_logs
        val isCompletedToday = false 
        
        IconButton(onClick = onComplete) {
            Icon(
                imageVector = if (isCompletedToday) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = "Complete",
                tint = if (isCompletedToday) PrimaryGreen else Color.LightGray,
                modifier = Modifier.size(32.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(habit.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(habit.category, fontSize = 14.sp, color = Color.Gray)
        }
        
        // Streak Badge
        Surface(
            color = StreakOrange,
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Whatshot,
                    contentDescription = "Streak",
                    tint = Color(0xFFF97316), // Orange
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${habit.streakCount}",
                    color = StreakText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
