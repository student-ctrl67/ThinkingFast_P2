@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.kartuku.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

data class Word(
    val id: Long, val module: String, val term: String, val meaning: String,
    val cat: String, val extra: String, val level: Int
)

class Mod(
    val key: String, val title: String, val sub: String, val cats: List<String>,
    val termLabel: String, val extraLabel: String
)

val MODS = listOf(
    Mod("bahasa", "Bahasa", "Inggris, Jepang, dan bahasa lain", listOf("Inggris", "Jepang"), "Kata (contoh: 食べる / apple)", "Contoh kalimat"),
    Mod("mtk", "Matematika", "Istilah, simbol, dan rumus", listOf("Aljabar", "Geometri", "Kalkulus", "Statistik", "Simbol"), "Istilah / simbol", "Rumus atau contoh"),
    Mod("it", "IT & Pemrograman", "Istilah dan konsep dasar", listOf("Dasar", "Web", "Database", "Jaringan", "Algoritma"), "Istilah", "Contoh kode / penjelasan"),
    Mod("skill", "Keahlian Baru", "Seni rupa dan keahlian lain", listOf("Seni Rupa", "Musik", "Fotografi"), "Istilah", "Catatan")
)

object Store {
    private const val PREF = "kartuku"

    fun load(c: Context): List<Word>? {
        val s = c.getSharedPreferences(PREF, Context.MODE_PRIVATE).getString("words", null) ?: return null
        val a = JSONArray(s)
        return (0 until a.length()).map {
            val o = a.getJSONObject(it)
            Word(
                o.getLong("id"), o.optString("module", "bahasa"), o.getString("term"),
                o.getString("meaning"), o.optString("lang"), o.optString("example"), o.optInt("level")
            )
        }
    }

    fun save(c: Context, list: List<Word>) {
        val a = JSONArray()
        list.forEach {
            a.put(
                JSONObject().put("id", it.id).put("module", it.module).put("term", it.term)
                    .put("meaning", it.meaning).put("lang", it.cat).put("example", it.extra).put("level", it.level)
            )
        }
        c.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().putString("words", a.toString()).apply()
    }
}

fun seed(): List<Word> {
    var n = 1L
    fun w(m: String, t: String, mean: String, c: String, e: String = "") = Word(n++, m, t, mean, c, e, 0)
    return listOf(
        w("bahasa", "apple", "apel", "Inggris", "I eat an apple."),
        w("bahasa", "library", "perpustakaan", "Inggris", "The library is quiet."),
        w("bahasa", "although", "meskipun", "Inggris", "Although it rained, we went."),
        w("bahasa", "食べる", "makan (たべる)", "Jepang", "私はご飯を食べる。"),
        w("bahasa", "水", "air (みず)", "Jepang", "水をください。"),
        w("bahasa", "ありがとう", "terima kasih", "Jepang"),
        w("mtk", "Variabel", "lambang yang mewakili nilai yang bisa berubah", "Aljabar", "x, y"),
        w("mtk", "Gradien", "kemiringan suatu garis", "Aljabar", "m = (y2 − y1) / (x2 − x1)"),
        w("mtk", "Luas lingkaran", "luas daerah di dalam lingkaran", "Geometri", "L = π × r²"),
        w("mtk", "Teorema Pythagoras", "hubungan sisi segitiga siku-siku", "Geometri", "a² + b² = c²"),
        w("mtk", "Turunan", "laju perubahan suatu fungsi", "Kalkulus", "f'(x)"),
        w("mtk", "Rata-rata (mean)", "jumlah data dibagi banyak data", "Statistik", "x̄ = Σx / n"),
        w("mtk", "Σ", "lambang jumlah", "Simbol", "Σ xᵢ"),
        w("mtk", "√", "akar kuadrat", "Simbol", "√9 = 3"),
        w("it", "Variabel", "tempat menyimpan data yang diberi nama", "Dasar", "val umur = 17"),
        w("it", "Fungsi", "blok kode yang bisa dipanggil berulang kali", "Dasar", "fun halo() { }"),
        w("it", "Looping", "mengulang perintah beberapa kali", "Dasar", "for (i in 1..3) { }"),
        w("it", "HTML", "bahasa penanda untuk struktur halaman web", "Web", "<h1>Halo</h1>"),
        w("it", "API", "jembatan komunikasi antar program", "Web"),
        w("it", "SQL", "bahasa untuk mengelola database", "Database", "SELECT * FROM murid;"),
        w("it", "IP Address", "alamat perangkat di dalam jaringan", "Jaringan", "192.168.1.1"),
        w("it", "Algoritma", "langkah-langkah berurutan untuk menyelesaikan masalah", "Algoritma"),
        w("skill", "Warna primer", "warna dasar: merah, kuning, biru", "Seni Rupa"),
        w("skill", "Komposisi", "penataan unsur-unsur dalam sebuah karya", "Seni Rupa"),
        w("skill", "Perspektif", "teknik memberi kesan kedalaman pada gambar", "Seni Rupa"),
        w("skill", "Kontras", "perbedaan terang-gelap atau warna yang mencolok", "Seni Rupa"),
        w("skill", "Sketsa", "gambar kasar sebagai rancangan awal", "Seni Rupa"),
        w("skill", "ISO", "tingkat kepekaan sensor kamera terhadap cahaya", "Fotografi")
    )
}

