package cl.louaraya.macrame.ui.screens

import cl.louaraya.macrame.R
import cl.louaraya.macrame.model.*
import cl.louaraya.macrame.viewmodel.*
import cl.louaraya.macrame.ui.components.*
import cl.louaraya.macrame.ui.theme.*
import androidx.lifecycle.viewmodel.compose.viewModel

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.util.Locale

@Composable
fun FormularioSolicitud(
    producto: ProductoLocal,
    correo: String,
    onCerrar: () -> Unit,
    onCreada: () -> Unit,
    existente: SolicitudLocal? = null
) {
    val context = LocalContext.current
    val repo: SolicitudesViewModel = viewModel()
    var cantidad by rememberSaveable { mutableStateOf(existente?.unidades?.toString() ?: "1") }
    var fecha by rememberSaveable { mutableStateOf(existente?.fecha ?: "") }
    var comentario by rememberSaveable { mutableStateOf(existente?.comentario ?: "") }
    var personalizada by rememberSaveable { mutableStateOf(existente?.personalizada ?: false) }
    var color by rememberSaveable { mutableStateOf(existente?.color ?: "Original") }
    var material by rememberSaveable { mutableStateOf(existente?.material ?: "Original") }
    var filtroMaterial by rememberSaveable { mutableStateOf("") }
    var revisar by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }

    if (!revisar) {
        AlertDialog(
            onDismissRequest = onCerrar,
            shape = RoundedCornerShape(20.dp),
            containerColor = CremaSuperficie,
            title = {
                Text(
                    text = if (existente == null) "Solicitar ${producto.nombre}" else "Editar encargo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CremaContenedorBajo,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(10.dp)) {
                            Text("Disponibilidad en taller: ${producto.stock} unidades", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text("Cuenta solicitante: $correo", style = MaterialTheme.typography.labelSmall, color = TextoSecundario)
                        }
                    }

                    OutlinedTextField(
                        value = cantidad,
                        onValueChange = { cantidad = it.filter(Char::isDigit) },
                        label = { Text("Cantidad de piezas") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedButton(
                        onClick = {
                            val hoy = LocalDate.now()
                            DatePickerDialog(
                                context,
                                { _, ano, mes, dia ->
                                    fecha = String.format(Locale.ROOT, "%02d/%02d/%04d", dia, mes + 1, ano)
                                },
                                hoy.year, hoy.monthValue - 1, hoy.dayOfMonth
                            ).apply {
                                datePicker.minDate = System.currentTimeMillis() - 1000
                            }.show()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.CalendarToday, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (fecha.isEmpty()) "Seleccionar fecha requerida" else "Fecha: $fecha")
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Switch(
                            checked = personalizada,
                            onCheckedChange = { personalizada = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = VerdeBosque, checkedTrackColor = VerdeContenedor)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Quiero personalizar mi encargo", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    }

                    if (!personalizada) {
                        Text(
                            "Se respetarán el color y material originales definidos por el taller.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoSecundario
                        )
                    } else {
                        Text("Paleta de colores sugerida · Seleccionado: $color", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        val paleta = listOf(
                            "Original" to Color(0xFFD6C6A8),
                            "Crudo" to Color(0xFFF0E5CF),
                            "Blanco" to Color.White,
                            "Beige" to Color(0xFFD2B48C),
                            "Terracota" to Terracota,
                            "Verde Bosque" to VerdeBosque,
                            "Negro" to Color(0xFF222222)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(paleta) { (nombre, tono) ->
                                FilterChip(
                                    selected = color == nombre,
                                    onClick = { color = nombre },
                                    label = { Text(nombre, style = MaterialTheme.typography.labelSmall) },
                                    leadingIcon = { Box(Modifier.size(16.dp).background(tono, CircleShape)) },
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }

                        Text("Fibra o material seleccionado: $material", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        val materiales = (listOf("Original", producto.material, "Algodón natural", "Algodón reciclado", "Yute", "Algodón y madera")).distinct()
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(materiales) { opcion ->
                                FilterChip(
                                    selected = material == opcion,
                                    onClick = { material = opcion },
                                    label = { Text(opcion, style = MaterialTheme.typography.labelSmall) },
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = comentario,
                        onValueChange = { comentario = it.take(500) },
                        label = { Text("Comentario o referencia (opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (error.isNotEmpty()) {
                        Text(error, color = ErrorArtesanal, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                LouArayaBoton(
                    texto = "Revisar encargo",
                    onClick = {
                        error = when {
                            (cantidad.toIntOrNull() ?: 0) !in 1..producto.stock -> "Ingresa una cantidad entre 1 y ${producto.stock}."
                            !cl.louaraya.macrame.repository.fechaSolicitudValida(fecha) -> "Selecciona una fecha válida desde hoy."
                            else -> ""
                        }
                        if (error.isEmpty()) revisar = true
                    },
                    altura = 42.dp,
                    forma = RoundedCornerShape(10.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = onCerrar) { Text("Cancelar", color = TextoSecundario) }
            }
        )
    }

    if (revisar) {
        AlertDialog(
            onDismissRequest = { revisar = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = CremaSuperficie,
            title = {
                Text(
                    text = "Confirmar detalles del encargo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("${producto.nombre} · $cantidad unidad(es)", fontWeight = FontWeight.Bold, color = VerdeBosque)
                    Text("Fecha estimada: $fecha", style = MaterialTheme.typography.bodySmall)
                    Text(
                        if (personalizada) "Personalizado: Color $color · Material $material" else "Diseño original de catálogo",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario
                    )
                    if (comentario.isNotBlank()) {
                        Text("Nota: $comentario", style = MaterialTheme.typography.bodySmall)
                    }
                    Divider(color = BordeSuave)
                    Text(
                        "Se registrará en estado 'Pendiente'. Se reservará el stock cuando el artesano confirme la orden.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextoSecundario
                    )
                    if (error.isNotEmpty()) Text(error, color = ErrorArtesanal)
                }
            },
            confirmButton = {
                LouArayaBoton(
                    texto = "Confirmar solicitud",
                    onClick = {
                        if (existente != null) {
                            error = "El servidor no permite editar solicitudes existentes."
                        } else {
                            enviando = true
                            repo.crear(producto.id, cantidad.toIntOrNull() ?: 1, fecha, comentario, personalizada, color, material) { resultado ->
                                enviando = false
                                if (resultado == null) onCreada() else error = resultado
                            }
                        }
                    },
                    cargando = enviando,
                    altura = 42.dp,
                    forma = RoundedCornerShape(10.dp)
                )
            },
            dismissButton = {
                TextButton(onClick = { revisar = false }) { Text("Volver a editar", color = TextoSecundario) }
            }
        )
    }
}

@Composable
fun PantallaSolicitudes(
    onVolver: () -> Unit,
    correoCliente: String? = null,
    administrador: Boolean = false
) {
    val context = LocalContext.current
    val repo: SolicitudesViewModel = viewModel()
    val solicitudes by repo.solicitudesFlow.collectAsState()
    val isSyncing by repo.isSyncing.collectAsState()
    val isOffline by repo.isOffline.collectAsState()

    var filtro by rememberSaveable { mutableStateOf("Todas") }
    var editar by remember { mutableStateOf<SolicitudLocal?>(null) }
    var seleccionada by remember { mutableStateOf<SolicitudLocal?>(null) }
    var error by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }

    val visibles = solicitudes.filter {
        (administrador || (correoCliente != null && it.correo.equals(correoCliente, true))) &&
                (filtro == "Todas" || it.estado.equals(filtro, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CremaFondo)
            .safeDrawingPadding()
            .padding(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            TextButton(
                onClick = onVolver,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text("‹ Volver", style = MaterialTheme.typography.bodyLarge, color = VerdeBosque, fontWeight = FontWeight.SemiBold)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isOffline) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TerracotaContenedor,
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Text(
                            text = "Modo Local",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = TerracotaSobreContenedor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                IconButton(onClick = { repo.refrescar() }) {
                    Icon(
                        imageVector = Icons.Outlined.Sync,
                        contentDescription = "Sincronizar",
                        tint = if (isSyncing) Terracota else VerdeBosque
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = if (administrador) "Gestión de Solicitudes y Encargos" else "Mis Solicitudes y Pedidos",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = TextoPrincipal
        )
        Text(
            text = if (administrador) "Supervisa estados de elaboración, confirma órdenes y actualiza stock." else "Sigue en tiempo real el estado de confección de tus piezas tejidas.",
            style = MaterialTheme.typography.bodySmall,
            color = TextoSecundario,
            modifier = Modifier.padding(top = 2.dp)
        )

        Spacer(Modifier.height(14.dp))

        // Filtro por Estado
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(listOf("Todas", "Pendiente", "Confirmado", "En preparación", "Entregado", "Cancelado")) { estado ->
                val sel = estado == filtro
                FilterChip(
                    selected = sel,
                    onClick = { filtro = estado },
                    label = { Text(estado, style = MaterialTheme.typography.labelSmall) },
                    shape = RoundedCornerShape(10.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VerdeBosque,
                        selectedLabelColor = Color.White,
                        containerColor = CremaSuperficie,
                        labelColor = TextoPrincipal
                    )
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        if (visibles.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                EstadoVacio(
                    titulo = "Sin solicitudes en esta lista",
                    descripcion = if (administrador) "No hay solicitudes pendientes ni confirmadas bajo este filtro." else "Aún no has enviado solicitudes de confección.",
                    icono = Icons.Outlined.ShoppingBag
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(visibles, key = { it.id }) { solicitud ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CremaSuperficie),
                        border = BorderStroke(1.dp, BordeSuave),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = solicitud.producto,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextoPrincipal,
                                    modifier = Modifier.weight(1f)
                                )
                                EstadoBadge(estado = solicitud.estado)
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Código: ${solicitud.codigo}", style = MaterialTheme.typography.labelSmall, color = TextoMuted)
                                Text("•  ${solicitud.unidades} unidad(es)", style = MaterialTheme.typography.labelSmall, color = VerdeBosque, fontWeight = FontWeight.SemiBold)
                                Text("•  Fecha: ${solicitud.fecha}", style = MaterialTheme.typography.labelSmall, color = TextoSecundario)
                            }

                            if (administrador) {
                                Text(
                                    text = "Cliente: ${solicitud.correo}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Terracota,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Text(
                                text = if (solicitud.personalizada) "Personalizado: Color ${solicitud.color} · Fibra ${solicitud.material}" else "Diseño original de catálogo",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (solicitud.personalizada) VerdeBosque else TextoSecundario,
                                fontWeight = if (solicitud.personalizada) FontWeight.Medium else FontWeight.Normal
                            )

                            if (solicitud.comentario.isNotBlank()) {
                                Text(
                                    text = "\"${solicitud.comentario}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextoSecundario
                                )
                            }

                            // Botones de acción contextual
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                if (administrador && solicitud.estado in listOf("Pendiente", "Confirmado", "En preparación")) {
                                    Button(
                                        onClick = { seleccionada = solicitud; error = "" },
                                        colors = ButtonDefaults.buttonColors(containerColor = VerdeBosque),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Actualizar estado", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editar?.let { s ->
        val producto = cl.louaraya.macrame.repository.AlmacenLocal(context).productos().firstOrNull { it.id == s.productoId }
        if (producto != null) {
            FormularioSolicitud(
                producto = producto,
                correo = correoCliente ?: "",
                onCerrar = { editar = null },
                onCreada = {
                    editar = null
                    repo.refrescar()
                },
                existente = s
            )
        }
    }

    seleccionada?.let { s ->
        AlertDialog(
            onDismissRequest = { seleccionada = null },
            shape = RoundedCornerShape(20.dp),
            containerColor = CremaSuperficie,
            title = {
                Text(
                    text = "Actualizar estado de pedido",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.producto, fontWeight = FontWeight.SemiBold, color = VerdeBosque)
                    Text(
                        "Confirmar reserva el stock de inmediato. Cancelar una solicitud confirmada restituye el stock al inventario.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoSecundario
                    )
                    Spacer(Modifier.height(6.dp))
                    val opciones = if (s.estado.equals("Pendiente", ignoreCase = true)) {
                        listOf("Confirmado", "Cancelado")
                    } else {
                        listOf("En preparación", "Entregado", "Cancelado")
                    }

                    opciones.forEach { nuevo ->
                        Button(
                            enabled = !enviando,
                            onClick = {
                                enviando = true
                                repo.cambiarEstado(s.id, nuevo) { resultado ->
                                    enviando = false
                                    if (resultado == null) { seleccionada = null; repo.refrescar() }
                                    else error = resultado
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (nuevo == "Cancelado") ErrorArtesanal else VerdeBosque
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(nuevo)
                        }
                    }

                    if (error.isNotEmpty()) {
                        Text(error, color = ErrorArtesanal, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { seleccionada = null }) { Text("Cerrar", color = TextoSecundario) }
            }
        )
    }
}
