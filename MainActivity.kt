package com.loveguru.app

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Rose = Color(0xFFE65383)
private val Ink = Color(0xFF302333)
private data class ChatMessage(val text: String, val mine: Boolean)
private data class Character(val name: String, val tagline: String, val emoji: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LoveGuruApp() }
    }
}

@Composable
private fun LoveGuruApp() {
    var selected by remember { mutableStateOf<Character?>(null) }
    var hindi by remember { mutableStateOf(true) }
    val characters = listOf(
        Character("Aarohi", "Sweet • Caring • Romantic", "🌸"),
        Character("Riya", "Funny • Best friend vibes", "💗"),
        Character("Arjun", "Calm • Thoughtful", "🖤"),
        Character("Kabir", "Confident • Adventure lover", "✨")
    )
    MaterialTheme(colorScheme = lightColorScheme(primary = Rose, background = Color(0xFFFFF7FA))) {
        if (selected == null) HomeScreen(hindi, { hindi = it }, characters) { selected = it }
        else ChatScreen(selected!!, hindi) { selected = null }
    }
}

@Composable
private fun HomeScreen(hindi: Boolean, onLanguage: (Boolean) -> Unit, characters: List<Character>, onPick: (Character) -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFFFFF7FA))) {
        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF7D3C70), Color(0xFFE65383)))).padding(22.dp)) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("♥  LoveGuru", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.weight(1f))
                    Text(if (hindi) "हिंदी" else "English", color = Color.White, modifier = Modifier.clickable { onLanguage(!hindi) }.background(Color.White.copy(.18f), CircleShape).padding(horizontal = 13.dp, vertical = 8.dp))
                }
                Spacer(Modifier.height(13.dp))
                Text(if (hindi) "तुम्हारी कहानी, तुम्हारा साथी 💞" else "Your story, your companion 💞", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Text(if (hindi) "बातचीत शुरू करने के लिए अपना साथी चुनो" else "Choose a companion to start chatting", color = Color.White.copy(.85f), fontSize = 13.sp)
            }
        }
        Text(if (hindi) "अपने AI साथी चुनें" else "Choose your AI companion", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 20.dp, top = 22.dp, bottom = 12.dp))
        characters.forEach { character ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp).background(Color.White, RoundedCornerShape(18.dp)).clickable { onPick(character) }.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(54.dp).background(Color(0xFFFFE4EE), CircleShape), contentAlignment = Alignment.Center) { Text(character.emoji, fontSize = 27.sp) }
                Column(Modifier.weight(1f).padding(start = 13.dp)) {
                    Text(character.name, color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(character.tagline, color = Color.Gray, fontSize = 12.sp)
                }
                Text("Chat  ›", color = Rose, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.weight(1f))
        Text(if (hindi) "LoveGuru • शुरुआती डेमो" else "LoveGuru • Early demo", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp))
    }
}

@Composable
private fun ChatScreen(character: Character, hindi: Boolean, back: () -> Unit) {
    val messages = remember(character.name) { mutableStateListOf(ChatMessage(if (hindi) "हाय! 😊 आज तुम्हारा दिन कैसा रहा?" else "Hey! 😊 How was your day?", false)) }
    var input by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Color(0xFFFFF7FA))) {
        Row(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFF7D3C70), Rose))).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Color.White, fontSize = 30.sp, modifier = Modifier.clickable { back() }.padding(end = 12.dp))
            Text(character.emoji, fontSize = 25.sp)
            Column(Modifier.padding(start = 10.dp)) {
                Text(character.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("●  Online", color = Color.White.copy(.85f), fontSize = 11.sp)
            }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(messages) { msg ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (msg.mine) Arrangement.End else Arrangement.Start) {
                    Text(msg.text, color = if (msg.mine) Color.White else Ink, modifier = Modifier.widthIn(max = 290.dp).background(if (msg.mine) Rose else Color.White, RoundedCornerShape(17.dp)).padding(horizontal = 14.dp, vertical = 11.dp))
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f), placeholder = { Text(if (hindi) "मैसेज लिखें..." else "Type a message...") }, shape = RoundedCornerShape(24.dp), singleLine = true)
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                val sent = input.trim()
                if (sent.isNotEmpty()) {
                    messages.add(ChatMessage(sent, true)); input = ""
                    messages.add(ChatMessage(localReply(sent, character, hindi), false))
                }
            }, shape = CircleShape, contentPadding = PaddingValues(horizontal = 17.dp, vertical = 15.dp)) { Text("➤") }
        }
    }
}

private fun localReply(message: String, character: Character, hindi: Boolean): String {
    val lower = message.lowercase()
    return if (hindi) when {
        listOf("hi", "hello", "hii", "hey", "हेलो", "नमस्ते").any { lower.contains(it) } -> "हाय! तुमसे बात करके अच्छा लगा ❤️ और सुनाओ, क्या चल रहा है?"
        listOf("love", "प्यार", "miss", "याद").any { lower.contains(it) } -> "अरे, ये सुनकर अच्छा लगा 🥰 बताओ, आज तुम्हारे दिल में क्या चल रहा है?"
        listOf("sad", "उदास", "दुख", "परेशान").any { lower.contains(it) } -> "मैं सुन रही/रहा हूँ। आराम से बताओ, क्या हुआ? तुम्हें अकेले सब संभालने की जरूरत नहीं है। 💗"
        else -> "हम्म, समझ रही/रहा हूँ 😊 थोड़ा और बताओ ना… मैं सुन रहा/रही हूँ।"
    } else when {
        listOf("hi", "hello", "hey").any { lower.contains(it) } -> "Hey! So happy you're here ❤️ Tell me, what's happening?"
        listOf("love", "miss", "heart").any { lower.contains(it) } -> "Aww, that's sweet 🥰 Tell me more about what's on your mind."
        listOf("sad", "upset", "lonely").any { lower.contains(it) } -> "I'm here to listen. Want to tell me what happened? 💗"
        else -> "Hmm, tell me a little more 😊 I'm listening."
    }
}
