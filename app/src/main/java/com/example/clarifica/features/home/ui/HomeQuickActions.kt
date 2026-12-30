package com.example.clarifica.features.home.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.SurfaceColor
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.navigation.Screen

private data class QuickAction(val title: String, val subtitle: String, val icon: ImageVector, val route: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionsSheet(onDismiss: () -> Unit, onNavigate: (String) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by rememberSaveable { mutableStateOf("") }
    val actions = remember {
        listOf(
            QuickAction("Adicionar medicação", "Atualizar o seu plano", Icons.Outlined.Medication, Screen.AddMedication.route),
            QuickAction("Planear exame", "Consultar exames e procedimentos", Icons.Outlined.Event, Screen.Procedures.route),
            QuickAction("Escrever no diário", "Registar como se sente", Icons.Outlined.Edit, Screen.HealthDiary.route),
            QuickAction("Perguntas para a consulta", "Guardar dúvidas para a próxima consulta", Icons.Outlined.QuestionAnswer, Screen.Questions.createRoute()),
            QuickAction("Início", "Voltar à página inicial", Icons.Outlined.Home, Screen.Home.route),
            QuickAction("Aprender", "Explorar conteúdos de saúde", Icons.AutoMirrored.Outlined.MenuBook, Screen.Learn.route),
            QuickAction("Ver medicação", "Consultar o seu plano", Icons.Outlined.Medication, Screen.Medications.route)
        )
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = SurfaceColor) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Ações rápidas", style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("O que quer fazer?", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = query, onValueChange = { query = it }, singleLine = true,
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                placeholder = { Text("Pesquisar ações") }, modifier = Modifier.fillMaxWidth()
            )
            val filtered = actions.filter { query.isBlank() || "${it.title} ${it.subtitle}".contains(query.trim(), ignoreCase = true) }
            if (filtered.isEmpty()) Text("Nenhuma ação encontrada.", color = TextSecondary)
            filtered.forEachIndexed { index, action ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 70.dp)
                        .clickable { onDismiss(); onNavigate(action.route) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        Surface(shape = CircleShape, color = GreenContainer, modifier = Modifier.fillMaxSize()) {}
                        Icon(action.icon, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(action.title, style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text(action.subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
                }
                if (index < filtered.lastIndex) HorizontalDivider(color = TextSecondary.copy(alpha = 0.12f))
            }
        }
    }
}
