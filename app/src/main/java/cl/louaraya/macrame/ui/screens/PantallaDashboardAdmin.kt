package cl.louaraya.macrame.ui.screens

import cl.louaraya.macrame.R
import cl.louaraya.macrame.model.*
import cl.louaraya.macrame.viewmodel.*
import cl.louaraya.macrame.ui.components.*
import cl.louaraya.macrame.ui.theme.*

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun PantallaDashboardAdmin(
    nombreAdmin: String,
    fotoAdmin: String?,
    pendientes: Int,
    confirmadas: Int,
    stockBajo: Int,
    onPerfil: () -> Unit,
    onNotificaciones: () -> Unit,
    cantidadProductos: Int,
    productosDisponibles: Int,
    onGestionarProductos: () -> Unit,
    onGestionarCampanas: () -> Unit,
    onCuentas: () -> Unit,
    onCrearAdmin: () -> Unit,
    onProximamente: (String) -> Unit,
    onCerrarSesion: () -> Unit
) {
    var mostrarPromocion by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = mostrarPromocion) {
        mostrarPromocion = false
    }

    if (mostrarPromocion) {
        PantallaEnviarPromocion(
            onVolver = { mostrarPromocion = false }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CremaFondo)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            // Cabecera del Panel
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                AvatarPerfil(fotoAdmin, Modifier.size(46.dp).clickable(onClick = onPerfil))
                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "LOU ARAYA",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = VerdeBosque,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Panel de administración",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextoSecundario
                    )
                }

                FilledTonalButton(
                    onClick = onCerrarSesion,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = CremaSuperficieVariante,
                        contentColor = VerdeBosque
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Salir", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(22.dp))

            Text(
                "¡Bienvenido(a), $nombreAdmin!",
                style = MaterialTheme.typography.headlineMedium,
                color = TextoPrincipal,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Resumen ejecutivo del taller y catálogo artesanal.",
                color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(Modifier.height(20.dp))

            // Tarjetas de Métricas Resumen
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ResumenAdmin(
                    modifier = Modifier.weight(1f).clickable(onClick = onGestionarProductos),
                    cantidad = cantidadProductos.toString(),
                    titulo = "Catálogo",
                    detalle = "Productos totales",
                    fondo = CremaSuperficie,
                    icono = Icons.Outlined.Inventory2,
                    colorAcento = VerdeBosque
                )

                ResumenAdmin(
                    modifier = Modifier.weight(1f).clickable(onClick = onGestionarProductos),
                    cantidad = productosDisponibles.toString(),
                    titulo = "En Stock",
                    detalle = "Disponibles",
                    fondo = CremaSuperficie,
                    icono = Icons.Outlined.CheckCircle,
                    colorAcento = ExitoVerde
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ResumenAdmin(
                    modifier = Modifier.weight(1f).clickable { onProximamente("Gestión de solicitudes") },
                    cantidad = pendientes.toString(),
                    titulo = "Pendientes",
                    detalle = "Por revisar",
                    fondo = CremaSuperficie,
                    icono = Icons.Outlined.PendingActions,
                    colorAcento = Terracota
                )

                ResumenAdmin(
                    modifier = Modifier.weight(1f).clickable { onProximamente("Gestión de solicitudes") },
                    cantidad = confirmadas.toString(),
                    titulo = "Confirmados",
                    detalle = "En elaboración",
                    fondo = CremaSuperficie,
                    icono = Icons.Outlined.Handyman,
                    colorAcento = VerdeBosqueClaro
                )
            }

            Spacer(Modifier.height(14.dp))

            // Alerta de Stock Bajo
            Surface(
                onClick = onGestionarProductos,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (stockBajo > 0) AlertaContenedor else CremaSuperficie,
                border = BorderStroke(1.dp, if (stockBajo > 0) AlertaAmbar.copy(alpha = 0.5f) else BordeSuave)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (stockBajo > 0) Icons.Outlined.Warning else Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = if (stockBajo > 0) AlertaAmbar else ExitoVerde,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (stockBajo > 0) "Alerta: $stockBajo producto(s) con stock bajo o agotado" else "Inventario saludable",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (stockBajo > 0) AlertaAmbar else VerdeBosque,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "Revisar ›",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (stockBajo > 0) AlertaAmbar else VerdeBosque
                    )
                }
            }

            Spacer(Modifier.height(26.dp))

            Text(
                "Gestión del Sistema",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            Spacer(Modifier.height(12.dp))

            AccionDashboard(
                icono = Icons.Outlined.ManageAccounts,
                titulo = "Administrar cuentas",
                descripcion = "Consultar roles, editar datos o dar de baja usuarios",
                onClick = onCuentas
            )

            AccionDashboard(
                icono = Icons.Outlined.PersonAdd,
                titulo = "Crear nuevo administrador",
                descripcion = "Registrar una nueva cuenta con permisos administrativos",
                onClick = onCrearAdmin
            )

            AccionDashboard(
                icono = Icons.Outlined.AccountCircle,
                titulo = "Mi perfil",
                descripcion = "Actualizar fotografía, nombre, teléfono y credenciales",
                onClick = onPerfil
            )

            AccionDashboard(
                icono = Icons.Outlined.Notifications,
                titulo = "Notificaciones",
                descripcion = "Bandeja de avisos, nuevos pedidos y mensajes",
                onClick = onNotificaciones
            )

            Spacer(Modifier.height(22.dp))

            Text(
                "Operaciones de Tienda",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            Spacer(Modifier.height(12.dp))

            AccionDashboard(
                icono = Icons.Outlined.Category,
                titulo = "Gestión de productos",
                descripcion = "Añadir piezas artesanales, actualizar precios, stock y fotos",
                onClick = onGestionarProductos
            )

            AccionDashboard(
                icono = Icons.Outlined.ShoppingBag,
                titulo = "Ver solicitudes y pedidos",
                descripcion = "Supervisar estados de confección, confirmar o cancelar pedidos",
                onClick = { onProximamente("Gestión de solicitudes") }
            )

            AccionDashboard(
                icono = Icons.Outlined.CollectionsBookmark,
                titulo = "Gestionar campañas y colecciones",
                descripcion = "Administrar banners temáticos (Matrimonios, Hogar, Festivales, Viajes)",
                onClick = onGestionarCampanas
            )

            AccionDashboard(
                icono = Icons.Outlined.Place,
                titulo = "Mapa de ferias y eventos",
                descripcion = "Publicar puntos de encuentro y ferias artesanales",
                onClick = { onProximamente("Mapa de ferias") }
            )

            AccionDashboard(
                icono = Icons.Outlined.Campaign,
                titulo = "Emitir promoción o aviso",
                descripcion = "Lanzar ofertas con descuento y notificar a los clientes",
                onClick = { mostrarPromocion = true }
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ResumenAdmin(
    modifier: Modifier = Modifier,
    cantidad: String,
    titulo: String,
    detalle: String,
    fondo: Color,
    icono: ImageVector,
    colorAcento: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = fondo),
        border = BorderStroke(1.dp, BordeSuave),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = cantidad,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorAcento
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colorAcento.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icono,
                        contentDescription = null,
                        tint = colorAcento,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = titulo,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal,
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                text = detalle,
                color = TextoSecundario,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun AccionDashboard(
    icono: ImageVector,
    titulo: String,
    descripcion: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CremaSuperficie),
        border = BorderStroke(1.dp, BordeSuave),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VerdeContenedor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = VerdeBosque,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    color = TextoPrincipal,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = descripcion,
                    color = TextoSecundario,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
            }

            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = Terracota,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
