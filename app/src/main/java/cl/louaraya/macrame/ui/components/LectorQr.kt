package cl.louaraya.macrame.ui.components

import cl.louaraya.macrame.R
import cl.louaraya.macrame.model.*
import cl.louaraya.macrame.viewmodel.*
import cl.louaraya.macrame.ui.screens.*
import cl.louaraya.macrame.ui.theme.*

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

// Solo reconoce códigos del catálogo; no abre enlaces recibidos por QR.
fun codigoDesdeQr(texto: String): String? {
    val limpio = texto.trim().removePrefix("LOUARAYA:").uppercase(java.util.Locale.ROOT)
    return limpio.takeIf { it.matches(Regex("MAC-[0-9]{3,10}")) }
}

@Composable
fun BotonLectorQr(onResultado: (String) -> Unit) {
    val context = LocalContext.current
    val resultadoActual by rememberUpdatedState(onResultado)
    val lector = rememberLauncherForActivityResult(ScanContract()) { resultado ->
        resultado.contents?.let { resultadoActual(it) }
    }

    fun abrir() {
        try {
            lector.launch(
                ScanOptions()
                    .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                    .setPrompt("Apunta la cámara al código QR de una pieza Lou Araya")
                    .setBeepEnabled(false)
                    .setOrientationLocked(false)
            )
        } catch (_: Exception) {
            Toast.makeText(context, "No se pudo abrir la cámara para escanear", Toast.LENGTH_LONG).show()
        }
    }

    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) abrir() else Toast.makeText(context, "Permite el acceso a la cámara en Ajustes para leer códigos QR", Toast.LENGTH_LONG).show()
    }

    OutlinedButton(
        onClick = {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                abrir()
            } else {
                permiso.launch(Manifest.permission.CAMERA)
            }
        },
        modifier = Modifier.fillMaxWidth().height(46.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = VerdeBosque,
            containerColor = CremaSuperficie
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, VerdeBosque.copy(alpha = 0.4f))
    ) {
        Icon(
            imageVector = Icons.Outlined.QrCodeScanner,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = VerdeBosque
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Escanear QR de producto",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun DialogoQr(producto: ProductoLocal, onCerrar: () -> Unit) {
    val bitmap = remember(producto.codigo) {
        BarcodeEncoder().encodeBitmap("LOUARAYA:${producto.codigo}", BarcodeFormat.QR_CODE, 512, 512).asImageBitmap()
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        shape = RoundedCornerShape(20.dp),
        containerColor = CremaSuperficie,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = producto.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Código de Taller: ${producto.codigo}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Terracota,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = "QR de ${producto.codigo}",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Apunta con otro dispositivo desde el lector del catálogo para abrir su ficha al instante.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoSecundario,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            LouArayaBoton(
                texto = "Cerrar",
                onClick = onCerrar,
                altura = 42.dp,
                forma = RoundedCornerShape(10.dp)
            )
        }
    )
}
