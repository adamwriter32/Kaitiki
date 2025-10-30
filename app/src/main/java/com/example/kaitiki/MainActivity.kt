    package com.example.kaitiki

    import android.content.Intent
    import androidx.compose.ui.platform.LocalContext
    import android.content.Context
    import android.os.Bundle
    import androidx.activity.ComponentActivity
    import androidx.activity.compose.setContent
    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.text.KeyboardOptions
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.*
    import androidx.compose.material.icons.outlined.FavoriteBorder
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.text.input.KeyboardType
    import androidx.compose.ui.text.input.PasswordVisualTransformation
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.unit.dp
    import com.google.firebase.FirebaseApp
    import com.google.firebase.firestore.FirebaseFirestore
    import com.google.firebase.auth.FirebaseAuth
    import com.google.firebase.auth.ktx.auth
    import com.google.firebase.ktx.Firebase

    data class Dish(
        val id: String = "",
        val name: String = "",
        val price: Double = 0.0,
        val category: String = "",
        val imageUrl: String = "",
        val votes: Int = 0,
        val description: String = ""
    )

    data class UserProfile(
        val userId: String = "",
        val email: String = "",
        val username: String = "",
        val createdAt: Long = 0
    )

    class MainActivity : ComponentActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            FirebaseApp.initializeApp(this)
            setContent {
                KaitikiApp()
            }
        }
    }

    @Composable
    fun KaitikiApp() {
        var connectionStatus by remember { mutableStateOf("Проверяем подключение...") }
        var isConnected by remember { mutableStateOf(false) }
        var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
        var isLoading by remember { mutableStateOf(true) }

        LaunchedEffect(Unit) {
            checkFirebaseConnection { status, connected ->
                connectionStatus = status
                isConnected = connected
                isLoading = false
            }
        }

        MaterialTheme {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                if (isLoading) {
                    LoadingScreen(connectionStatus)
                } else if (currentUser == null) {
                    AuthScreen(
                        onAuthSuccess = { user ->
                            currentUser = user
                        }
                    )
                } else {
                    MainAppScreen(
                        currentUser = currentUser!!,
                        onLogout = {
                            Firebase.auth.signOut()
                            currentUser = null
                        }
                    )
                }
            }
        }
    }

    @Composable
    fun AuthScreen(onAuthSuccess: (com.google.firebase.auth.FirebaseUser) -> Unit) {
        var login by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        var isLoading by remember { mutableStateOf(false) }
        var errorMessage by remember { mutableStateOf("") }
        var isLoginMode by remember { mutableStateOf(true) }
        var useEmailLogin by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Заголовок
            Text(
                text = "🍽️",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Каитики",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = if (isLoginMode) "Войдите в аккаунт" else "Создайте аккаунт",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Переключение между логином и email для входа
            if (isLoginMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    FilterChip(
                        selected = !useEmailLogin,
                        onClick = { useEmailLogin = false },
                        label = { Text("По логину") }
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    FilterChip(
                        selected = useEmailLogin,
                        onClick = { useEmailLogin = true },
                        label = { Text("По email") }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Поле для входа (логин или email)
            if (isLoginMode) {
                OutlinedTextField(
                    value = login,
                    onValueChange = {
                        login = it
                        errorMessage = ""
                    },
                    label = { Text(if (useEmailLogin) "Email" else "Логин") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (useEmailLogin) KeyboardType.Email else KeyboardType.Text
                    ),
                    leadingIcon = {
                        Icon(
                            if (useEmailLogin) Icons.Default.Email else Icons.Default.Person,
                            contentDescription = if (useEmailLogin) "Email" else "Логин"
                        )
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            } else {
                // Поле логина (только для регистрации)
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        errorMessage = ""
                    },
                    label = { Text("Логин") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = "Логин")
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Поле email (только для регистрации)
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = ""
                    },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    leadingIcon = {
                        Icon(Icons.Default.Email, contentDescription = "Email")
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Поле пароля
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = ""
                },
                label = { Text("Пароль") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = "Пароль")
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Подтверждение пароля (только для регистрации)
            if (!isLoginMode) {
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = ""
                    },
                    label = { Text("Подтвердите пароль") },
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = "Подтверждение пароля")
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Сообщение об ошибке
            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Кнопка входа/регистрации
            Button(
                onClick = {
                    isLoading = true
                    if (isLoginMode) {
                        if (useEmailLogin) {
                            loginByEmail(login, password, onAuthSuccess, { error ->
                                errorMessage = error
                                isLoading = false
                            })
                        } else {
                            loginByUsername(login, password, onAuthSuccess, { error ->
                                errorMessage = error
                                isLoading = false
                            })
                        }
                    } else {
                        if (username.isEmpty()) {
                            errorMessage = "Введите логин"
                            isLoading = false
                        } else if (email.isEmpty()) {
                            errorMessage = "Введите email"
                            isLoading = false
                        } else if (password != confirmPassword) {
                            errorMessage = "Пароли не совпадают"
                            isLoading = false
                        } else if (password.length < 6) {
                            errorMessage = "Пароль должен быть не менее 6 символов"
                            isLoading = false
                        } else {
                            // Сначала проверяем уникальность логина
                            checkUsernameUnique(username) { isUnique ->
                                if (isUnique) {
                                    registerUser(email, password, username, onAuthSuccess, { error ->
                                        errorMessage = error
                                        isLoading = false
                                    })
                                } else {
                                    errorMessage = "Этот логин уже занят"
                                    isLoading = false
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (isLoginMode) "Войти" else "Зарегистрироваться")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Переключение между входом и регистрацией
            TextButton(
                onClick = {
                    isLoginMode = !isLoginMode
                    errorMessage = ""
                    login = ""
                    username = ""
                    email = ""
                    password = ""
                    confirmPassword = ""
                    useEmailLogin = false
                }
            ) {
                Text(
                    text = if (isLoginMode) "Нет аккаунта? Зарегистрируйтесь" else "Уже есть аккаунт? Войдите",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MainAppScreen(
        currentUser: com.google.firebase.auth.FirebaseUser,
        onLogout: () -> Unit
    ) {
        var connectionStatus by remember { mutableStateOf("Проверяем подключение...") }
        var isConnected by remember { mutableStateOf(false) }
        var dishes by remember { mutableStateOf<List<Dish>>(emptyList()) }
        var isLoading by remember { mutableStateOf(true) }
        var userVotes by remember { mutableStateOf<Set<String>>(emptySet()) }
        val context = LocalContext.current

        LaunchedEffect(currentUser.uid) {
            checkFirebaseConnection { status, connected ->
                connectionStatus = status
                isConnected = connected

                if (connected) {
                    loadMenuFromFirestore { menu ->
                        dishes = menu
                        loadUserVotes(context, currentUser.uid) { votes ->
                            userVotes = votes
                            isLoading = false
                        }
                    }
                }
            }
        }

        // Функция для голосования
        val onVoteClick = { dishId: String ->
            if (dishId !in userVotes) {
                val updatedDishes = dishes.map { dish ->
                    if (dish.id == dishId) {
                        dish.copy(votes = dish.votes + 1)
                    } else {
                        dish
                    }
                }
                dishes = updatedDishes
                userVotes = userVotes + dishId

                // Сохраняем в Firebase и локально
                updateVotesInFirestore(dishId)
                saveUserVote(context, currentUser.uid, dishId)
            }
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Верхняя панель
            TopAppBar(
                title = {
                    Text("🍽️ Каитики")
                },
                actions = {
                    // Логин пользователя
                    UsernameText(userId = currentUser.uid)
                    IconButton(onClick = {
                        context.startActivity(Intent(context, AdminActivity::class.java))
                    }) {
                        Icon(Icons.Default.Settings, "Админ-панель")
                    }


                    // Кнопка выхода
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Выйти")
                    }
                }
            )

            if (isLoading) {
                LoadingScreen(connectionStatus)
            } else {
                MenuScreen(
                    dishes = dishes,
                    connectionStatus = connectionStatus,
                    isConnected = isConnected,
                    userVotes = userVotes,
                    onVoteClick = onVoteClick,
                    onRefresh = {
                        loadMenuFromFirestore { menu ->
                            dishes = menu
                        }
                    }
                )
            }
        }
    }

    @Composable
    fun MenuScreen(
        dishes: List<Dish>,
        connectionStatus: String,
        isConnected: Boolean,
        userVotes: Set<String>,
        onVoteClick: (String) -> Unit,
        onRefresh: () -> Unit  // 👈 ДОБАВЬТЕ ЭТОТ ПАРАМЕТР
    ) {
        val dishesByCategory = dishes.groupBy { it.category }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Статус подключения
            ConnectionStatusCard(connectionStatus, isConnected)

            // Статистика голосования
            VoteStatsCard(userVotes = userVotes.size, totalDishes = dishes.size)

            Spacer(modifier = Modifier.height(24.dp))

            // Список блюд по категориям
            if (dishes.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Меню пустое")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, "Обновить", modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Обновить")
                    }
                }
            } else {
                LazyColumn {
                    dishesByCategory.forEach { (category, categoryDishes) ->
                        item {
                            CategoryHeader(category = category)
                        }
                        items(categoryDishes) { dish ->
                            DishItem(
                                dish = dish,
                                hasVoted = dish.id in userVotes,
                                onVoteClick = { onVoteClick(dish.id) }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    // 👇 ДОБАВЬТЕ ЭТОТ ITEM В КОНЕЦ СПИСКА
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            OutlinedButton(
                                onClick = onRefresh,
                                modifier = Modifier.fillMaxWidth(0.6f)
                            ) {
                                Icon(Icons.Default.Refresh, "Обновить", modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Обновить меню")
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun UsernameText(userId: String) {
        var username by remember { mutableStateOf("Пользователь") }

        LaunchedEffect(userId) {
            val db = FirebaseFirestore.getInstance()
            db.collection("user_profiles").document(userId)
                .get()
                .addOnSuccessListener { document ->
                    username = document.getString("username") ?: "Пользователь"
                }
                .addOnFailureListener {
                    username = "Пользователь"
                }
        }

        Text(
            text = username,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }

    @Composable
    fun MenuScreen(
        dishes: List<Dish>,
        connectionStatus: String,
        isConnected: Boolean,
        userVotes: Set<String>,
        onVoteClick: (String) -> Unit
    ) {
        val dishesByCategory = dishes.groupBy { it.category }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Статус подключения
            ConnectionStatusCard(connectionStatus, isConnected)

            // Статистика голосования
            VoteStatsCard(userVotes = userVotes.size, totalDishes = dishes.size)

            Spacer(modifier = Modifier.height(24.dp))

            // Список блюд по категориям
            if (dishes.isEmpty()) {
                Text("Меню пустое. Добавьте блюда в Firebase.")
            } else {
                LazyColumn {
                    dishesByCategory.forEach { (category, categoryDishes) ->
                        item {
                            CategoryHeader(category = category)
                        }
                        items(categoryDishes) { dish ->
                            DishItem(
                                dish = dish,
                                hasVoted = dish.id in userVotes,
                                onVoteClick = { onVoteClick(dish.id) }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun LoadingScreen(status: String) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = status)
        }
    }

    @Composable
    fun ConnectionStatusCard(status: String, isConnected: Boolean) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isConnected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.errorContainer
                }
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = if (isConnected) "✅ Подключено" else "❌ Проверка",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    @Composable
    fun VoteStatsCard(userVotes: Int, totalDishes: Int) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Ваша статистика",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Проголосовали за $userVotes из $totalDishes блюд",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (userVotes == totalDishes) {
                    Text(
                        text = "🎉 Всего!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    @Composable
    fun CategoryHeader(category: String) {
        Text(
            text = category,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }

    @Composable
    fun DishItem(dish: Dish, hasVoted: Boolean, onVoteClick: () -> Unit) {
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
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = dish.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    if (dish.description.isNotEmpty()) {
                        Text(
                            text = dish.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Text(
                        text = "${dish.price.toInt()} ₽",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // Кнопка голосования
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(
                        onClick = onVoteClick,
                        modifier = Modifier.size(48.dp),
                        enabled = !hasVoted
                    ) {
                        Icon(
                            imageVector = if (hasVoted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (hasVoted) "Уже проголосовали" else "Проголосовать",
                            tint = if (hasVoted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = dish.votes.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (hasVoted) {
                        Text(
                            text = "✓",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    // Функции авторизации
    fun loginByEmail(
        email: String,
        password: String,
        onSuccess: (com.google.firebase.auth.FirebaseUser) -> Unit,
        onError: (String) -> Unit
    ) {
        Firebase.auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onSuccess(Firebase.auth.currentUser!!)
                } else {
                    onError(task.exception?.message ?: "Ошибка входа")
                }
            }
    }

    fun loginByUsername(
        username: String,
        password: String,
        onSuccess: (com.google.firebase.auth.FirebaseUser) -> Unit,
        onError: (String) -> Unit
    ) {
        val db = FirebaseFirestore.getInstance()

        // Ищем пользователя по логину
        db.collection("user_profiles")
            .whereEqualTo("username", username)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    onError("Пользователь с таким логином не найден")
                } else {
                    val userProfile = documents.documents[0]
                    val email = userProfile.getString("email") ?: ""

                    if (email.isNotEmpty()) {
                        // Входим по email
                        Firebase.auth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    onSuccess(Firebase.auth.currentUser!!)
                                } else {
                                    onError("Неверный пароль")
                                }
                            }
                    } else {
                        onError("Ошибка входа")
                    }
                }
            }
            .addOnFailureListener {
                onError("Ошибка поиска пользователя")
            }
    }

    fun registerUser(
        email: String,
        password: String,
        username: String,
        onSuccess: (com.google.firebase.auth.FirebaseUser) -> Unit,
        onError: (String) -> Unit
    ) {
        Firebase.auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = Firebase.auth.currentUser!!
                    // Сохраняем профиль пользователя в Firestore
                    saveUserProfile(user.uid, email, username)
                    onSuccess(user)
                } else {
                    onError(task.exception?.message ?: "Ошибка регистрации")
                }
            }
    }

    // Функция проверки уникальности логина
    fun checkUsernameUnique(username: String, callback: (Boolean) -> Unit) {
        val db = FirebaseFirestore.getInstance()

        db.collection("user_profiles")
            .whereEqualTo("username", username)
            .get()
            .addOnSuccessListener { documents ->
                callback(documents.isEmpty)
            }
            .addOnFailureListener {
                callback(false)
            }
    }

    // Функция сохранения профиля пользователя в Firestore
    fun saveUserProfile(userId: String, email: String, username: String) {
        val db = FirebaseFirestore.getInstance()
        val userProfile = UserProfile(
            userId = userId,
            email = email,
            username = username,
            createdAt = System.currentTimeMillis()
        )

        db.collection("user_profiles").document(userId)
            .set(userProfile)
            .addOnSuccessListener {
                println("Профиль пользователя сохранен: $username")
            }
            .addOnFailureListener { e ->
                println("Ошибка сохранения профиля: ${e.message}")
            }
    }

    // Функция загрузки меню из Firestore
    fun loadMenuFromFirestore(callback: (List<Dish>) -> Unit) {
        val db = FirebaseFirestore.getInstance()

        db.collection("dishes")
            .get()
            .addOnSuccessListener { result ->
                val dishes = mutableListOf<Dish>()
                for (document in result) {
                    val dish = Dish(
                        id = document.id,
                        name = document.getString("name") ?: "",
                        price = document.getDouble("price") ?: 0.0,
                        category = document.getString("category") ?: "",
                        imageUrl = document.getString("imageUrl") ?: "",
                        votes = (document.getLong("votes") ?: 0).toInt(),
                        description = document.getString("description") ?: ""
                    )
                    dishes.add(dish)
                }
                callback(dishes)
            }
            .addOnFailureListener { exception ->
                println("Ошибка загрузки меню: ${exception.message}")
                callback(emptyList())
            }
    }

    // Функция обновления голосов в Firebase
    fun updateVotesInFirestore(dishId: String) {
        val db = FirebaseFirestore.getInstance()

        db.collection("dishes").document(dishId)
            .get()
            .addOnSuccessListener { document ->
                val currentVotes = (document.getLong("votes") ?: 0).toInt()
                val newVotes = currentVotes + 1

                db.collection("dishes").document(dishId)
                    .update("votes", newVotes)
                    .addOnSuccessListener {
                        println("Голос успешно добавлен для блюда $dishId")
                    }
            }
    }

    // Функция сохранения голоса пользователя
    fun saveUserVote(context: Context, userId: String, dishId: String) {
        val sharedPref = context.getSharedPreferences("kaitiki_prefs", Context.MODE_PRIVATE)

        // Сохраняем локально
        val currentVotes = sharedPref.getStringSet("user_votes_$userId", mutableSetOf()) ?: mutableSetOf()
        val updatedVotes = currentVotes.toMutableSet()
        updatedVotes.add(dishId)
        sharedPref.edit().putStringSet("user_votes_$userId", updatedVotes).apply()

        // Сохраняем в Firebase для статистики
        val db = FirebaseFirestore.getInstance()
        db.collection("user_votes").document("$userId-$dishId")
            .set(mapOf(
                "user_id" to userId,
                "dish_id" to dishId,
                "timestamp" to System.currentTimeMillis()
            ))
    }

    // Функция загрузки голосов пользователя
    fun loadUserVotes(context: Context, userId: String, callback: (Set<String>) -> Unit) {
        val sharedPref = context.getSharedPreferences("kaitiki_prefs", Context.MODE_PRIVATE)
        val votes = sharedPref.getStringSet("user_votes_$userId", emptySet()) ?: emptySet()
        callback(votes)
    }

    // Функция проверки подключения к Firebase
    fun checkFirebaseConnection(callback: (String, Boolean) -> Unit) {
        try {
            val firebaseApp = FirebaseApp.getInstance()
            val db = FirebaseFirestore.getInstance()
            val auth = FirebaseAuth.getInstance()

            if (firebaseApp != null && db != null && auth != null) {
                callback("Firebase подключен успешно!\n• Firestore ✓\n• Auth ✓", true)
            } else {
                callback("Ошибка: Компоненты Firebase не инициализированы", false)
            }
        } catch (e: Exception) {
            callback("Ошибка: ${e.message}", false)
        }
    }