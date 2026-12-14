
package com.vexo.messenger

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

private const val SUPABASE_URL = "https://yfwpbxipplyatvoruflz.supabase.co"
private const val SUPABASE_KEY = "sb_publishable_gdPekqYEJURHveuEivTfzg_bBME2WcA"

private val Bg = Color(0xFF09090D)
private val Panel = Color(0xFF17151F)
private val Purple = Color(0xFF8B5CF6)
private val Muted = Color(0xFF9292A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VexoAuthApp(getSharedPreferences("vexo", Context.MODE_PRIVATE))
        }
    }
}

@Composable
fun VexoAuthApp(prefs: android.content.SharedPreferences) {
    var register by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var loggedIn by remember {
        mutableStateOf(prefs.getString("access_token", null) != null)
    }
    var accountEmail by remember {
        mutableStateOf(prefs.getString("email", "") ?: "")
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg,
        surface = Panel,
        primary = Purple
    )) {
        if (loggedIn) {
            Column(
                Modifier.fillMaxSize().background(Bg).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("VEXO", color = Color.White, fontSize = 42.sp,
                    fontWeight = FontWeight.Black)
                Spacer(Modifier.height(20.dp))
                Text("Ты вошёл в аккаунт!", color = Color.White, fontSize = 22.sp)
                Text(accountEmail, color = Muted)
                Spacer(Modifier.height(30.dp))
                Button(
                    onClick = {
                        prefs.edit().clear().apply()
                        loggedIn = false
                        password = ""
                        message = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Purple)
                ) {
                    Text("Выйти")
                }
            }
        } else {
            Column(
                Modifier.fillMaxSize()
                    .background(Bg)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(Modifier.height(35.dp))
                Text("VEXO", color = Color.White, fontSize = 44.sp,
                    fontWeight = FontWeight.Black)
                Text("ТВОЁ ОБЩЕНИЕ. БЕЗ ГРАНИЦ.",
                    color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)

                Spacer(Modifier.height(40.dp))

                Text(
                    if (register) "Создать аккаунт" else "С возвращением",
                    color = Color.White, fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                if (register) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Имя пользователя") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Электронная почта") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Пароль") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (email.isBlank() || password.length < 6 ||
                            (register && username.isBlank())) {
                            message = "Заполни все поля. Пароль — минимум 6 символов."
                            return@Button
                        }

                        loading = true
                        message = "Подключаемся..."

                        thread {
                            try {
                                val endpoint = if (register) {
                                    "$SUPABASE_URL/auth/v1/signup"
                                } else {
                                    "$SUPABASE_URL/auth/v1/token?grant_type=password"
                                }

                                val body = JSONObject().apply {
                                    put("email", email.trim())
                                    put("password", password)
                                    if (register) {
                                        put("data", JSONObject().put("username", username.trim()))
                                    }
                                }

                                val connection = URL(endpoint).openConnection()
                                    as HttpURLConnection

                                connection.requestMethod = "POST"
                                connection.connectTimeout = 15000
                                connection.readTimeout = 15000
                                connection.doOutput = true
                                connection.setRequestProperty("Content-Type", "application/json")
                                connection.setRequestProperty("apikey", SUPABASE_KEY)
                                connection.setRequestProperty("Authorization", "Bearer $SUPABASE_KEY")

                                connection.outputStream.use {
                                    it.write(body.toString().toByteArray(Charsets.UTF_8))
                                }

                                val code = connection.responseCode
                                val stream = if (code in 200..299) {
                                    connection.inputStream
                                } else {
                                    connection.errorStream
                                }

                                val response = stream?.bufferedReader()?.use { it.readText() } ?: "{}"
                                val json = JSONObject(response)

                                if (code in 200..299) {
                                    val token = json.optString("access_token", "")
                                    if (token.isNotBlank()) {
                                        prefs.edit()
                                            .putString("access_token", token)
                                            .putString("email", email.trim())
                                            .apply()
                                        runOnUiThread {
                                            loggedIn = true
                                            accountEmail = email.trim()
                                            message = ""
                                        }
                                    } else {
                                        runOnUiThread {
                                            message = "Аккаунт создан! Проверь почту и подтверди адрес, затем войди."
                                            register = false
                                        }
                                    }
                                } else {
                                    val error = json.optString(
                                        "msg",
                                        json.optString("message", "Ошибка: $code")
                                    )
                                    runOnUiThread { message = error }
                                }

                                connection.disconnect()
                            } catch (e: Exception) {
                                runOnUiThread {
                                    message = "Ошибка соединения: ${e.message ?: "попробуй ещё раз"}"
                                }
                            }

                            runOnUiThread { loading = false }
                        }
                    },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Purple)
                ) {
                    Text(
                        if (loading) "Подождите..."
                        else if (register) "Создать аккаунт" else "Войти"
                    )
                }

                Spacer(Modifier.height(16.dp))

                TextButton(onClick = {
                    register = !register
                    message = ""
                }) {
                    Text(
                        if (register) "Уже есть аккаунт? Войти"
                        else "Нет аккаунта? Зарегистрироваться",
                        color = Purple
                    )
                }

                if (message.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(message, color = Color.White, fontSize = 13.sp)
                }

                Spacer(Modifier.height(30.dp))
            }
        }
    }
}
