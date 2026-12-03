package cl.louaraya.macrame.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.louaraya.macrame.R
import cl.louaraya.macrame.ui.theme.*

@Composable
fun PantallaBienvenida(
    onComenzar: () -> Unit,
    onIniciarSesion: () -> Unit
) {
    var mostrarCreditos by remember { mutableStateOf(false) }
    if (mostrarCreditos) {
        AlertDialog(
            onDismissRequest = { mostrarCreditos = false },
            title = { Text("Equipo de desarrollo · Duoc UC") },
            text = { Text(stringResource(R.string.creditos_equipo), modifier = Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = { TextButton(onClick = { mostrarCreditos = false }) { Text("Cerrar") } }
        )
    }
    val entrada = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) { entrada.animateTo(1f, tween(1000)) }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(R.drawable.fondo_bienvenida),
            contentDescription = "Decoración artesanal de macramé",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.38f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            Column(
                modifier = Modifier.graphicsLayer {
                    scaleX = entrada.value
                    scaleY = entrada.value
                    alpha = entrada.value
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.la_mandala),
                    contentDescription = "Logo Lou Araya",
                    modifier = Modifier.size(110.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "LOU ARAYA",
                    fontSize = 35.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 4.sp,
                    color = Color.White
                )

                Text(
                    text = "M A C R A M É",
                    fontSize = 14.sp,
                    letterSpacing = 2.sp,
                    color = BeigeAcento
                )

                Spacer(modifier = Modifier.height(50.dp))

                Text(
                    text = "Diseños que inspiran\ndecoración única",
                    fontSize = 23.sp,
                    lineHeight = 31.sp,
                    textAlign = TextAlign.Center,
                    color = Color.White,
                    fontWeight = FontWeight.Normal
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onComenzar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = VerdeBosque
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = "Comenzar",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "¿Ya tienes una cuenta? ",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )

                    Text(
                        text = "Iniciar sesión",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BeigeAcento,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable { onIniciarSesion() }
                    )
                }
                TextButton(onClick = { mostrarCreditos = true }) {
                    Text("Créditos del equipo", color = Color.White)
                }
            }
        }
    }
}
