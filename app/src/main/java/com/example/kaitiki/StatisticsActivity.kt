package com.example.kaitiki

import androidx.compose.foundation.background
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.firestore.FirebaseFirestore
import com.example.kaitiki.models.Dish
import kotlin.math.roundToInt

class StatisticsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StatisticsScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen() {
    var dishes by remember { mutableStateOf<List<Dish>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current

    // Загрузка данных
    LaunchedEffect(Unit) {
        loadDishesForStatistics { loadedDishes ->
            dishes = loadedDishes
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Статистика голосов") },
                navigationIcon = {
                    IconButton(onClick = {
                        // Закрываем Activity
                        (context as? ComponentActivity)?.finish()
                    }) {
                        Icon(Icons.Default.ArrowBack, "Назад")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (dishes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Нет данных для статистики")
            }
        } else {
            StatisticsContent(dishes = dishes, modifier = Modifier.padding(padding))
        }
    }
}

@Composable
fun StatisticsContent(dishes: List<Dish>, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            OverallStatisticsCard(dishes = dishes)
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            TopDishesCard(dishes = dishes)
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            CategoryStatisticsCard(dishes = dishes)
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            VotesDistributionCard(dishes = dishes)
        }
    }
}

@Composable
fun OverallStatisticsCard(dishes: List<Dish>) {
    val totalVotes = dishes.sumOf { it.votes }
    val averageVotes = if (dishes.isNotEmpty()) totalVotes.toDouble() / dishes.size else 0.0
    val mostPopular = dishes.maxByOrNull { it.votes }
    val totalPrice = dishes.sumOf { it.price }
    val averagePrice = if (dishes.isNotEmpty()) totalPrice / dishes.size else 0.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Общая статистика",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            StatRow("Всего блюд", dishes.size.toString())
            StatRow("Всего голосов", totalVotes.toString())
            StatRow("Среднее голосов", "%.1f".format(averageVotes))
            StatRow("Средняя цена", "%.0f ₽".format(averagePrice))

            if (mostPopular != null) {
                Spacer(modifier = Modifier.height(8.dp))
                StatRow("Самое популярное", "${mostPopular.name} (${mostPopular.votes} голосов)")
            }
        }
    }
}

@Composable
fun TopDishesCard(dishes: List<Dish>) {
    val topDishes = dishes.sortedByDescending { it.votes }.take(5)
    val totalVotes = dishes.sumOf { it.votes }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Топ 5 блюд",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            topDishes.forEachIndexed { index, dish ->
                TopDishRow(
                    position = index + 1,
                    dish = dish,
                    totalVotes = totalVotes
                )
                if (index < topDishes.size - 1) {
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }
    }
}

@Composable
fun CategoryStatisticsCard(dishes: List<Dish>) {
    val categories = dishes.groupBy { it.category }
    val totalVotes = dishes.sumOf { it.votes }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Статистика по категориям",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            categories.forEach { (category, categoryDishes) ->
                val categoryVotes = categoryDishes.sumOf { it.votes }
                val percentage = if (totalVotes > 0) (categoryVotes.toDouble() / totalVotes * 100).roundToInt() else 0

                CategoryRow(
                    category = category,
                    dishCount = categoryDishes.size,
                    votes = categoryVotes,
                    percentage = percentage
                )

                if (category != categories.keys.last()) {
                    Divider(modifier = Modifier.padding(vertical = 6.dp))
                }
            }
        }
    }
}

@Composable
fun VotesDistributionCard(dishes: List<Dish>) {
    val voteRanges = listOf(
        "0 голосов" to dishes.count { it.votes == 0 },
        "1-5 голосов" to dishes.count { it.votes in 1..5 },
        "6-10 голосов" to dishes.count { it.votes in 6..10 },
        "11-20 голосов" to dishes.count { it.votes in 11..20 },
        "20+ голосов" to dishes.count { it.votes > 20 }
    )

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Распределение голосов",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            voteRanges.forEach { (range, count) ->
                VoteRangeRow(range = range, count = count, total = dishes.size)

                if (range != voteRanges.last().first) {
                    Divider(modifier = Modifier.padding(vertical = 6.dp))
                }
            }
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
fun TopDishRow(position: Int, dish: Dish, totalVotes: Int) {
    val percentage = if (totalVotes > 0) (dish.votes.toDouble() / totalVotes * 100).roundToInt() else 0

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Позиция с цветом
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(
                    color = when (position) {
                        1 -> Color(0xFFFFD700) // Золотой
                        2 -> Color(0xFFC0C0C0) // Серебряный
                        3 -> Color(0xFFCD7F32) // Бронзовый
                        else -> MaterialTheme.colorScheme.primaryContainer
                    },
                    shape = RoundedCornerShape(8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                position.toString(),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = when (position) {
                    1, 2, 3 -> Color.Black
                    else -> MaterialTheme.colorScheme.onPrimaryContainer
                }
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(dish.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text("${dish.price.toInt()} ₽ • ${dish.category}", style = MaterialTheme.typography.bodySmall)
        }

        Column(horizontalAlignment = Alignment.End) {
            Text("${dish.votes} голосов", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text("$percentage%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun CategoryRow(category: String, dishCount: Int, votes: Int, percentage: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(category, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text("$dishCount блюд", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Column(horizontalAlignment = Alignment.End) {
            Text("$votes голосов", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text("$percentage%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun VoteRangeRow(range: String, count: Int, total: Int) {
    val percentage = if (total > 0) (count.toDouble() / total * 100).roundToInt() else 0

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(range, style = MaterialTheme.typography.bodyMedium)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("$count блюд", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.width(8.dp))
            Text("$percentage%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// Функция загрузки данных для статистики
fun loadDishesForStatistics(callback: (List<Dish>) -> Unit) {
    val db = FirebaseFirestore.getInstance()
    db.collection("dishes")
        .get()
        .addOnSuccessListener { result ->
            val dishes = result.map { document ->
                Dish(
                    id = document.id,
                    name = document.getString("name") ?: "",
                    price = document.getDouble("price") ?: 0.0,
                    category = document.getString("category") ?: "",
                    imageUrl = document.getString("imageUrl") ?: "",
                    votes = (document.getLong("votes") ?: 0).toInt(),
                    description = document.getString("description") ?: ""
                )
            }
            callback(dishes)
        }
        .addOnFailureListener {
            callback(emptyList())
        }
}