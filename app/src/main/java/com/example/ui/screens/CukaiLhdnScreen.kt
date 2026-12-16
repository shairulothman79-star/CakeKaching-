package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.MalaysiaSalaryCalculator
import com.example.data.model.TaxReliefItem
import com.example.data.model.formatRm
import com.example.ui.viewmodel.CakeKachingDashboardData
import kotlin.math.max

@Composable
fun CukaiLhdnScreen(
    data: CakeKachingDashboardData,
    onAddTaxReceipt: (TaxReliefItem, Double) -> Unit,
    onBackToLaporan: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToLaporan() }

    val context = LocalContext.current
    val salaryBreakdown = remember(data.profile.grossSalary) {
        MalaysiaSalaryCalculator.calculate(data.profile.grossSalary)
    }
    val annualPcb = salaryBreakdown.pcb * 12.0
    val totalClaimedRelief = data.taxReliefs.sumOf { minOf(it.claimedAmount, it.maxAmount) }
    val estimatedActualTax = remember(data.profile.grossSalary, totalClaimedRelief) {
        val grossAnnual = data.profile.grossSalary * 12.0
        val chargeable = max(0.0, grossAnnual - 9000.0 - totalClaimedRelief)
        val rawTax = when {
            chargeable <= 5000.0 -> 0.0
            chargeable <= 20000.0 -> (chargeable - 5000.0) * 0.01
            chargeable <= 35000.0 -> 150.0 + (chargeable - 20000.0) * 0.03
            chargeable <= 50000.0 -> 600.0 + (chargeable - 35000.0) * 0.06
            chargeable <= 70000.0 -> 1500.0 + (chargeable - 50000.0) * 0.11
            chargeable <= 100000.0 -> 3700.0 + (chargeable - 70000.0) * 0.19
            else -> 9400.0 + (chargeable - 100000.0) * 0.25
        }
        rawTax
    }
    val taxDifference = annualPcb - estimatedActualTax

    var selectedReliefForReceipt by remember { mutableStateOf<TaxReliefItem?>(null) }
    var receiptAmountInput by remember { mutableStateOf("") }
    var showExportPreview by remember { mutableStateOf(false) }

    val exportCsvContent = remember(data.taxReliefs, annualPcb, estimatedActualTax) {
        buildString {
            appendLine("Ringkasan e-Filing Borang BE 2026 - CakeKaching!")
            appendLine("Jumlah Potongan PCB (2026),${formatRm(annualPcb)}")
            appendLine("Anggaran Cukai Sebenar,${formatRm(estimatedActualTax)}")
            appendLine("Anggaran Lebihan Bayaran,${formatRm(max(0.0, taxDifference))}")
            appendLine("")
            appendLine("Kategori Pelepasan,Jumlah Dituntut,Had Maksimum,Bilangan Resit")
            data.taxReliefs.forEach { r ->
                appendLine("\"${r.title}\",${formatRm(r.claimedAmount)},${formatRm(r.maxAmount)},${r.receiptCount}")
            }
        }
    }

    if (selectedReliefForReceipt != null) {
        val target = selectedReliefForReceipt!!
        AlertDialog(
            onDismissRequest = {
                selectedReliefForReceipt = null
                receiptAmountInput = ""
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text(
                    text = "Tambah Resit Pelepasan",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = target.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = receiptAmountInput,
                        onValueChange = { receiptAmountInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Jumlah Resit (RM)") },
                        placeholder = { Text("cth: 120.00") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = receiptAmountInput.toDoubleOrNull()
                        if (parsed != null && parsed > 0.0) {
                            onAddTaxReceipt(target, parsed)
                            selectedReliefForReceipt = null
                            receiptAmountInput = ""
                        }
                    }
                ) {
                    Text("Simpan Resit")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    selectedReliefForReceipt = null
                    receiptAmountInput = ""
                }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showExportPreview) {
        AlertDialog(
            onDismissRequest = { showExportPreview = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text(
                    text = "Ringkasan e-Filing (CSV)",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = exportCsvContent,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Ringkasan e-Filing Borang BE 2026 - CakeKaching!")
                            putExtra(Intent.EXTRA_TEXT, exportCsvContent)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Kongsi Ringkasan e-Filing"))
                        showExportPreview = false
                    }
                ) {
                    Text("Kongsi / Eksport")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportPreview = false }) {
                    Text("Tutup")
                }
            }
        )
    }

    val gayaHidup = data.taxReliefs.firstOrNull { it.categoryCode == "GAYA_HIDUP" }
    val gayaHidupRemaining = gayaHidup?.let { max(0.0, it.maxAmount - it.claimedAmount) } ?: 350.0

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Cukai LHDN",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Persediaan e-Filing Borang BE • Tahun Taksiran 2026",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1. PCB & Tax Status Summary Card
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Jumlah Potongan PCB (2026)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatRm(annualPcb),
                                    style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${formatRm(salaryBreakdown.pcb)} × 12 bulan",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Anggaran Cukai Sebenar",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatRm(estimatedActualTax),
                                style = MaterialTheme.typography.headlineSmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        val isRefund = taxDifference >= 0.0
                        val statusColor = if (isRefund) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary
                        Surface(
                            color = statusColor.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = if (isRefund) {
                                            "Anggaran Lebihan Bayaran: +${formatRm(taxDifference)}"
                                        } else {
                                            "Anggaran Baki Perlu Dibayar: ${formatRm(-taxDifference)}"
                                        },
                                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                        color = statusColor
                                    )
                                    Text(
                                        text = if (isRefund) "layak tuntut semula daripada LHDN" else "rekod lagi pelepasan untuk kurangkan cukai",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Export e-Filing Button
            item {
                Button(
                    onClick = { showExportPreview = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("export_efiling_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Eksport Ringkasan e-Filing (PDF/CSV)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // 3. Penjejak Pelepasan Cukai Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Penjejak Pelepasan Cukai",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = "${data.taxReliefs.size} daripada 5 kategori",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            items(data.taxReliefs, key = { it.id }) { relief ->
                TaxReliefCard(
                    relief = relief,
                    onClickAddReceipt = { selectedReliefForReceipt = relief }
                )
            }

            // 4. Tip Pelepasan Cukai AI
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Tip Pelepasan Cukai AI",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (gayaHidupRemaining > 0.0) {
                                    "Anda masih ada baki ${formatRm(gayaHidupRemaining, false)} untuk pelepasan Gaya Hidup sebelum 31 Disember 2026."
                                } else {
                                    "Tahniah! Pelepasan Gaya Hidup anda telah mencapai had maksimum RM 2,500."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaxReliefCard(
    relief: TaxReliefItem,
    onClickAddReceipt: () -> Unit
) {
    val (badgeBg, badgeText, barColor) = when (relief.statusTone) {
        "secondary" -> Triple(
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.secondary
        )
        "tertiary" -> Triple(
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.tertiaryContainer
        )
        else -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.primaryContainer
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClickAddReceipt() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = relief.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${formatRm(relief.claimedAmount, false)} / ${formatRm(relief.maxAmount, false)} (${String.format("%.0f", relief.progressPercent)}%)",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = badgeBg,
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = relief.statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeText
                        )
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Tambah resit",
                            tint = badgeText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { relief.progressFraction },
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
            )
        }
    }
}
