package cl.louaraya.macrame.ui.screens

import cl.louaraya.macrame.R
import cl.louaraya.macrame.model.*
import cl.louaraya.macrame.viewmodel.*
import cl.louaraya.macrame.ui.components.*
import cl.louaraya.macrame.ui.theme.*

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast

private val categoriasCatalogo = listOf("Todas", "Matrimonios", "Festivales", "Hogar", "Viajes")

@Composable
fun PantallaCatalogo(
    almacen: TiendaViewModel,
    onInicio: () -> Unit,
    onPerfil: () -> Unit,
    correoCliente: String?,
    onSolicitudes: () -> Unit,
    onMapa: () -> Unit,
    mostrarFavoritos: Boolean = false,
    onNotificaciones: () -> Unit = {}
) {
    val context = LocalContext.current
    var solicitar by remember { mutableStateOf<ProductoLocal?>(null) }
    var productoQr by remember { mutableStateOf<ProductoLocal?>(null) }
    val productosRemotos by almacen.productosFlow.collectAsState()
    val favoritosRemotos by almacen.favoritosFlow.collectAsState()
    val productosCatalogo = productosRemotos.sortedBy { it.id }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var categoriaSeleccionada by rememberSaveable { mutableStateOf(if (mostrarFavoritos) "Todas" else almacen.categoriaInicio) }
    var soloFavoritos by rememberSaveable { mutableStateOf(mostrarFavoritos) }
    val favoritos = favoritosRemotos
    var productoDetalle by remember { mutableStateOf<ProductoLocal?>(null) }
    var material by rememberSaveable { mutableStateOf("Todos") }

    val visibles = productosCatalogo.filter { producto ->
        val categoriaOk = categoriaSeleccionada == "Todas" || producto.categoria == categoriaSeleccionada
        val textoOk = producto.nombre.contains(busqueda, ignoreCase = true) ||
                producto.material.contains(busqueda, ignoreCase = true) ||
                producto.codigo.contains(busqueda, ignoreCase = true)
        (material == "Todos" || producto.material == material) && categoriaOk && textoOk && (!soloFavoritos || producto.id in favoritos)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CremaFondo)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = if (soloFavoritos) "Mis Favoritos" else "Catálogo Artesanal",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )
                    Text(
                        text = if (soloFavoritos) "Piezas guardadas en tu lista de deseos" else "Piezas tejidas a mano para cada rincón especial",
                        color = TextoSecundario,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (soloFavoritos) {
                    FilledTonalButton(
                        onClick = { soloFavoritos = false },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Ver todo", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Buscador con diseño artesanal
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Buscar por nombre, código o material...", color = TextoMuted, style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Buscar",
                        tint = VerdeBosque,
                        modifier = Modifier.size(22.dp)
                    )
                },
                trailingIcon = {
                    if (busqueda.isNotEmpty()) {
                        IconButton(onClick = { busqueda = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Limpiar", tint = TextoMuted)
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VerdeBosque,
                    unfocusedBorderColor = BordeSuave,
                    focusedContainerColor = CremaSuperficie,
                    unfocusedContainerColor = CremaSuperficie,
                    focusedTextColor = TextoPrincipal,
                    unfocusedTextColor = TextoPrincipal
                )
            )

            Spacer(Modifier.height(8.dp))

            // Lector QR del taller
            BotonLectorQr { valor ->
                val codigo = codigoDesdeQr(valor)
                val encontrado = productosCatalogo.firstOrNull { it.codigo == codigo }
                if (encontrado != null) {
                    productoDetalle = encontrado
                } else {
                    Toast.makeText(context, "El código QR escaneado no corresponde al catálogo", Toast.LENGTH_LONG).show()
                }
            }

            Spacer(Modifier.height(12.dp))

            // Filtro de Categorías
            Text(
                text = "Colecciones",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categoriasCatalogo) { categoria ->
                    val seleccionada = categoriaSeleccionada == categoria && !soloFavoritos
                    FilterChip(
                        selected = seleccionada,
                        onClick = {
                            categoriaSeleccionada = categoria
                            soloFavoritos = false
                        },
                        label = { Text(categoria, style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VerdeBosque,
                            selectedLabelColor = Color.White,
                            containerColor = CremaSuperficie,
                            labelColor = TextoPrincipal
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = seleccionada,
                            borderColor = if (seleccionada) VerdeBosque else BordeSuave
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Filtro de Materiales
            Text(
                text = "Fibras y materiales",
                style = MaterialTheme.typography.labelSmall,
                color = TextoSecundario
            )
            Spacer(Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("Todos") + productosCatalogo.map { it.material }.distinct().sorted()) { opcion ->
                    val sel = material == opcion
                    FilterChip(
                        selected = sel,
                        onClick = { material = opcion },
                        label = { Text(opcion, style = MaterialTheme.typography.labelSmall) },
                        shape = RoundedCornerShape(8.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TerracotaContenedor,
                            selectedLabelColor = TerracotaSobreContenedor,
                            containerColor = CremaSuperficie,
                            labelColor = TextoSecundario
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = sel,
                            borderColor = if (sel) Terracota else BordeSuave
                        )
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "${visibles.size} diseño(s) encontrado(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextoSecundario,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Grilla de Productos
        if (visibles.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                EstadoVacio(
                    titulo = if (soloFavoritos) "Sin favoritos guardados" else "No encontramos productos",
                    descripcion = if (soloFavoritos) "Agrega productos tocando el corazón para verlos reunidos aquí." else "Intenta con otra palabra clave o selecciona otra colección.",
                    icono = if (soloFavoritos) Icons.Outlined.FavoriteBorder else Icons.Outlined.SearchOff,
                    textoAccion = if (soloFavoritos) "Explorar catálogo" else "Restablecer filtros",
                    onAccion = {
                        busqueda = ""
                        categoriaSeleccionada = "Todas"
                        material = "Todos"
                        soloFavoritos = false
                    }
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(visibles, key = { it.id }) { producto ->
                    TarjetaProductoCatalogo(
                        producto = producto,
                        favorito = producto.id in favoritos,
                        onFavorito = {
                            val nuevosFavoritos = if (producto.id in favoritos) favoritos - producto.id else favoritos + producto.id
                            almacen.guardarFavoritos(nuevosFavoritos)
                        },
                        onAbrir = { productoDetalle = producto }
                    )
                }
            }
        }
    }

    // Modal de Código QR
    productoQr?.let { DialogoQr(it, onCerrar = { productoQr = null }) }

    // Modal de Solicitud / Pedido
    solicitar?.let { producto ->
        if (correoCliente != null) {
            FormularioSolicitud(
                producto = producto,
                correo = correoCliente,
                onCerrar = { solicitar = null },
                onCreada = {
                    solicitar = null
                    Toast.makeText(context, "Solicitud enviada con éxito", Toast.LENGTH_LONG).show()
                    onSolicitudes()
                }
            )
        }
    }

    // Banner de Oferta emergente
    BannerOfertaCatalogo(onVerOferta = { tipo ->
        busqueda = ""
        soloFavoritos = false
        categoriaSeleccionada = if (tipo in categoriasCatalogo) tipo else "Todas"
    })

    // Diálogo Detallado del Producto
    productoDetalle?.let { producto ->
        AlertDialog(
            onDismissRequest = { productoDetalle = null },
            shape = RoundedCornerShape(20.dp),
            containerColor = CremaSuperficie,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = producto.nombre,
                        color = TextoPrincipal,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { productoDetalle = null }) {
                        Icon(Icons.Outlined.Close, contentDescription = "Cerrar", tint = TextoMuted)
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FotoProducto(
                        foto = producto.fotos.firstOrNull(),
                        categoria = producto.imagenKey,
                        descripcion = producto.nombre,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )

                    if (producto.fotos.size > 1) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(producto.fotos.drop(1)) { foto ->
                                FotoProducto(
                                    foto = foto,
                                    categoria = producto.imagenKey,
                                    descripcion = producto.nombre,
                                    modifier = Modifier
                                        .size(110.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PriceTag(
                            precio = producto.precio,
                            estilo = MaterialTheme.typography.headlineSmall,
                            color = Terracota
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (producto.stock > 0) VerdeContenedor else ErrorContenedor
                        ) {
                            Text(
                                text = if (producto.stock > 0) "${producto.stock} disponibles" else "Agotado",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (producto.stock > 0) VerdeSobreContenedor else ErrorArtesanal
                            )
                        }
                    }

                    Divider(color = BordeSuave)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Detalles de elaboración", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TextoPrincipal)
                        Text("Código de pieza: ${producto.codigo}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                        Text("Colección: ${producto.categoria}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                        Text("Material: ${producto.material}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                        Text("Dimensiones: ${producto.dimensiones}", style = MaterialTheme.typography.bodySmall, color = TextoSecundario)
                    }

                    OutlinedButton(
                        onClick = {
                            productoQr = producto
                            productoDetalle = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, VerdeBosque)
                    ) {
                        Icon(Icons.Outlined.QrCode, contentDescription = null, tint = VerdeBosque, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Ver código QR para taller", color = VerdeBosque, style = MaterialTheme.typography.labelMedium)
                    }
                }
            },
            confirmButton = {
                LouArayaBoton(
                    texto = if (producto.stock > 0) "Solicitar pieza" else "Sin disponibilidad",
                    enabled = producto.stock > 0,
                    onClick = {
                        productoDetalle = null
                        if (correoCliente == null) {
                            Toast.makeText(context, "Inicia sesión para encargar o solicitar piezas", Toast.LENGTH_LONG).show()
                            onPerfil()
                        } else {
                            solicitar = producto
                        }
                    },
                    colorFondo = VerdeBosque,
                    forma = RoundedCornerShape(12.dp),
                    altura = 44.dp
                )
            },
            dismissButton = null
        )
    }
}

@Composable
private fun TarjetaProductoCatalogo(
    producto: ProductoLocal,
    favorito: Boolean,
    onFavorito: () -> Unit,
    onAbrir: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAbrir),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CremaSuperficie),
        border = BorderStroke(1.dp, BordeSuave),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box {
                FotoProducto(
                    foto = producto.fotos.firstOrNull(),
                    categoria = producto.imagenKey,
                    descripcion = producto.nombre,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                // Botón de Favorito circular
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.92f))
                        .clickable(onClick = onFavorito),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (favorito) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (favorito) Terracota else TextoMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = producto.nombre,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )

            Text(
                text = producto.material,
                color = TextoSecundario,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(6.dp))

            PriceTag(
                precio = producto.precio,
                estilo = MaterialTheme.typography.titleMedium,
                color = VerdeBosque
            )
        }
    }
}
