package cl.louaraya.macrame.ui.screens

import android.content.SharedPreferences
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.louaraya.macrame.R
import cl.louaraya.macrame.model.OfertaLocal
import cl.louaraya.macrame.repository.NotificacionesLocal
import cl.louaraya.macrame.repository.PromocionesLocal
import cl.louaraya.macrame.ui.components.FotoProducto
import cl.louaraya.macrame.ui.components.PriceTag
import cl.louaraya.macrame.ui.theme.*
import cl.louaraya.macrame.viewmodel.TiendaViewModel
import kotlinx.coroutines.delay

private data class Destino(val ruta: String, val texto: String, val icono: ImageVector)
private val destinos = listOf(
    Destino("inicio", "Inicio", Icons.Outlined.Home),
    Destino("catalogo", "Catálogo", Icons.Outlined.GridView),
    Destino("favoritos", "Favoritos", Icons.Outlined.FavoriteBorder),
    Destino("mapaFerias", "Mapa", Icons.Outlined.Place),
    Destino("misSolicitudes", "Pedidos", Icons.Outlined.ShoppingBag),
    Destino("perfil", "Perfil", Icons.Outlined.Person)
)

@Composable
fun MenuCliente(actual: String, navegar: (String) -> Unit) {
    NavigationBar(
        containerColor = CremaSuperficie,
        tonalElevation = 6.dp
    ) {
        destinos.forEach { d ->
            val seleccionado = actual == d.ruta
            NavigationBarItem(
                selected = seleccionado,
                onClick = { navegar(d.ruta) },
                icon = { Icon(d.icono, contentDescription = d.texto) },
                label = { Text(d.texto, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VerdeBosque,
                    selectedTextColor = VerdeBosque,
                    indicatorColor = VerdeContenedor,
                    unselectedIconColor = TextoMuted,
                    unselectedTextColor = TextoMuted
                )
            )
        }
    }
}

@Composable
fun CabeceraTienda(vm: TiendaViewModel, navegar: (String) -> Unit) {
    val context = LocalContext.current
    val correo = vm.correoSesion
    var revision by remember { mutableIntStateOf(0) }

    DisposableEffect(correo) {
        val prefs = context.getSharedPreferences("avisos_lou_araya", 0)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == "avisos") revision++
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    val pendientes = remember(correo, revision) {
        correo?.let { NotificacionesLocal(context).todas(it).count { a -> !a.leida } } ?: 0
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(VerdeBosque)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarPerfil(
            foto = vm.perfil()?.optString("foto"),
            modifier = Modifier.size(42.dp).clickable { navegar("perfil") }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(
                text = "LOU ARAYA",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "MACRAMÉ ARTESANAL",
                color = BeigeAcento,
                letterSpacing = 1.sp,
                style = MaterialTheme.typography.labelSmall
            )
        }
        IconButton(onClick = { navegar("favoritos") }) {
            Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Favoritos", tint = Color.White)
        }
        IconButton(onClick = { navegar("notificaciones") }) {
            BadgedBox(
                badge = {
                    if (pendientes > 0) {
                        Badge(containerColor = Terracota, contentColor = Color.White) {
                            Text(if (pendientes > 99) "99+" else pendientes.toString())
                        }
                    }
                }
            ) {
                Icon(Icons.Outlined.Notifications, contentDescription = "Notificaciones", tint = Color.White)
            }
        }
    }
}

@Composable
fun PantallaInicio(vm: TiendaViewModel, navegar: (String) -> Unit, pendientes: Int = 0) {
    val productosActuales by vm.productosFlow.collectAsState()
    val context = LocalContext.current
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            ahora = System.currentTimeMillis()
        }
    }

    val ofertas = PromocionesLocal.activas(context, ahora)
    var seleccionada by remember { mutableStateOf<OfertaLocal?>(null) }
    val escala = remember { Animatable(0.7f) }
    LaunchedEffect(Unit) { escala.animateTo(1f, tween(900)) }

    val categorias = listOf(
        Triple("Hogar", Icons.Outlined.Home, "Hogar"),
        Triple("Matrimonios", Icons.Outlined.FavoriteBorder, "Matrimonios"),
        Triple("Festivales", Icons.Outlined.Celebration, "Festivales"),
        Triple("Viajes", Icons.Outlined.Flight, "Viajes")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CremaFondo),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                Text(
                    text = "¡Hola, ${vm.perfil()?.optString("nombre") ?: "bienvenido(a)"}!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
                Text(
                    text = "Hecho a mano con dedicación y fibras naturales.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            }

            // Banner Hero
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(210.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { navegar("catalogo") }
            ) {
                Image(
                    painter = painterResource(R.drawable.fondo_bienvenida),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                )
                Column(
                    modifier = Modifier
                        .padding(22.dp)
                        .align(Alignment.CenterStart)
                ) {
                    Image(
                        painter = painterResource(R.drawable.la_mandala),
                        contentDescription = "Logo Lou Araya",
                        modifier = Modifier
                            .size(58.dp)
                            .graphicsLayer {
                                scaleX = escala.value
                                scaleY = escala.value
                            }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "ARTE PARA TU HOGAR",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Explora nuestras colecciones exclusivas ›",
                        color = BeigeAcento,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Categorías
        item {
            Text(
                text = "Compra por colección",
                modifier = Modifier.padding(horizontal = 18.dp),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                categorias.forEach { (nombre, icono, filtro) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                vm.categoriaInicio = filtro
                                navegar("catalogo")
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(CremaContenedorBajo),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icono,
                                contentDescription = nombre,
                                modifier = Modifier.size(28.dp),
                                tint = VerdeBosque
                            )
                        }
                        Text(
                            text = nombre,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextoPrincipal,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }

        // Promociones Activas
        if (ofertas.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(TerracotaContenedor)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LocalOffer, null, tint = Terracota)
                        Text(
                            text = "  Promociones y descuentos",
                            fontWeight = FontWeight.Bold,
                            color = TerracotaSobreContenedor,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Text(
                        text = "Aprovecha los descuentos vigentes de temporada.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TerracotaSobreContenedor.copy(alpha = 0.85f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(ofertas, key = { it.id }) { oferta ->
                        Card(
                            modifier = Modifier
                                .width(280.dp)
                                .clickable { seleccionada = oferta },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = VerdeBosque),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = oferta.titulo,
                                    color = BeigeAcento,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = oferta.mensaje,
                                    color = Color.White.copy(alpha = 0.9f),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 3
                                )
                                val segundos = ((oferta.finMillis - ahora) / 1000).coerceAtLeast(0)
                                Text(
                                    text = "Termina en %02d:%02d:%02d".format(
                                        segundos / 3600,
                                        segundos % 3600 / 60,
                                        segundos % 60
                                    ),
                                    color = BeigeAcento,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = "Ver detalles  ›",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Productos Destacados
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Piezas destacadas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoPrincipal
                )
                Text(
                    text = "Ver todas ›",
                    style = MaterialTheme.typography.labelMedium,
                    color = VerdeBosque,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { navegar("catalogo") }
                )
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(productosActuales.filter { it.stock > 0 }.take(8), key = { it.id }) { p ->
                    Card(
                        modifier = Modifier
                            .width(160.dp)
                            .clickable {
                                vm.categoriaInicio = p.categoria
                                navegar("catalogo")
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CremaSuperficie),
                        border = androidx.compose.foundation.BorderStroke(1.dp, BordeSuave),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        FotoProducto(
                            foto = p.fotos.firstOrNull(),
                            categoria = p.imagenKey,
                            descripcion = p.nombre,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        )
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = p.nombre,
                                maxLines = 1,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = TextoPrincipal
                            )
                            Text(
                                text = p.categoria,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextoSecundario
                            )
                            Spacer(Modifier.height(4.dp))
                            PriceTag(precio = p.precio, estilo = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    seleccionada?.let { oferta ->
        AlertDialog(
            onDismissRequest = { seleccionada = null },
            shape = RoundedCornerShape(18.dp),
            containerColor = CremaSuperficie,
            title = {
                Text(
                    text = oferta.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
            },
            text = {
                Text(
                    text = oferta.mensaje + "\n\nCategoría: " + oferta.tipo + if (oferta.finMillis <= ahora) "\n(Promoción finalizada)" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoSecundario
                )
            },
            confirmButton = {
                Button(
                    enabled = oferta.finMillis > ahora,
                    onClick = {
                        vm.categoriaInicio = if (oferta.tipo == "Todas las campañas") "Todas" else oferta.tipo
                        seleccionada = null
                        navegar("catalogo")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VerdeBosque),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Ver productos")
                }
            },
            dismissButton = {
                TextButton(onClick = { seleccionada = null }) {
                    Text("Cerrar", color = TextoSecundario)
                }
            }
        )
    }
}
