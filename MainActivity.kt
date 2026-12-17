package ai.jocks.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

private val Navy = Color(0xFF070B14)
private val Panel = Color(0xFF111B2C)
private val Blue = Color(0xFF36A3FF)
private val White = Color(0xFFF4F7FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JocksApp() }
    }
}

data class ChatLine(val fromUser: Boolean, val text: String)

@Composable
fun JocksApp() {
    var page by remember { mutableStateOf("Chat") }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val lines = remember { mutableStateListOf(ChatLine(false, "Hey! I'm Jocks AI. What would you like to talk about?")) }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Navy, surface = Panel, primary = Blue, onBackground = White, onSurface = White
    )) {
        Column(Modifier.fillMaxSize().background(Navy).padding(16.dp)) {
            Text("JOCKS AI", color = Blue, fontSize = 26.sp, fontWeight = FontWeight.Black)
            Text("Your AI. Your world.", color = Color.LightGray, fontSize = 12.sp)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Chat", "AI Notice", "About").forEach { item ->
                    Button(onClick = { page = item }, colors = ButtonDefaults.buttonColors(
                        containerColor = if (page == item) Blue else Panel
                    )) { Text(item, fontSize = 12.sp) }
                }
            }
            Spacer(Modifier.height(12.dp))
            when (page) {
                "AI Notice" -> NoticePage()
                "About" -> AboutPage()
                else -> {
                    LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(lines) { line ->
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = if (line.fromUser) Alignment.End else Alignment.Start) {
                                Surface(color = if (line.fromUser) Color(0xFF123D68) else Panel, shape = RoundedCornerShape(16.dp)) {
                                    Text(line.text, Modifier.padding(12.dp), color = White)
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f),
                            placeholder = { Text("Message Jocks AI...") }, singleLine = true,
                            colors = TextFieldDefaults.colors(focusedContainerColor = Panel, unfocusedContainerColor = Panel))
                        Button(enabled = input.isNotBlank() && !busy, onClick = {
                            val q = input.trim(); input = ""; lines.add(ChatLine(true, q)); busy = true
                            lines.add(ChatLine(false, "Thinking..."))
                            kotlinx.coroutines.MainScope().launch {
                                val answer = askJocks(q)
                                lines[lines.lastIndex] = ChatLine(false, answer)
                                busy = false
                            }
                        }) { Text(if (busy) "..." else "Send") }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("AI can make mistakes. Be respectful and protect your private information.", color = Color.Gray, fontSize = 10.sp)
        }
    }
}

@Composable
fun NoticePage() {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(18.dp)) {
        Text("AI NOTICE", color = Blue, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Welcome to Jocks AI. This is the official in-app notice area for service updates, feature announcements and safety reminders.")
        Spacer(Modifier.height(10.dp))
        Text("• AI responses may be inaccurate or fictional.\n• Do not share passwords or sensitive information.\n• Follow the app's age requirements and content rules.\n• Cloud chat requires an internet connection.")
    }
}

@Composable
fun AboutPage() {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(18.dp)) {
        Text("CONTENT DISCLAIMER", color = Blue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Jocks AI is an AI-powered chat service. AI-generated conversations may include fictional mature themes depending on enabled settings. Content is subject to age restrictions, safety rules and applicable laws. AI characters are fictional and are not real people. AI output may be inaccurate. By continuing, you acknowledge this notice.")
        Spacer(Modifier.height(12.dp))
        Text("Independent project • Jocks AI", color = Color.LightGray, fontSize = 12.sp)
    }
}

suspend fun askJocks(message: String): String = withContext(Dispatchers.IO) {
    try {
        val body = JSONObject().put("message", message).toString()
            .toRequestBody("application/json".toMediaType())
        val request = Request.Builder().url(BuildConfig.BASE_URL + "chat").post(body).build()
        OkHttpClient().newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext "Server error (${response.code}). Please try again."
            JSONObject(response.body?.string().orEmpty()).optString("reply", "No response received.")
        }
    } catch (_: Exception) {
        "Can't connect to Jocks AI cloud. Check your internet connection and backend URL."
    }
}
