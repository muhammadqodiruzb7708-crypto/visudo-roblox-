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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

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
private fun Shell(dir: File) {
    val context = LocalContext.current
    var screen by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    fun load() = Scripts.all(dir).ifEmpty { listOf(Scripts.create(dir)) }
    var files by remember { mutableStateOf(load()) }
    var revision by remember { mutableIntStateOf(0) }
    val file = files.firstOrNull { it.name == name } ?: files.first()
    var value by remember(file, revision) { mutableStateOf(TextFieldValue(file.readText())) }
    val histories = remember { mutableMapOf<String, History>() }
    fun history() = histories.getOrPut(file.name) { History() }
    fun toast(message: String) = Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    fun open(next: File) {
        name = next.name
        screen = 1
    }
    fun add(text: String) {
        val added = Scripts.create(dir, text)
        files = load()
        open(added)
    }
    fun change(next: TextFieldValue) {
        val edited = next.text != value.text
        if (edited) history().record(value.text)
        value = next
        if (edited) Scripts.save(file, next.text)
    }
    fun restore(text: String?) {
        if (text == null) return
        value = TextFieldValue(text, TextRange(text.length))
        Scripts.save(file, text)
    }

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
        Text("VISUDO", color = Violet, fontWeight = FontWeight.Black, fontSize = 18.sp, letterSpacing = 4.sp)
        Box(Modifier.weight(1f)) {
            when (screen) {
                0 -> HomeScreen(
                    files,
                    onNew = { add("") },
                    onImport = { importer.launch(arrayOf("*/*")) },
                    onOpen = { open(it) },
                    onRename = { f, input ->
                        val renamed = Scripts.rename(f, input)
                        if (renamed == null) toast("Nom o‘zgarmadi: bo‘sh yoki band") else {
                            histories.remove(f.name)
                            if (f == file) name = renamed.name
                            files = load()
                        }
                    },
                    onDuplicate = {
                        Scripts.create(dir, it.readText())
                        files = load()
                    },
                    onDelete = {
                        it.delete()
                        histories.remove(it.name)
                        files = load()
                        revision++
                    }
                )
                1 -> EditorScreen(
                    files, file, value,
                    onChange = { change(it) },
                    onOpen = { open(it) },
                    onUndo = { restore(history().undo(value.text)) },
                    onRedo = { restore(history().redo(value.text)) },
                    onExport = { exporter.launch(file.name) }
                )
                else -> Column(Modifier.fillMaxWidth().then(Panel).padding(16.dp), Arrangement.spacedBy(8.dp)) {
                    Text("VISUDO 0.3.0", color = Ink, fontWeight = FontWeight.Bold)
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
