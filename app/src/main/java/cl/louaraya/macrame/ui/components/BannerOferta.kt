package cl.louaraya.macrame.ui.components

import cl.louaraya.macrame.R
import cl.louaraya.macrame.model.*
import cl.louaraya.macrame.viewmodel.*
import cl.louaraya.macrame.ui.screens.*
import cl.louaraya.macrame.ui.theme.*
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** Aviso emergente descartable de ofertas relámpago con estética artesanal. */
@Composable
fun BannerOfertaCatalogo(onVerOferta: (String) -> Unit = {}) {
    val context = LocalContext.current
    val promociones: PromocionesViewModel = viewModel()
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var ofertas by remember { mutableStateOf(promociones.activas()) }
    var ultimaDescartada by rememberSaveable { mutableLongStateOf(-1L) }

    LaunchedEffect(Unit) {
        while (true) {
            ahora = System.currentTimeMillis()
            ofertas = promociones.activas(ahora)
            delay(1000L)
        }
    }

    val oferta = ofertas.firstOrNull { it.id != ultimaDescartada } ?: return
    val restante = ((oferta.finMillis - ahora).coerceAtLeast(0L)) / 1000L
    if (restante <= 0L) return

    val animacion = rememberInfiniteTransition(label = "brilloPromocion")
    val brillo by animacion.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
        label = "brillo"
    )

    AlertDialog(
        onDismissRequest = { ultimaDescartada = oferta.id },
        shape = RoundedCornerShape(22.dp),
        containerColor = CremaSuperficie,
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "✦ ¡PROMOCIÓN ESPECIAL! ✦",
                    color = Terracota,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.alpha(brillo)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = oferta.titulo,
                    color = VerdeBosque,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = oferta.mensaje,
                    color = TextoSecundario,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Válida por tiempo limitado:",
                    color = VerdeBosque,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TiempoOferta(restante / 86400L, "DÍAS", Modifier.weight(1f))
                    TiempoOferta((restante % 86400L) / 3600L, "HORAS", Modifier.weight(1f))
                    TiempoOferta((restante % 3600L) / 60L, "MIN", Modifier.weight(1f))
                    TiempoOferta(restante % 60L, "SEG", Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            LouArayaBoton(
                texto = "Ver colección",
                onClick = {
                    ultimaDescartada = oferta.id
                    onVerOferta(oferta.tipo)
                },
                colorFondo = VerdeBosque,
                altura = 42.dp,
                forma = RoundedCornerShape(10.dp)
            )
        },
        dismissButton = {
            TextButton(onClick = { ultimaDescartada = oferta.id }) {
                Text("Descartar", color = TextoMuted)
            }
        }
    )
}

@Composable
private fun TiempoOferta(valor: Long, unidad: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(VerdeBosque, RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = valor.toString().padStart(2, '0'),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Text(
            text = unidad,
            color = BeigeAcento,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
