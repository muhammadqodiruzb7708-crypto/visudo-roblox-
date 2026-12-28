package dev.visudo

import android.graphics.Color as AColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

private val Night = Color(0xFF080B16)
private val Glass = Color(0xB3141A2E)
private val Line = Color(0x26FFFFFF)
private val Ink = Color(0xFFE6E9F5)
private val Muted = Color(0xFF8B93AD)
private val Violet = Color(0xFFA78BFA)
private val Cyan = Color(0xFF67E8F9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(AColor.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        val dir = File(filesDir, "scripts").apply { mkdirs() }
        setContent {
            MaterialTheme(darkColorScheme(primary = Violet, secondary = Cyan, background = Night)) { Editor(dir) }
        }
    }
}

private fun save(file: File, text: String) {
    val tmp = File(file.path + ".tmp")
    tmp.writeText(text)
    if (!tmp.renameTo(file)) file.writeText(text)
}

private fun scripts(dir: File) = dir.listFiles { f -> f.extension == "luau" }.orEmpty().sortedBy { it.name }

private fun newScript(dir: File, text: String = ""): File {
    var n = 1
    while (File(dir, "script$n.luau").exists()) n++
    return File(dir, "script$n.luau").also { save(it, text) }
}

@Composable
private fun Editor(dir: File) {
    val context = LocalContext.current
    var files by remember { mutableStateOf(scripts(dir).toList().ifEmpty { listOf(newScript(dir, "-- Hello, VISUDO\nlocal answer = 42\n")) }) }
    var file by remember { mutableStateOf(files.first()) }
    val histories = remember { mutableMapOf<String, History>() }
    var value by remember { mutableStateOf(TextFieldValue(file.readText())) }
    fun history() = histories.getOrPut(file.name) { History() }
    fun open(next: File) {
        file = next
        value = TextFieldValue(next.readText())
    }
    // Saved on every change so that process death loses nothing.
    fun change(next: TextFieldValue) {
        val edited = next.text != value.text
        value = next
        if (edited) save(file, next.text)
    }
    fun restore(text: String?) {
        if (text != null) change(TextFieldValue(text, TextRange(text.length)))
    }
    fun add(text: String) {
        val added = newScript(dir, text)
        files = scripts(dir).toList()
        open(added)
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
        }.onFailure { toast("Import failed (200 KB limit)") }
    }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) runCatching {
            context.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(value.text.toByteArray()) }
        }.onFailure { toast("Export failed") }
    }

    val glass = Modifier.background(Glass, RoundedCornerShape(16.dp)).border(1.dp, Line, RoundedCornerShape(16.dp))
    val code = TextStyle(color = Ink, fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 20.sp)

    Column(
        Modifier.fillMaxSize().background(Night).systemBarsPadding().imePadding().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth().then(glass).horizontalScroll(rememberScrollState()).padding(4.dp)) {
            TextButton({ add("") }) { Text("+ New", color = Cyan) }
            files.forEach { f -> TextButton({ open(f) }) { Text(f.name, color = if (f == file) Violet else Muted) } }
        }
        Row(Modifier.fillMaxWidth().then(glass).horizontalScroll(rememberScrollState()).padding(4.dp)) {
            TextButton({ restore(history().undo(value.text)) }) { Text("Undo") }
            TextButton({ restore(history().redo(value.text)) }) { Text("Redo") }
            TextButton({ importer.launch(arrayOf("*/*")) }) { Text("Import") }
            TextButton({ exporter.launch(file.name) }) { Text("Export") }
        }
        Row(Modifier.fillMaxWidth().weight(1f).then(glass).verticalScroll(rememberScrollState()).padding(12.dp)) {
            val lines = value.text.count { it == '\n' } + 1
            Text((1..lines).joinToString("\n"), style = code.copy(color = Muted, textAlign = TextAlign.End))
            Spacer(Modifier.width(12.dp))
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
