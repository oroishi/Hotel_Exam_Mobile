package com.example.hotel_exam.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hotel_exam.ui.viewmodel.TripsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(viewModel: TripsViewModel) {
    val trips by viewModel.trips.collectAsState()
    val settings by viewModel.settings.collectAsState()

    val totalTrips = trips.size
    val totalExpenses = trips.sumOf { it.totalExpenses }
    val totalNights = trips.sumOf { nightsBetween(it.startDate, it.endDate) }
    val uniqueHotels = trips.map { it.hotelName.trim().lowercase() }
        .filter { it.isNotEmpty() }.distinct().size
    val avgPerTrip = if (totalTrips > 0) totalExpenses / totalTrips else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Статистика", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        if (trips.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Outlined.BarChart,
                    contentDescription = null,
                    modifier = Modifier.padding(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Пока нет данных для статистики",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    "Добавьте поездки, чтобы увидеть сводку",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Scaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                icon = Icons.Default.Luggage,
                label = "Всего поездок",
                value = "$totalTrips",
                color = MaterialTheme.colorScheme.primary
            )
            StatCard(
                icon = Icons.Default.CalendarMonth,
                label = "Ночей в отелях",
                value = "$totalNights",
                color = MaterialTheme.colorScheme.tertiary
            )
            StatCard(
                icon = Icons.Default.Hotel,
                label = "Уникальных отелей",
                value = "$uniqueHotels",
                color = MaterialTheme.colorScheme.secondary
            )
            StatCard(
                icon = Icons.Default.AttachMoney,
                label = "Общие расходы",
                value = "${"%.2f".format(totalExpenses)} ${settings.currency}",
                color = MaterialTheme.colorScheme.primary
            )
            StatCard(
                icon = Icons.Default.AttachMoney,
                label = "Средние расходы за поездку",
                value = "${"%.2f".format(avgPerTrip)} ${settings.currency}",
                color = MaterialTheme.colorScheme.tertiary
            )

            Spacer(Modifier.height(8.dp))
            Text(
                "Топ поездок по расходам",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            val top = trips.sortedByDescending { it.totalExpenses }.take(5)
            top.forEach { t ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                t.title.ifBlank { "Без названия" },
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                t.hotelName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${"%.2f".format(t.totalExpenses)} ${settings.currency}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.padding(end = 16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
        }
    }
}

private fun nightsBetween(start: String, end: String): Long {
    if (start.isBlank() || end.isBlank()) return 0
    return try {
        val s = java.time.LocalDate.parse(start)
        val e = java.time.LocalDate.parse(end)
        val days = java.time.temporal.ChronoUnit.DAYS.between(s, e)
        if (days < 0) 0 else days
    } catch (_: Exception) {
        0
    }
}
