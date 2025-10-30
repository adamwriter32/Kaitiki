package com.example.kaitiki

import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.firestore.FirebaseFirestore
import com.example.kaitiki.models.Dish

class AdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AdminPanel()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanel() {
    var dishes by remember { mutableStateOf<List<Dish>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    val context = LocalContext.current

    // Загрузка блюд при запуске
    LaunchedEffect(Unit) {
        loadDishesFromFirestore { loadedDishes ->
            dishes = loadedDishes
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🍽️ Админ-панель") },
                actions = {
                    // Кнопка статистики
                    IconButton(onClick = {
                        context.startActivity(Intent(context, StatisticsActivity::class.java))
                    }) {
                        Icon(Icons.Default.Search, "Статистика")
                    }

                    // Кнопка добавления блюда
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, "Добавить блюдо")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, "Добавить блюдо")
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(modifier = Modifier.padding(padding)) {
                // Статистика
                AdminStatsCard(dishes = dishes)

                // Список блюд
                LazyColumn(modifier = Modifier.padding(16.dp)) {
                    items(dishes) { dish ->
                        AdminDishItem(
                            dish = dish,
                            onEdit = { /* TODO: Редактирование */ },
                            onDelete = {
                                deleteDish(dish.id)
                                // Обновляем список после удаления
                                loadDishesFromFirestore { loadedDishes ->
                                    dishes = loadedDishes
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Диалог добавления блюда
    if (showAddDialog) {
        AddDishDialog(
            onDismiss = { showAddDialog = false },
            onAddDish = { newDish ->
                addDishToFirestore(newDish)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AdminStatsCard(dishes: List<Dish>) {
    val totalVotes = dishes.sumOf { it.votes }
    val mostPopular = dishes.maxByOrNull { it.votes }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Статистика", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Всего блюд: ${dishes.size}")
            Text("Всего голосов: $totalVotes")
            if (mostPopular != null) {
                Text("Самое популярное: ${mostPopular.name} (${mostPopular.votes} голосов)")
            }
        }
    }
}

@Composable
fun AdminDishItem(dish: Dish, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(dish.name, style = MaterialTheme.typography.bodyLarge)
                Text("${dish.price.toInt()} ₽ • ${dish.category}", style = MaterialTheme.typography.bodyMedium)
                Text("Голосов: ${dish.votes}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                if (dish.description.isNotEmpty()) {
                    Text(dish.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Кнопки управления
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, "Редактировать")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Удалить", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun AddDishDialog(onDismiss: () -> Unit, onAddDish: (Dish) -> Unit) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Супы") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить блюдо") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название блюда") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Цена") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.height(8.dp))
                // TODO: Добавить выбор категории
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Категория") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newDish = Dish(
                        name = name,
                        price = price.toDoubleOrNull() ?: 0.0,
                        category = category,
                        description = description,
                        votes = 0
                    )
                    onAddDish(newDish)
                },
                enabled = name.isNotBlank() && price.toDoubleOrNull() != null
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

// Функции работы с Firebase
fun loadDishesFromFirestore(callback: (List<Dish>) -> Unit) {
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

fun addDishToFirestore(dish: Dish) {
    val db = FirebaseFirestore.getInstance()
    val dishData = hashMapOf(
        "name" to dish.name,
        "price" to dish.price,
        "category" to dish.category,
        "imageUrl" to dish.imageUrl,
        "votes" to dish.votes,
        "description" to dish.description
    )

    db.collection("dishes")
        .add(dishData)
        .addOnSuccessListener {
            // Блюдо успешно добавлено
        }
        .addOnFailureListener {
            // Ошибка добавления
        }
}

fun deleteDish(dishId: String) {
    val db = FirebaseFirestore.getInstance()
    db.collection("dishes")
        .document(dishId)
        .delete()
        .addOnSuccessListener {
            // Блюдо удалено
        }
        .addOnFailureListener {
            // Ошибка удаления
        }
}