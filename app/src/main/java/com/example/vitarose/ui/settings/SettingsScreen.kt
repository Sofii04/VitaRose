package com.example.vitarose.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.vitarose.ui.components.CategoryChip
import com.example.vitarose.ui.components.VitaRoseTopBar

/** Los controles conservan estado local; DataStore se incorporará en una fase posterior. */
@Composable
fun SettingsScreen() {
    var darkMode by rememberSaveable { mutableStateOf(false) }
    var initialContent by rememberSaveable { mutableStateOf("Comidas") }
    var rememberSection by rememberSaveable { mutableStateOf(true) }

    Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 28.dp)) {
        VitaRoseTopBar("Ajustes", "Personaliza tu experiencia")
        SettingsSection("Apariencia") {
            SettingSwitch("Modo oscuro", darkMode) { darkMode = it }
        }
        SettingsSection("Preferencias") {
            Text("Contenido inicial", style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CategoryChip("Comidas", initialContent == "Comidas") { initialContent = "Comidas" }
                CategoryChip("Cócteles", initialContent == "Cócteles") { initialContent = "Cócteles" }
            }
            SettingSwitch("Recordar última sección", rememberSection) { rememberSection = it }
        }
        SettingsSection("Acerca de") {
            Text("VitaRosé", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Text("Versión 1.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        content()
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
