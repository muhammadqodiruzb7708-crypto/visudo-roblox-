package dev.visudo

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.io.File

@Composable
fun HomeScreen(
    files: List<File>,
    onNew: () -> Unit,
    onImport: () -> Unit,
    onOpen: (File) -> Unit,
    onRename: (File, String) -> Unit,
    onDuplicate: (File) -> Unit,
    onDelete: (File) -> Unit
) {
    var picked by remember { mutableStateOf<File?>(null) }
    var newName by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("＋ Yangi skript", Modifier.weight(1f).then(Panel), Cyan, onNew)
            Chip("⤓ Import", Modifier.weight(1f).then(Panel), Violet, onImport)
        }
        Text("Skriptlar: ${files.size}", color = Muted)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(files, key = { it.name }) { f ->
                Row(Modifier.fillMaxWidth().then(Panel).clickable { onOpen(f) }.padding(start = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(f.name, Modifier.weight(1f), color = Ink)
                    Chip("⋮", color = Muted) { picked = f; newName = f.nameWithoutExtension; confirm = false }
                }
            }
        }
    }
    picked?.let { f ->
        AlertDialog(
            onDismissRequest = { picked = null },
            title = { Text(f.name) },
            text = {
                Column {
                    OutlinedTextField(newName, { newName = it }, label = { Text("Nomi") }, singleLine = true)
                    Chip("Nusxalash", color = Cyan) { onDuplicate(f); picked = null }
                    Chip(if (confirm) "Ha, butunlay o‘chirilsin" else "O‘chirish", color = Violet) {
                        if (confirm) { onDelete(f); picked = null } else confirm = true
                    }
                }
            },
            confirmButton = { TextButton({ onRename(f, newName); picked = null }) { Text("Nomini saqlash") } },
            dismissButton = { TextButton({ picked = null }) { Text("Yopish") } }
        )
    }
}
