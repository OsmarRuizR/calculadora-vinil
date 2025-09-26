package com.example.test

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.example.test.ui.theme.HappyBirthDayTheme

// Constantes
const val AREA_VINIL_ADHESIVO = 6000.0
const val AREA_VINIL_TEXTIL = 5000.0
const val COEFICIENTE_PROFIT_INICIAL = 4

// Data class para presets
data class PrecioPreset(
    val nombre: String,
    val precioVinil: Double,
    val precioTransfer: Double
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HappyBirthDayTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculadoraVinilScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculadoraVinilScreen() {
    var precioVinil by remember { mutableStateOf("") }
    var precioTransfer by remember { mutableStateOf("") }
    var largo by remember { mutableStateOf("") }
    var ancho by remember { mutableStateOf("") }
    var areaVinil by remember { mutableStateOf(AREA_VINIL_ADHESIVO) }
    var coeficienteProfit by remember { mutableStateOf(COEFICIENTE_PROFIT_INICIAL) }
    var resultado by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    // Estados para presets
    var presets by remember { mutableStateOf(getDefaultPresets()) }
    var showPresetDialog by remember { mutableStateOf(false) }
    var presetName by remember { mutableStateOf("") }
    var presetToDelete by remember { mutableStateOf<PrecioPreset?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Título
        Text(
            text = "Calculadora de Vinil",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 20.dp),
            color = MaterialTheme.colorScheme.onBackground

        )

        // Tipo de vinil actual
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Text(
                text = "Tipo: ${if (areaVinil == AREA_VINIL_ADHESIVO) "Vinil Adhesivo 60x100 CM (6000CM2)" else "Vinil Textil (5000 cm²)"}",
                modifier = Modifier.padding(10.dp),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Sección de Presets
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "💾 Lista de precios ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    FilledTonalIconButton(
                        onClick = { showPresetDialog = true },
                        enabled = precioVinil.isNotEmpty() && precioTransfer.isNotEmpty()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Guardar preset")
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (presets.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(presets) { preset ->
                            PresetChip(
                                preset = preset,
                                onSelectPreset = {
                                    precioVinil = preset.precioVinil.toString()
                                    precioTransfer = preset.precioTransfer.toString()
                                    resultado = ""
                                    isError = false
                                },
                                onDeletePreset = {
                                    presetToDelete = preset
                                }
                            )
                        }
                    }
                } else {
                    Text(
                        text = "No hay productos guardados. Ingresa precios y guárdalos como acceso directo.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // Precios de materiales
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Entrada precio vinil
            OutlinedTextField(
                value = precioVinil,
                onValueChange = {
                    precioVinil = it
                    isError = false
                    resultado = ""
                },
                label = { Text("Vinil (\$XM)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                isError = isError && precioVinil.isEmpty()
            )

            // Entrada precio transfer
            OutlinedTextField(
                value = precioTransfer,
                onValueChange = {
                    precioTransfer = it
                    isError = false
                    resultado = ""
                },
                label = { Text("Transfer (\$XM)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                isError = isError && precioTransfer.isEmpty()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Dimensiones del proyecto
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Largo
            OutlinedTextField(
                value = largo,
                onValueChange = {
                    largo = it
                    isError = false
                    resultado = ""
                },
                label = { Text("Largo (CM)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                isError = isError && largo.isEmpty()
            )

            // Ancho
            OutlinedTextField(
                value = ancho,
                onValueChange = {
                    ancho = it
                    isError = false
                    resultado = ""
                },
                label = { Text("Ancho (CM)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
                isError = isError && ancho.isEmpty()
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Control de ganancia mejorado
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {

            Column(
                modifier = Modifier.padding(12.dp).fillMaxWidth() ,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "💰 Ajuste de beneficio",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Indicador visual de ganancia


                Spacer(modifier = Modifier.height(2.dp))

                // Porcentaje de ganancia
//                Text(
//                    text = "${(coeficienteProfit - 1) * 100}% de beneficio",
//                    fontSize = 14.sp,
//                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
//                )


                // Controles con iconos y mejor diseño
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledIconButton(
                        onClick = { if (coeficienteProfit > 1) coeficienteProfit-- },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("−", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }

                    // Preset buttons
//                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
//                        listOf(3, 4, 5).forEach { preset ->
//                            AssistChip(
//                                onClick = { coeficienteProfit = preset },
//                                label = { Text("${preset}x") },
//                                colors = AssistChipDefaults.assistChipColors(
//                                    containerColor = if (coeficienteProfit == preset)
//                                        MaterialTheme.colorScheme.tertiary
//                                    else
//                                        MaterialTheme.colorScheme.surfaceVariant,
//                                    labelColor = if (coeficienteProfit == preset)
//                                        MaterialTheme.colorScheme.onTertiary
//                                    else
//                                        MaterialTheme.colorScheme.onSurfaceVariant
//                                ),
//                                modifier = Modifier.height(32.dp)
//                            )
//                        }
//                    }
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    {
                        Text(
                            text = "${coeficienteProfit}x",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                    FilledIconButton(
                        onClick = { coeficienteProfit++ },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary
                        )
                    ) {
                        Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Información adicional
                Text(
                    text = "Ajusta segun dificultad y tiempo requerido",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Botones principales
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    try {
                        if (precioVinil.isEmpty() || precioTransfer.isEmpty() ||
                            largo.isEmpty() || ancho.isEmpty()) {
                            isError = true
                            resultado = "Error: Completa todos los campos"
                            return@Button
                        }

                        val vVinil = precioVinil.toDouble()
                        val vTransfer = precioTransfer.toDouble()
                        val vLargo = largo.toDouble()
                        val vAncho = ancho.toDouble()

                        if (vVinil < 0 || vTransfer < 0 || vLargo <= 0 || vAncho <= 0) {
                            isError = true
                            resultado = "Error: Los valores deben ser positivos"
                        } else {
                            val precioBruto = vVinil + vTransfer
                            val precioCm2 = precioBruto / areaVinil
                            val area = vLargo * vAncho
                            val costo = precioCm2 * area * coeficienteProfit
                            val costoMaterial = precioCm2 * area

                            resultado = """
                                📏 Área del proyecto: %.2f cm²
                                💰 Precio sugerido total: $%.2f
                                📊 Beneficio por trabajo: $%.2f
                            """.trimIndent().format(area, costo, costo - costoMaterial)

                            // Limpiar dimensiones para siguiente cálculo
                            largo = ""
                            ancho = ""
                            isError = false
                        }
                    } catch (e: NumberFormatException) {
                        isError = true
                        resultado = "Error: Ingresa solo valores numéricos válidos"
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Calcular")
            }

            OutlinedButton(
                onClick = {
                    areaVinil = if (areaVinil == AREA_VINIL_ADHESIVO) {
                        AREA_VINIL_TEXTIL
                    } else {
                        AREA_VINIL_ADHESIVO
                    }
                    resultado = ""
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    if (areaVinil == AREA_VINIL_ADHESIVO) "→ Textil" else "→ Adhesivo",
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Resultado
        if (resultado.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isError)
                        MaterialTheme.colorScheme.errorContainer
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text(
                    text = resultado,
                    modifier = Modifier.padding(16.dp),
                    fontSize = if (isError) 14.sp else 16.sp,
                    color = if (isError)
                        MaterialTheme.colorScheme.onErrorContainer
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = if (isError) TextAlign.Center else TextAlign.Start,
                    fontWeight = if (!isError) FontWeight.Medium else FontWeight.Normal
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botón para limpiar todo
        if (precioVinil.isNotEmpty() || precioTransfer.isNotEmpty() ||
            largo.isNotEmpty() || ancho.isNotEmpty() || resultado.isNotEmpty()) {
            TextButton(
                onClick = {
                    precioVinil = ""
                    precioTransfer = ""
                    largo = ""
                    ancho = ""
                    resultado = ""
                    isError = false
                    coeficienteProfit = COEFICIENTE_PROFIT_INICIAL
                    areaVinil = AREA_VINIL_ADHESIVO
                }
            ) {
                Text("Limpiar todo")
            }
        }
    }

    // Dialog para guardar preset
    if (showPresetDialog) {
        AlertDialog(
            onDismissRequest = { showPresetDialog = false },
            title = { Text("💾 Guardar Preset") },
            text = {
                Column {
                    Text("Guarda estos precios con un nombre:")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Vinil: $${precioVinil} MXN/m", fontSize = 14.sp)
                    Text("• Transfer: $${precioTransfer} MXN/m", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = presetName,
                        onValueChange = { presetName = it },
                        label = { Text("Nombre del preset") },
                        placeholder = { Text("Ej: Precios Enero 2024") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (presetName.isNotEmpty()) {
                            val newPreset = PrecioPreset(
                                nombre = presetName,
                                precioVinil = precioVinil.toDoubleOrNull() ?: 0.0,
                                precioTransfer = precioTransfer.toDoubleOrNull() ?: 0.0
                            )
                            presets = presets + newPreset
                            presetName = ""
                            showPresetDialog = false
                        }
                    },
                    enabled = presetName.isNotEmpty()
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPresetDialog = false
                        presetName = ""
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Dialog de confirmación para eliminar preset
    presetToDelete?.let { preset ->
        AlertDialog(
            onDismissRequest = { presetToDelete = null },
            title = { Text("🗑️ Eliminar Preset") },
            text = { Text("¿Estás seguro de eliminar \"${preset.nombre}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        presets = presets.filter { it != preset }
                        presetToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { presetToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun PresetChip(
    preset: PrecioPreset,
    onSelectPreset: () -> Unit,
    onDeletePreset: () -> Unit
) {
    Card(
        onClick = onSelectPreset,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.width(160.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = preset.nombre,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDeletePreset,
                    modifier = Modifier.size(16.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Eliminar",
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row (
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.CenterVertically

            ) {
            Text(
                text = "V: ${preset.precioVinil}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Text(
                text = "T: ${preset.precioTransfer}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            ) }
        }
    }
}

// Función para obtener presets por defecto
fun getDefaultPresets(): List<PrecioPreset> {
    return listOf(
        PrecioPreset("Vinil Básico", 45.0, 40.0),
//        PrecioPreset("Precios Premium", 65.0, 50.0),
//        PrecioPreset("Promoción", 40.0, 30.0)
    )
}
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showBackground = true)
@Composable
fun PreviewCalculadoraVinil() {
    HappyBirthDayTheme {
        CalculadoraVinilScreen()
    }
}