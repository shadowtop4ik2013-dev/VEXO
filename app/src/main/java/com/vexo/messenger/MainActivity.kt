
package com.vexo.messenger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF09090D)
private val Panel = Color(0xFF15151E)
private val Purple = Color(0xFF8B5CF6)
private val Muted = Color(0xFF9292A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VexoApp() }
    }
}

data class Chat(val name: String, val message: String, val time: String, val color: Color)

@Composable
fun VexoApp() {
    var selectedTab by remember { mutableStateOf(0) }
    var openedChat by remember { mutableStateOf<Chat?>(null) }

    val chats = remember {
        listOf(
            Chat("Александр", "Привет! Как дела?", "21:04", Color(0xFF8B5CF6)),
            Chat("Маша", "Отправила тебе фото 📷", "20:48", Color(0xFFEC4899)),
            Chat("Друзья", "Илья: увидимся завтра", "19:32", Color(0xFF06B6D4)),
            Chat("Денис", "Ахахах, понятно 😂", "18:15", Color(0xFFF59E0B)),
            Chat("VEXO Team", "Добро пожаловать в VEXO!", "Вчера", Color(0xFF10B981))
        )
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg,
        surface = Panel,
        primary = Purple
    )) {
        if (openedChat != null) {
            ChatScreen(chat = openedChat!!, onBack = { openedChat = null })
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Bg)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(25.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("VEXO", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Color.White)
                    Spacer(Modifier.width(10.dp))
                    Box(
                        Modifier.size(8.dp).background(Purple, CircleShape)
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Search, null, tint = Color.White)
                    }
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Edit, null, tint = Color.White)
                    }
                }

                Text("ТВОЁ ОБЩЕНИЕ. БЕЗ ГРАНИЦ.", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(25.dp))

                when (selectedTab) {
                    0 -> {
                        Text("Сообщения", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(chats) { chat ->
                                ChatRow(chat) { openedChat = chat }
                            }
                        }
                    }
                    1 -> {
                        Text("Контакты", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(20.dp))
                        Text("Здесь появятся твои контакты.", color = Muted)
                    }
                    else -> {
                        Text("Профиль", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(25.dp))
                        Text("V", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Black,
                            modifier = Modifier.size(90.dp).background(Purple, CircleShape).wrapContentSize(Alignment.Center))
                        Spacer(Modifier.height(15.dp))
                        Text("Пользователь VEXO", color = Color.White, fontSize = 20.sp)
                        Text("Твой аккаунт", color = Muted)
                    }
                }

                Spacer(Modifier.weight(1f))
                NavigationBar(containerColor = Panel) {
                    listOf(Icons.Default.Chat, Icons.Default.People, Icons.Default.Person).forEachIndexed { index, icon ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(icon, null) },
                            label = { Text(listOf("Чаты", "Контакты", "Профиль")[index]) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Purple,
                                selectedTextColor = Purple,
                                indicatorColor = Purple.copy(alpha = 0.15f),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatRow(chat: Chat, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(52.dp).background(chat.color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(chat.name.take(1), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(chat.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(5.dp))
            Text(chat.message, color = Muted, fontSize = 13.sp, maxLines = 1)
        }
        Text(chat.time, color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun ChatScreen(chat: Chat, onBack: () -> Unit) {
    var message by remember { mutableStateOf("") }
    var sentMessages by remember { mutableStateOf(listOf<String>()) }

    Column(Modifier.fillMaxSize().background(Bg).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = Color.White)
            }
            Column {
                Text(chat.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("был(а) недавно", color = Muted, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(15.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text(chat.message, color = Color.White, modifier = Modifier
                    .background(Panel, RoundedCornerShape(15.dp)).padding(12.dp))
            }
            items(sentMessages) { text ->
                Text(text, color = Color.White, modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.End)
                    .background(Purple, RoundedCornerShape(15.dp))
                    .padding(12.dp))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Сообщение...", color = Muted) },
                shape = RoundedCornerShape(25.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Purple,
                    unfocusedBorderColor = Panel
                )
            )
            IconButton(onClick = {
                if (message.isNotBlank()) {
                    sentMessages = sentMessages + message.trim()
                    message = ""
                }
            }) {
                Icon(Icons.Default.Send, null, tint = Purple)
            }
        }
    }
}
