package cl.louaraya.macrame.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.louaraya.macrame.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

// =========================================================================
// COMPONENTES UI ARTESANALES PREMIUM — LOU ARAYA MACRAMÉ
// =========================================================================

/**
 * Botón principal artesanal con soporte de carga, icono y prevención de doble toque.
 */
@Composable
fun LouArayaBoton(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cargando: Boolean = false,
    icono: ImageVector? = null,
    colorFondo: Color = VerdeBosque,
    colorTexto: Color = TextoSobreOscuro,
    altura: Dp = 50.dp,
    forma: RoundedCornerShape = RoundedCornerShape(14.dp)
) {
    Button(
        onClick = { if (!cargando && enabled) onClick() },
        modifier = modifier
            .fillMaxWidth()
            .height(altura),
        enabled = enabled && !cargando,
        shape = forma,
        colors = ButtonDefaults.buttonColors(
            containerColor = colorFondo,
            contentColor = colorTexto,
            disabledContainerColor = colorFondo.copy(alpha = 0.45f),
            disabledContentColor = colorTexto.copy(alpha = 0.7f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 1.dp,
            pressedElevation = 3.dp,
            disabledElevation = 0.dp
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
    ) {
        if (cargando) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = colorTexto,
                strokeWidth = 2.2.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Procesando...",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icono != null) {
                    Icon(
                        imageVector = icono,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = texto,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp
                )
            }
        }
    }
}

/**
 * Botón secundario artesanal delineado o tonal.
 */
@Composable
fun LouArayaBotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icono: ImageVector? = null,
    colorBorde: Color = VerdeBosque,
    colorTexto: Color = VerdeBosque,
    colorFondo: Color = Color.Transparent,
    altura: Dp = 48.dp,
    forma: RoundedCornerShape = RoundedCornerShape(14.dp)
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(altura),
        enabled = enabled,
        shape = forma,
        border = BorderStroke(1.2.dp, if (enabled) colorBorde else colorBorde.copy(alpha = 0.35f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colorFondo,
            contentColor = colorTexto,
            disabledContentColor = colorTexto.copy(alpha = 0.4f)
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icono != null) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = texto,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Tarjeta artesanal de presentación con borde y sombra suave.
 */
@Composable
fun LouArayaCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    colorFondo: Color = CremaSuperficie,
    colorBorde: Color = BordeSuave,
    forma: RoundedCornerShape = RoundedCornerShape(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = forma,
        colors = CardDefaults.cardColors(containerColor = colorFondo),
        border = BorderStroke(1.dp, colorBorde),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

/**
 * Badge o pastilla de estado para pedidos y personalizaciones con color semántico.
 */
@Composable
fun EstadoBadge(
    estado: String,
    modifier: Modifier = Modifier
) {
    val (fondo, contenido, icono) = when (estado.trim().lowercase()) {
        "pendiente" -> Triple(TerracotaContenedor, TerracotaSobreContenedor, Icons.Default.HourglassEmpty)
        "confirmado", "en proceso", "en preparación" -> Triple(VerdeContenedor, VerdeSobreContenedor, Icons.Outlined.CheckCircle)
        "listo", "entregado" -> Triple(Color(0xFFE0F2F1), Color(0xFF004D40), Icons.Default.CheckCircle)
        "cancelado" -> Triple(Color(0xFFEEEEEE), Color(0xFF616161), Icons.Outlined.Close)
        else -> Triple(CremaContenedorBajo, TextoSecundario, Icons.Default.Info)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = fondo,
        border = BorderStroke(0.8.dp, contenido.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = contenido,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = estado,
                color = contenido,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Campo de texto con diseño artesanal, etiqueta clara y animación de error.
 */
@Composable
fun LouArayaTextField(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    error: String? = null,
    singleLine: Boolean = true,
    maxLineas: Int = if (singleLine) 1 else 4,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = if (error != null) ErrorArtesanal else TextoSecundario,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 5.dp)
        )
        OutlinedTextField(
            value = valor,
            onValueChange = onValorChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = if (placeholder.isNotEmpty()) { { Text(placeholder, color = TextoMuted) } } else null,
            singleLine = singleLine,
            maxLines = maxLineas,
            isError = error != null,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = VerdeBosque,
                unfocusedBorderColor = BordeSuave,
                errorBorderColor = ErrorArtesanal,
                focusedContainerColor = CremaSuperficie,
                unfocusedContainerColor = CremaSuperficie,
                disabledContainerColor = CremaSuperficieVariante,
                focusedTextColor = TextoPrincipal,
                unfocusedTextColor = TextoPrincipal
            )
        )
        AnimatedVisibility(
            visible = !error.isNullOrBlank(),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = error ?: "",
                color = ErrorArtesanal,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp)
            )
        }
    }
}

/**
 * Formateador de moneda en pesos chilenos ($ 12.990).
 */
@Composable
fun PriceTag(
    precio: Int,
    modifier: Modifier = Modifier,
    estilo: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium,
    color: Color = VerdeBosque
) {
    val formateador = remember {
        NumberFormat.getCurrencyInstance(Locale("es", "CL")).apply {
            maximumFractionDigits = 0
        }
    }
    Text(
        text = formateador.format(precio),
        style = estilo,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = modifier
    )
}

/**
 * Pantalla o sección de Estado Vacío profesional con estética artesanal.
 */
@Composable
fun EstadoVacio(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    textoAccion: String? = null,
    onAccion: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(CremaContenedorBajo),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = VerdeBosqueClaro,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = descripcion,
            style = MaterialTheme.typography.bodyMedium,
            color = TextoSecundario,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        if (textoAccion != null && onAccion != null) {
            Spacer(modifier = Modifier.height(18.dp))
            LouArayaBoton(
                texto = textoAccion,
                onClick = onAccion,
                modifier = Modifier.widthIn(max = 220.dp),
                altura = 44.dp
            )
        }
    }
}

/**
 * Diálogo de confirmación para acciones críticas (eliminar producto, cancelar pedido, salir).
 */
@Composable
fun DialogoConfirmacion(
    mostrar: Boolean,
    titulo: String,
    mensaje: String,
    textoConfirmar: String = "Confirmar",
    textoCancelar: String = "Cancelar",
    esDestructivo: Boolean = false,
    onConfirmar: () -> Unit,
    onDescartar: () -> Unit
) {
    if (mostrar) {
        AlertDialog(
            onDismissRequest = onDescartar,
            icon = {
                Icon(
                    imageVector = if (esDestructivo) Icons.Default.Warning else Icons.Default.Info,
                    contentDescription = null,
                    tint = if (esDestructivo) ErrorArtesanal else VerdeBosque
                )
            },
            title = {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
            },
            text = {
                Text(
                    text = mensaje,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (esDestructivo) ErrorArtesanal else VerdeBosque,
                        contentColor = TextoSobreOscuro
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(textoConfirmar, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDescartar,
                    colors = ButtonDefaults.textButtonColors(contentColor = TextoSecundario)
                ) {
                    Text(textoCancelar)
                }
            },
            shape = RoundedCornerShape(18.dp),
            containerColor = CremaSuperficie
        )
    }
}

/**
 * Indicador de carga sutil y artesanal.
 */
@Composable
fun IndicadorCarga(
    modifier: Modifier = Modifier,
    color: Color = VerdeBosque
) {
    Box(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(36.dp),
            color = color,
            strokeWidth = 3.dp
        )
    }
}