private val Teal = Color(0xFF068786)
private val Cyan = Color(0xFF47F8FF)
private val Red = Color(0xFFF50C1A)
private val Pink = Color(0xFFFF646C)
private val Mint = Color(0xFFAAFFFC)
private val Ink = Color(0xFF031418)
private val Deep = Color(0xFF04373A)
private val Panel = Color(0xFFF1FFFE)
private val Sub = Color(0xFF3C5A5C)
private val Line = Color(0xFFBFE9E7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { App() } }
    }
}

@Composable
fun App() {
    val ctx = LocalContext.current
    val words = remember {
        mutableStateListOf<Word>().apply {
            addAll(Store.load(ctx) ?: seed().also { Store.save(ctx, it) })
        }
    }
    val persist = { Store.save(ctx, words.toList()) }
    var mod by remember { mutableStateOf<Mod?>(null) }
    var tab by remember { mutableStateOf(0) }
    BackHandler(enabled = mod != null) { mod = null }
    val m = mod

    Box(Modifier.fillMaxSize()) {
        if (m == null) {
            HomeScreen(words) { mod = it; tab = 0 }
        } else {
            when (tab) {
                0 -> DictionaryScreen(m, words, persist)
                1 -> CardScreen(m, words, persist)
                else -> QuizScreen(m, words)
            }
            NavBar(tab, { tab = it }, { mod = null })
        }
    }
}

@Composable
fun Pill(text: String) {
    Surface(
        shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).background(Cyan, CircleShape))
            Spacer(Modifier.width(8.dp))
            Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun Screen(
    title: String,
    subtitle: String = "",
    badge: String? = null,
    hero: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Ink, Deep, Teal)))
            .statusBarsPadding()
    ) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Pill("ThinkingFast")
                if (badge != null) Pill(badge)
            }
            Spacer(Modifier.height(14.dp))
            Text(title, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
            if (subtitle.isNotEmpty()) Text(subtitle, color = Mint, fontSize = 14.sp)
            hero()
        }
        Surface(
            Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = Panel
        ) {
            Column(
                Modifier.fillMaxSize().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 96.dp),
                content = content
            )
        }
    }
}

@Composable
fun WhiteCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFD5F3F1)), content = content
    )
}

