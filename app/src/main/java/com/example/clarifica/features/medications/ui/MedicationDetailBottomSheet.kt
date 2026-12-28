package com.example.clarifica.features.medications.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clarifica.core.ui.theme.*
import com.example.clarifica.features.medications.data.Medication

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationDetailBottomSheet(
    medication: Medication,
    isSaved: Boolean,
    onDismiss: () -> Unit,
    onToggleSave: () -> Unit,
    onRecordDose: () -> Unit,
    onEditSchedule: () -> Unit
) {
    ModalBottomSheet(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        onDismissRequest = onDismiss,
        sheetGesturesEnabled = false,
        dragHandle = null,
        containerColor = BackgroundScreen,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = medication.name,
                        fontSize = AppTextSize.display,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Princípio ativo: ${medication.activeSubstance}",
                        fontSize = AppTextSize.body,
                        fontWeight = FontWeight.Medium,
                        color = GreenAccent
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier
                            .background(if (isSaved) GreenContainer else SurfaceColor, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (isSaved) "Remover dos guardados" else "Guardar",
                            tint = GreenPrimary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Fechar", tint = TextSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Interactive Schedule & Countdown Card (if saved)
            if (isSaved) {
                NextMedicationDoseCard(medication)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onEditSchedule) { Text("Alterar plano", color = GreenPrimary) }
                }
                Button(
                    onClick = onRecordDose,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary, contentColor = OnGreenPrimary)
                ) {
                    Text("Registar toma", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Barcode badge
            Surface(
                shape = RoundedCornerShape(CornerRadius.badge),
                color = SurfaceColor,
                border = BorderStroke(1.dp, BorderCard)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCode,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Código EAN-13: ${medication.barcode}",
                        fontSize = AppTextSize.caption,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 10-Second Summary Card
            Card(
                shape = RoundedCornerShape(CornerRadius.card),
                colors = CardDefaults.cardColors(containerColor = GreenContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = null,
                            tint = GreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Resumo em 10 segundos",
                            fontSize = AppTextSize.body,
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = medication.description,
                        fontSize = AppTextSize.caption,
                        color = TextPrimary,
                        lineHeight = AppLineHeight.caption
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Max Daily Dose Card
            Card(
                shape = RoundedCornerShape(CornerRadius.card),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                border = BorderStroke(1.dp, BorderCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = StatusError,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Dose Máxima Diária",
                            fontSize = AppTextSize.body,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = medication.maxDailyDose,
                        fontSize = AppTextSize.caption,
                        color = TextSecondary,
                        lineHeight = AppLineHeight.caption
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Presentations
            Text(
                text = "Apresentações Disponíveis",
                fontSize = AppTextSize.body,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            medication.presentations.forEach { pres ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(GreenPrimary, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = pres, fontSize = AppTextSize.caption, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // What TO do (O que Fazer)
            Text(
                text = "O que Fazer",
                fontSize = AppTextSize.body,
                fontWeight = FontWeight.Bold,
                color = StatusSuccess
            )
            Spacer(modifier = Modifier.height(8.dp))
            medication.dos.forEach { doItem ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = StatusSuccess,
                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = doItem, fontSize = AppTextSize.caption, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // What NOT to do (O que Evitar)
            Text(
                text = "O que Evitar",
                fontSize = AppTextSize.body,
                fontWeight = FontWeight.Bold,
                color = StatusError
            )
            Spacer(modifier = Modifier.height(8.dp))
            medication.donts.forEach { dontItem ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = null,
                        tint = StatusError,
                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = dontItem, fontSize = AppTextSize.caption, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
