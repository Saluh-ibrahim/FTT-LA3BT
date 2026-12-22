package com.fattetl3bt.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fattetl3bt.app.data.*

private val Night = Color(0xFF101010)
private val SurfaceDark = Color(0xFF1B1B1B)
private val Gold = Color(0xFFD0AD68)
private val Muted = Color(0xFFB9B1A3)
private val White = Color(0xFFF4F0E8)

class MainActivity : ComponentActivity() {
    private lateinit var store: SessionStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = SessionStore(this)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Gold, secondary = Gold, background = Night,
                    surface = SurfaceDark, onPrimary = Night, onBackground = White,
                    onSurface = White
                )
            ) {
                var sessions by remember { mutableStateOf(store.load()) }
                var selected by remember { mutableStateOf<GameSession?>(null) }
                var showCreate by remember { mutableStateOf(false) }

                fun persist(updated: List<GameSession>) {
                    sessions = updated
                    store.saveAll(updated)
                    selected = selected?.let { current -> updated.find { it.id == current.id } }
                }

                Surface(Modifier.fillMaxSize(), color = Night) {
                    when {
                        showCreate -> CreateSessionScreen(
                            onBack = { showCreate = false },
                            onCreate = { session ->
                                persist(listOf(session) + sessions)
                                selected = session
                                showCreate = false
                            }
                        )
                        selected != null -> SessionScreen(
                            session = selected!!,
                            onBack = { selected = null },
                            onAddRound = { updated -> persist(sessions.map { if (it.id == updated.id) updated else it }) }
                        )
                        else -> HomeScreen(
                            sessions = sessions,
                            onNew = { showCreate = true },
                            onOpen = { selected = it },
                            onDelete = { id -> persist(sessions.filterNot { it.id == id }) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(
    sessions: List<GameSession>,
    onNew: () -> Unit,
    onOpen: (GameSession) -> Unit,
    onDelete: (String) -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Spacer(Modifier.height(22.dp))
        Text("فتت لعبت", color = Gold, fontSize = 34.sp, fontWeight = FontWeight.Black)
        Text("سجّل لعبتكم… وخلي الحساب علينا", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(26.dp))
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceDark), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("جاهزين للجولة؟", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("أنشئ جلسة، أضف اللاعبين، وسجّل كل جولة.", color = Muted)
                Spacer(Modifier.height(14.dp))
                Button(onClick = onNew, modifier = Modifier.fillMaxWidth()) { Text("＋ جلسة جديدة") }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("الجلسات السابقة", color = Gold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (sessions.isEmpty()) Text("ما في جلسات محفوظة لسه.", color = Muted)
        sessions.forEach { session ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { onOpen(session) },
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(session.title, color = White, fontWeight = FontWeight.Bold)
                        Text("${session.type.title} • ${session.players.size} لاعبين • ${session.rounds.size} جولات", color = Muted, fontSize = 12.sp)
                    }
                    TextButton(onClick = { onDelete(session.id) }) { Text("حذف", color = Gold) }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("يدعم ألعاب الورق الفردية والفرق، مع إمكانية إنشاء لعبة مخصصة.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun CreateSessionScreen(onBack: () -> Unit, onCreate: (GameSession) -> Unit) {
    var game by remember { mutableStateOf(GameType.TRIX) }
    var title by remember { mutableStateOf("") }
    var count by remember { mutableStateOf(4) }
    val names = remember { mutableStateListOf("", "", "", "") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        TextButton(onClick = onBack) { Text("رجوع") }
        Text("جلسة جديدة", color = Gold, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(title, { title = it }, label = { Text("اسم الجلسة (اختياري)") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        Text("اختار اللعبة", color = White, fontWeight = FontWeight.Bold)
        GameType.values().forEach { type ->
            Row(
                Modifier.fillMaxWidth().clickable {
                    game = type
                    count = count.coerceIn(type.minPlayers, type.maxPlayers)
                    while (names.size < count) names.add("")
                }.padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = game == type, onClick = {
                    game = type
                    count = count.coerceIn(type.minPlayers, type.maxPlayers)
                    while (names.size < count) names.add("")
                })
                Text("${type.title}  (${type.minPlayers}–${type.maxPlayers} لاعبين)", color = White)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("عدد اللاعبين: $count", color = Gold, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { if (count > game.minPlayers) count-- }) { Text("−") }
            Spacer(Modifier.width(16.dp))
            Text("$count", color = White, fontSize = 20.sp)
            Spacer(Modifier.width(16.dp))
            OutlinedButton(onClick = { if (count < game.maxPlayers) { count++; if (names.size < count) names.add("") } }) { Text("+") }
        }
        repeat(count) { index ->
            OutlinedTextField(
                value = names.getOrElse(index) { "" },
                onValueChange = { value -> while (names.size <= index) names.add(""); names[index] = value },
                label = { Text("اسم اللاعب ${index + 1}") },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
        }
        if (game == GameType.TRIX_PARTNERSHIP) {
            Text("الشراكة: اللاعب 1 مع 3، واللاعب 2 مع 4 (حسب ترتيب الجلوس).", color = Muted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                val players = (0 until count).map { Player(name = names.getOrElse(it) { "" }.ifBlank { "لاعب ${it + 1}" }) }
                onCreate(GameSession(title = title.ifBlank { game.title }, type = game, players = players))
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("إنشاء الجلسة") }
    }
}

@Composable
private fun SessionScreen(session: GameSession, onBack: () -> Unit, onAddRound: (GameSession) -> Unit) {
    var tricks by remember(session.id, session.rounds.size) { mutableStateOf(session.players.associate { it.id to "0" }) }
    var queens by remember(session.id, session.rounds.size) { mutableStateOf(session.players.associate { it.id to "0" }) }
    var points by remember(session.id, session.rounds.size) { mutableStateOf(session.players.associate { it.id to "0" }) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        TextButton(onClick = onBack) { Text("رجوع للرئيسية") }
        Text(session.title, color = Gold, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("${session.type.title} • ${session.players.size} لاعبين • ${session.rounds.size} جولات", color = Muted)
        Spacer(Modifier.height(14.dp))
        Text("المجموع الحالي", color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        session.players.forEachIndexed { index, player ->
            val teamLabel = if (session.type == GameType.TRIX_PARTNERSHIP) {
                if (index % 2 == 0) "الفريق الأول" else "الفريق الثاني"
            } else player.name
            Card(Modifier.fillMaxWidth().padding(vertical = 3.dp), colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$teamLabel • ${player.name}", color = White)
                    Text("${session.pointsFor(player.id)} نقطة", color = Gold, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("تسجيل جولة جديدة", color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("أدخل اللطشات والبنات والنقاط لكل لاعب. اترك الخانة 0 إذا لم تُستخدم في لعبتكم.", color = Muted, fontSize = 12.sp)
        session.players.forEach { player ->
            Text(player.name, color = White, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NumberField("لطشات", tricks[player.id] ?: "0", { tricks = tricks + (player.id to it) }, Modifier.weight(1f))
                NumberField("بنات", queens[player.id] ?: "0", { queens = queens + (player.id to it) }, Modifier.weight(1f))
                NumberField("النقاط", points[player.id] ?: "0", { points = points + (player.id to it) }, Modifier.weight(1f))
            }
        }
        Button(
            onClick = {
                val lineList = session.players.map { p ->
                    ScoreLine(
                        playerId = p.id,
                        tricks = (tricks[p.id] ?: "0").toIntOrNull() ?: 0,
                        queens = (queens[p.id] ?: "0").toIntOrNull() ?: 0,
                        otherPoints = (points[p.id] ?: "0").toIntOrNull() ?: 0
                    )
                }
                onAddRound(session.copy(rounds = session.rounds + RoundRecord(session.rounds.size + 1, lineList)))
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("حفظ الجولة") }
        Spacer(Modifier.height(18.dp))
        Text("سجل الجولات", color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        if (session.rounds.isEmpty()) Text("لم تُسجّل جولات بعد.", color = Muted)
        session.rounds.forEach { round ->
            Card(Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = SurfaceDark)) {
                Column(Modifier.padding(12.dp)) {
                    Text("الجولة ${round.number}", color = Gold, fontWeight = FontWeight.Bold)
                    round.lines.forEach { line ->
                        val playerName = session.players.firstOrNull { it.id == line.playerId }?.name ?: "لاعب"
                        Text("$playerName: لطشات ${line.tricks} • بنات ${line.queens} • نقاط ${line.otherPoints}", color = White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onChange(input.filter { it.isDigit() || it == '-' }.take(7)) },
        label = { Text(label, fontSize = 11.sp) },
        modifier = modifier,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}
