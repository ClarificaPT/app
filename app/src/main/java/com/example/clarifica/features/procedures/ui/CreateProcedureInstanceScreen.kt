package com.example.clarifica.features.procedures.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.result.Resource
import com.example.clarifica.core.ui.components.SubpageLayout
import com.example.clarifica.core.ui.theme.GreenContainer
import com.example.clarifica.core.ui.theme.GreenPrimary
import com.example.clarifica.core.ui.theme.TextPrimary
import com.example.clarifica.core.ui.theme.TextSecondary
import com.example.clarifica.features.procedures.data.Procedure
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CreateProcedureInstanceScreen(
    procedureSlug: String,
    viewModel: ProceduresViewModel,
    onBackClick: () -> Unit,
    onCreated: (String) -> Unit
) {
    val detailState by viewModel.procedureDetailState.collectAsState()
    LaunchedEffect(procedureSlug) { viewModel.loadProcedure(procedureSlug) }
    val context = LocalContext.current
    val today = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    var procedureDateMillis by remember { mutableLongStateOf(today) }
    var datePickerOpen by remember { mutableStateOf(false) }
    LaunchedEffect(datePickerOpen, procedureDateMillis) {
        if (datePickerOpen) {
            val selected = Calendar.getInstance().apply { timeInMillis = procedureDateMillis }
            val dialog = DatePickerDialog(
                context,
                { _, year, month, day ->
                    procedureDateMillis = Calendar.getInstance().apply {
                        set(year, month, day, 0, 0, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                    datePickerOpen = false
                },
                selected.get(Calendar.YEAR),
                selected.get(Calendar.MONTH),
                selected.get(Calendar.DAY_OF_MONTH)
            )
            dialog.setOnCancelListener { datePickerOpen = false }
            dialog.show()
        }
    }

    SubpageLayout(title = "Adicionar procedimento", onBackClick = onBackClick) {
        when (val state = detailState) {
            Resource.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GreenPrimary)
            }
            is Resource.Error -> Text(state.message, Modifier.padding(24.dp), color = TextPrimary, fontSize = 17.sp)
            is Resource.Success -> state.data?.let { procedure ->
                CreateProcedureInstanceContent(
                    procedure = procedure,
                    procedureDateMillis = procedureDateMillis,
                    datePickerOpen = { datePickerOpen = true },
                    viewModel = viewModel,
                    onCreated = onCreated
                )
            } ?: Text("Não foi possível encontrar este procedimento.", Modifier.padding(24.dp), color = TextPrimary, fontSize = 17.sp)
        }
    }
}

@Composable
private fun CreateProcedureInstanceContent(
    procedure: Procedure,
    procedureDateMillis: Long,
    datePickerOpen: () -> Unit,
    viewModel: ProceduresViewModel,
    onCreated: (String) -> Unit
) {
    val dateTitle = remember(procedureDateMillis) {
        SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale("pt", "PT")).format(Date(procedureDateMillis))
    }
    Column(
        Modifier.fillMaxSize().padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column {
            Text(procedure.title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = TextPrimary, lineHeight = 31.sp)
            Spacer(Modifier.height(8.dp))
            Text("Cria uma checklist independente para cada data. Assim podes acompanhar mais do que um procedimento do mesmo tipo.", fontSize = 16.sp, color = TextSecondary, lineHeight = 23.sp)
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Dia do procedimento", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Surface(
                modifier = Modifier.fillMaxWidth().clickable(onClick = datePickerOpen),
                shape = RoundedCornerShape(18.dp),
                color = GreenContainer
            ) {
                Row(
                    Modifier.padding(horizontal = 18.dp, vertical = 17.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = GreenPrimary)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(dateTitle, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text("Toca para alterar a data", fontSize = 14.sp, color = TextSecondary)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Escolher data", tint = GreenPrimary)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("Nome do procedimento", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("${procedure.title} · $dateTitle", fontSize = 16.sp, color = TextSecondary, lineHeight = 22.sp)
        }

        viewModel.createChecklistError?.let {
            Text(it, fontSize = 15.sp, color = TextSecondary, lineHeight = 21.sp)
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = {
                viewModel.createChecklistInstance(procedure, procedureDateMillis, onCreated)
            },
            enabled = !viewModel.creatingChecklist,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp)
        ) {
            if (viewModel.creatingChecklist) CircularProgressIndicator(color = Color.White)
            else Text("Criar checklist", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}
