package dev.visudo

import android.graphics.Color as AColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

private val Night = Color(0xFF080B16)
private val Ink = Color(0xFFE6E9F5)
private val Muted = Color(0xFF8B93AD)
private val Violet = Color(0xFFA78BFA)
private val Cyan = Color(0xFF67E8F9)
private val Shape = RoundedCornerShape(14.dp)
private val Panel = Modifier
    .background(Brush.verticalGradient(listOf(Color(0xCC1B2240), Color(0x99121729))), Shape)
    .border(1.dp, Color(0x2EFFFFFF), Shape)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(AColor.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        val dir = File(filesDir, "scripts").apply { mkdirs() }
        setContent {
            MaterialTheme(darkColorScheme(primary = Violet, secondary = Cyan, background = Night, onBackground = Ink)) { Shell(dir) }
        }
    }
}

@Composable
private fun Chip(label: String, modifier: Modifier = Modifier, color: Color = Ink, onClick: () -> Unit) {
    Box(modifier.heightIn(min = 44.dp).clickable(onClick = onClick).padding(horizontal = 12.dp), Alignment.Center) {
        Text(label, color = color, fontSize = 13.sp, maxLines = 1)
    }
}

@Composable
private fun Shell(dir: File) {
    val context = LocalContext.current
    var screen by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var files by remember {
        mutableStateOf(Scripts.all(dir).ifEmpty { listOf(Scripts.create(dir, "-- Hello, VISUDO\nlocal answer = 42\n")) })
    }
    val file = files.firstOrNull { it.name == name } ?: files.first()
    var value by remember(file) { mutableStateOf(TextFieldValue(file.readText())) }
    val histories = remember { mutableMapOf<String, History>() }
    fun history() = histories.getOrPut(file.name) { History() }
    fun open(next: File) {
        name = next.name
        screen = 1
    }
    fun add(text: String) {
        val added = Scripts.create(dir, text)
        files = Scripts.all(dir)
        open(added)
    }
    fun change(next: TextFieldValue) {
        val edited = next.text != value.text
        value = next
        if (edited) Scripts.save(file, next.text)
    }
    fun restore(text: String?) {
        if (text != null) change(TextFieldValue(text, TextRange(text.length)))
    }
    fun toast(message: String) = Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) runCatching {
            val bytes = context.contentResolver.openInputStream(uri)!!.use { input ->
                val buffer = ByteArray(200_001)
                var size = 0
                while (size < buffer.size) {
                    val read = input.read(buffer, size, buffer.size - size)
                    if (read < 0) break
                    size += read
                }
                require(size <= 200_000)
                buffer.copyOf(size)
            }
            add(bytes.decodeToString())
        }.onFailure { toast("Import qilinmadi (chegara 200 KB)") }
    }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) runCatching {
            context.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(value.text.toByteArray()) }
        }.onFailure { toast("Export qilinmadi") }
    }
    BackHandler(screen != 0) { screen = 0 }
    val typing = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    Column(
        Modifier.fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF17112E), Night, Color(0xFF06141C))))
            .systemBarsPadding().imePadding().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("VISUDO", color = Violet, fontWeight = FontWeight.Black, fontSize = 18.sp, letterSpacing = 4.sp, modifier = Modifier.padding(horizontal = 8.dp))
        Crossfade(screen, Modifier.weight(1f), label = "screen") { page ->
            when (page) {
                0 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("＋ Yangi skript", Modifier.weight(1f).then(Panel), Cyan) { add("") }
                        Chip("⤓ Import", Modifier.weight(1f).then(Panel), Violet) { importer.launch(arrayOf("*/*")) }
                    }
                    Text("Skriptlar: ${files.size}", color = Muted, fontSize = 12.sp)
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(files, key = { it.name }) { f ->
                            Row(Modifier.fillMaxWidth().then(Panel).clickable { open(f) }.padding(14.dp), Arrangement.SpaceBetween) {
                                Text(f.name, color = Ink)
                                Text("${f.length()} B", color = Muted, fontSize = 12.sp)
                            }
                        }
                    }
                }
                1 -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth().then(Panel).horizontalScroll(rememberScrollState())) {
                        files.forEach { f -> Chip(f.name, color = if (f == file) Violet else Muted) { open(f) } }
                    }
                    Row(Modifier.fillMaxWidth().then(Panel), Arrangement.SpaceEvenly) {
                        Chip("↶ Undo") { restore(history().undo(value.text)) }
                        Chip("↷ Redo") { restore(history().redo(value.text)) }
                        Chip("⤓ Import") { importer.launch(arrayOf("*/*")) }
                        Chip("⤒ Export") { exporter.launch(file.name) }
                    }
                    val code = TextStyle(color = Ink, fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 20.sp)
                    Row(Modifier.fillMaxSize().then(Panel).verticalScroll(rememberScrollState()).padding(10.dp)) {
                        val lines = value.text.count { it == '\n' } + 1
                        Text((1..lines).joinToString("\n"), style = code.copy(color = Muted, textAlign = TextAlign.End))
                        Spacer(Modifier.width(10.dp))
                        Box(Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
                            BasicTextField(
                                value,
                                { next ->
                                    if (next.text != value.text) history().record(value.text)
                                    change(next)
                                },
                                modifier = Modifier.widthIn(min = 600.dp),
                                textStyle = code,
                                cursorBrush = SolidColor(Cyan),
                                visualTransformation = Highlight
                            )
                        }
                    }
                }
                else -> Column(Modifier.fillMaxWidth().then(Panel).padding(16.dp), Arrangement.spacedBy(8.dp)) {
                    Text("VISUDO 0.2.0", color = Ink, fontWeight = FontWeight.Bold)
                    Text("Mustaqil Luau muharriri. Kodni ishga tushirish hali qo‘shilmagan. Roblox client bilan bog‘lanmaydi.", color = Muted)
                }
            }
        }
        if (!typing) Row(Modifier.fillMaxWidth().then(Panel)) {
            listOf("⌂ Uy", "‹› Muharrir", "ⓘ Haqida").forEachIndexed { i, label ->
                Chip(label, Modifier.weight(1f), if (screen == i) Cyan else Muted) { screen = i }
            }
        }
    }
}

private val Highlight = VisualTransformation { text ->
    val styled = AnnotatedString.Builder(text.text)
    if (text.length <= 50_000) Luau.tokens(text.text).forEach {
        val color = when (it.kind) {
            Kind.KEYWORD -> Violet
            Kind.STRING -> Cyan
            Kind.COMMENT -> Muted
            Kind.NUMBER -> Color(0xFFFBBF77)
        }
        styled.addStyle(SpanStyle(color = color), it.start, it.end)
    }
    TransformedText(styled.toAnnotatedString(), OffsetMapping.Identity)
}