@Composable
fun Cta(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick, modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink),
        contentPadding = PaddingValues(start = 22.dp, end = 8.dp)
    ) {
        Text(text, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
        Box(Modifier.size(36.dp).background(Ink, CircleShape), contentAlignment = Alignment.Center) {
            Text("→", color = Cyan, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun Dots(n: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(5) { Box(Modifier.size(8.dp).background(if (it < n) Teal else Color(0xFFCDEBEA), CircleShape)) }
    }
}

@Composable
fun LangPill(label: String, on: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = RoundedCornerShape(50),
        color = if (on) Ink else Color.White,
        border = if (on) null else BorderStroke(1.dp, Line)
    ) {
        Text(
            label, Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            color = if (on) Cyan else Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun Field(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Teal, unfocusedBorderColor = Line,
            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
            focusedTextColor = Ink, unfocusedTextColor = Ink,
            focusedLabelColor = Sub, unfocusedLabelColor = Sub
        )
    )
}

@Composable
fun Tag(text: String) {
    Surface(shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.14f)) {
        Text(text, Modifier.padding(horizontal = 12.dp, vertical = 5.dp), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BoxScope.NavBar(tab: Int, onTab: (Int) -> Unit, onHome: () -> Unit) {
    val shape = RoundedCornerShape(32.dp)
    Row(
        Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 18.dp)
            .fillMaxWidth().height(64.dp)
            .clip(shape).background(Ink).border(1.dp, Cyan.copy(alpha = 0.3f), shape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        NavItem("Beranda", false, onHome)
        listOf("Kamus", "Kartu", "Latihan").forEachIndexed { i, t -> NavItem(t, tab == i) { onTab(i) } }
    }
}

@Composable
fun RowScope.NavItem(text: String, on: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(26.dp))
            .background(if (on) Cyan else Color.Transparent).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (on) Ink else Mint, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun HomeScreen(words: List<Word>, onOpen: (Mod) -> Unit) {
    Screen("ThinkingFast", "Belajar cepat, bisa offline kapan saja.", "${words.size} kata") {
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(MODS) { m ->
                val n = words.count { it.module == m.key }
                val done = words.count { it.module == m.key && it.level >= 4 }
                Surface(
                    onClick = { onOpen(m) }, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp), color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFD5F3F1))
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(52.dp).background(Ink, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                            Text(m.title.take(1), color = Cyan, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(m.title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text(m.sub, color = Sub, fontSize = 13.sp)
                            Spacer(Modifier.height(4.dp))
                            Text("$n kata  ·  $done hafal", color = Sub, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("→", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DictionaryScreen(m: Mod, words: SnapshotStateList<Word>, persist: () -> Unit) {
    var term by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var extra by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf(m.cats.first()) }
    var newCat by remember { mutableStateOf("") }
    var creating by remember { mutableStateOf(false) }
    val mine = words.filter { it.module == m.key }
    val cats = (m.cats + mine.map { it.cat }).filter { it.isNotBlank() }.distinct()

    Screen(m.title, m.sub, "${mine.size} kata") {
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    cats.forEach { c -> LangPill(c, !creating && cat == c) { cat = c; creating = false } }
                    LangPill("+ Baru", creating) { creating = true }
                }
            }
            item {
                WhiteCard {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (creating) Field(newCat, { newCat = it }, "Nama kategori / bahasa baru")
                        Field(term, { term = it }, m.termLabel)
                        Field(meaning, { meaning = it }, "Arti")
                        Field(extra, { extra = it }, m.extraLabel + " (opsional)")
                        Cta("Simpan") {
                            val c = if (creating) newCat.trim() else cat
                            if (term.isNotBlank() && meaning.isNotBlank() && c.isNotBlank()) {
                                words.add(Word(System.currentTimeMillis(), m.key, term.trim(), meaning.trim(), c, extra.trim(), 0))
                                persist()
                                if (creating) { cat = c; creating = false; newCat = "" }
                                term = ""; meaning = ""; extra = ""
                            }
                        }
                    }
                }
            }
            item { Text("Daftar (${mine.size})", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold) }
            items(mine.reversed(), key = { it.id }) { w ->
                WhiteCard {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(w.term, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                            Text(w.meaning, color = Sub, fontSize = 14.sp)
                            if (w.extra.isNotBlank()) Text(w.extra, color = Sub, fontSize = 12.sp)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(shape = RoundedCornerShape(50), color = Mint) {
                                Text(w.cat, Modifier.padding(horizontal = 10.dp, vertical = 4.dp), color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Dots(w.level)
                            Text("Hapus", color = Red, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { words.remove(w); persist() })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardScreen(m: Mod, words: SnapshotStateList<Word>, persist: () -> Unit) {
    var currentId by remember { mutableStateOf<Long?>(null) }
    var show by remember { mutableStateOf(false) }
    val mine = words.filter { it.module == m.key }
    val current = mine.firstOrNull { it.id == currentId }

    fun next() {
        if (mine.isEmpty()) return
        val lv = mine.minOf { it.level }
        val pool = mine.filter { it.level == lv && it.id != currentId }.ifEmpty { mine.filter { it.level == lv } }
        currentId = pool.random().id
        show = false
    }

    fun answer(known: Boolean) {
        val i = words.indexOfFirst { it.id == currentId }
        if (i >= 0) {
            val w = words[i]
            words[i] = w.copy(level = if (known) minOf(w.level + 1, 5) else 0)
            persist()
        }
        next()
    }

    Screen(
        "Kartu " + m.title, "", if (mine.isNotEmpty()) "${mine.size} kartu" else null,
        hero = {
            if (current != null) {
                Spacer(Modifier.height(16.dp))
                val shape = RoundedCornerShape(28.dp)
                Box(
                    Modifier.fillMaxWidth().height(260.dp).clip(shape)
                        .border(1.dp, Cyan.copy(alpha = 0.55f), shape)
                        .background(Brush.linearGradient(listOf(Teal.copy(alpha = 0.6f), Ink.copy(alpha = 0.75f))))
                        .clickable { show = !show }.padding(18.dp)
                ) {
                    Row(Modifier.align(Alignment.TopStart), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Tag(current.cat); Tag("Level ${current.level}/5")
                    }
                    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (show) current.meaning else current.term,
                            color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center
                        )
                        if (show && current.extra.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(current.extra, color = Mint, textAlign = TextAlign.Center)
                        }
                    }
                    Text("Ketuk kartu untuk membalik", color = Mint, fontSize = 12.sp, modifier = Modifier.align(Alignment.BottomCenter))
                }
            }
        }
    ) {
        when {
            mine.isEmpty() -> Text("Tambahkan isi di tab Kamus dulu.", color = Sub)
            current == null -> Cta("Mulai belajar") { next() }
            show -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { answer(false) }, Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Pink, contentColor = Ink)
                ) { Text("Belum hafal", fontWeight = FontWeight.ExtraBold) }
                Button(
                    onClick = { answer(true) }, Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Ink)
                ) { Text("Hafal", fontWeight = FontWeight.ExtraBold) }
            }
            else -> Text("Balik kartu dulu untuk melihat arti, lalu nilai hafalanmu.", color = Sub)
        }
    }
}

@Composable
fun QuizScreen(m: Mod, words: List<Word>) {
    var score by remember { mutableStateOf(0) }
    var total by remember { mutableStateOf(0) }
    var round by remember { mutableStateOf(0) }
    var picked by remember { mutableStateOf<String?>(null) }
    val mine = words.filter { it.module == m.key }

    val q = remember(round, mine.size >= 4) {
        if (mine.size < 4) null else {
            val ans = mine.random()
            val opts = (mine.filter { it.id != ans.id }.shuffled().take(3).map { it.meaning } + ans.meaning)
                .distinct().shuffled()
            ans to opts
        }
    }

    Screen(
        "Latihan " + m.title, "", "Skor $score / $total",
        hero = {
            if (q != null) {
                Spacer(Modifier.height(10.dp))
                Text("Apa arti dari ini?", color = Mint, fontSize = 14.sp)
                Text(q.first.term, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (q == null) {
                Text("Minimal 4 isi di Kamus untuk membuat latihan soal.", color = Sub)
            } else {
                val (ans, opts) = q
                opts.forEach { o ->
                    val correct = picked != null && o == ans.meaning
                    val wrong = picked != null && o == picked && o != ans.meaning
                    Surface(
                        onClick = {
                            if (picked == null) {
                                picked = o
                                total++
                                if (o == ans.meaning) score++
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = when { correct -> Mint; wrong -> Pink; else -> Color.White },
                        border = BorderStroke(
                            if (correct || wrong) 2.dp else 1.dp,
                            when { correct -> Teal; wrong -> Red; else -> Line }
                        )
                    ) {
                        Row(
                            Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(o, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            if (correct) Text("✓", color = Teal, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (picked != null) {
                    Text(
                        if (picked == ans.meaning) "Benar!" else "Salah. Jawaban: ${ans.meaning}",
                        color = if (picked == ans.meaning) Teal else Color(0xFF9A0A13),
                        fontWeight = FontWeight.Bold
                    )
                    Cta("Soal berikutnya") { round++; picked = null }
                }
            }
        }
    }
}
