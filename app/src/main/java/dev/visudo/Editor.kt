package dev.visudo

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

@Composable
fun EditorScreen(
    files: List<File>,
    file: File,
    value: TextFieldValue,
    onChange: (TextFieldValue) -> Unit,
    onOpen: (File) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onExport: () -> Unit
) {
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var replacement by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }

    fun next() {
        if (query.isEmpty()) return
        var at = value.text.indexOf(query, value.selection.max, ignoreCase = true)
        if (at < 0) at = value.text.indexOf(query, ignoreCase = true)
        if (at >= 0) {
            focus.requestFocus()
            onChange(value.copy(selection = TextRange(at, at + query.length)))
        }
    }
    fun replaceOne() {
        val selection = value.selection
        if (query.isNotEmpty() && value.text.substring(selection.min, selection.max).equals(query, ignoreCase = true)) {
            val text = value.text.replaceRange(selection.min, selection.max, replacement)
            onChange(TextFieldValue(text, TextRange(selection.min + replacement.length)))
        } else next()
    }
    fun replaceAll() {
        if (query.isNotEmpty()) onChange(TextFieldValue(value.text.replace(query, replacement, ignoreCase = true)))
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth().then(Panel).horizontalScroll(rememberScrollState())) {
            files.forEach { f -> Chip(f.name, color = if (f == file) Violet else Muted) { onOpen(f) } }
        }
        Row(Modifier.fillMaxWidth().then(Panel), Arrangement.SpaceEvenly) {
            Chip("↶ Undo", onClick = onUndo)
            Chip("↷ Redo", onClick = onRedo)
            Chip("⌕ Qidirish", color = if (searching) Cyan else Ink) { searching = !searching }
            Chip("⤒ Export", onClick = onExport)
        }
        if (searching) Column(Modifier.fillMaxWidth().then(Panel).padding(8.dp)) {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), label = { Text("Qidirish") }, singleLine = true)
            OutlinedTextField(replacement, { replacement = it }, Modifier.fillMaxWidth(), label = { Text("Almashtirish") }, singleLine = true)
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                Chip("Keyingisi", color = Cyan) { next() }
                Chip("Almashtirish") { replaceOne() }
                Chip("Hammasini") { replaceAll() }
            }
        }
        val code = TextStyle(color = Ink, fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 20.sp)
        Row(Modifier.fillMaxWidth().weight(1f).then(Panel).verticalScroll(rememberScrollState()).padding(10.dp)) {
            val lines = value.text.count { it == '\n' } + 1
            Text((1..lines).joinToString("\n"), style = code.copy(color = Muted, textAlign = TextAlign.End))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
                BasicTextField(
                    value,
                    onChange,
                    modifier = Modifier.widthIn(min = 600.dp).focusRequester(focus),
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
