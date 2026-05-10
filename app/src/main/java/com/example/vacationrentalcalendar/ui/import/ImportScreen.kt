package com.example.vacationrentalcalendar.ui.import

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vacationrentalcalendar.viewmodel.ImportStatus
import com.example.vacationrentalcalendar.viewmodel.ImportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(
    viewModel: ImportViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val importStatus by viewModel.importStatus.observeAsState()
    val successMessage by viewModel.successMessage.observeAsState("")
    val errorMessage by viewModel.errorMessage.observeAsState("")

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            inputStream?.let { stream ->
                viewModel.importFromCSV(stream)
            }
        }
    }

    val icsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            inputStream?.let { stream ->
                viewModel.importFromICS(stream)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Barra superior
        TopAppBar(
            title = { Text("Importar Reservas") },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Atrás")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Top
        ) {
            // Encabezado
            Text(
                text = "Sincroniza tus reservas de Booking",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Instrucciones
            InstructionsCard()

            Spacer(modifier = Modifier.height(24.dp))

            // Botones de importación
            Text(
                text = "Selecciona formato de archivo",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Botón CSV
            Button(
                onClick = { csvLauncher.launch("text/csv") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = importStatus != ImportStatus.PROCESSING
            ) {
                Text("📁 Importar CSV", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Botón ICS
            Button(
                onClick = { icsLauncher.launch("text/calendar") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = importStatus != ImportStatus.PROCESSING
            ) {
                Text("📅 Importar ICS", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Estado de importación
            when (importStatus) {
                ImportStatus.PROCESSING -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Procesando importación...",
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                ImportStatus.SUCCESS -> {
                    SuccessCard(successMessage) {
                        viewModel.resetStatus()
                        onBackClick()
                    }
                }
                ImportStatus.ERROR -> {
                    ErrorCard(errorMessage) {
                        viewModel.resetStatus()
                    }
                }
                null -> {}
            }
        }
    }
}

@Composable
fun InstructionsCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    Icons.Filled.Info,
                    contentDescription = "Información",
                    modifier = Modifier.padding(end = 8.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Instrucciones",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Text(
                text = """1. Ve a tu panel de Booking
2. Selecciona tu propiedad
3. Exporta reservas en CSV o ICS
4. Toca el botón correspondiente
5. Selecciona el archivo descargado
6. Las reservas se importarán automáticamente""",
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun SuccessCard(message: String, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color(0xFFE8F5E9),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = "Éxito",
                    modifier = Modifier.padding(end = 8.dp),
                    tint = Color(0xFF4CAF50)
                )
                Text(
                    text = "¡Importación Exitosa!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF2E7D32)
                )
            }
            Text(
                text = message,
                fontSize = 13.sp,
                color = Color(0xFF2E7D32),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver al Calendario")
            }
        }
    }
}

@Composable
fun ErrorCard(message: String, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color(0xFFFFEBEE),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Error",
                    modifier = Modifier.padding(end = 8.dp),
                    tint = Color(0xFFC62828)
                )
                Text(
                    text = "Error en la Importación",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFFC62828)
                )
            }
            Text(
                text = message,
                fontSize = 13.sp,
                color = Color(0xFFC62828),
                modifier = Modifier.padding(bottom = 12.dp)
            )
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar")
            }
        }
    }
}
