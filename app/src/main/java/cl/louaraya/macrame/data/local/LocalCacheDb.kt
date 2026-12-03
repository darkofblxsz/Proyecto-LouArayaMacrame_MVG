package cl.louaraya.macrame.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import cl.louaraya.macrame.model.ProductoLocal
import cl.louaraya.macrame.model.SolicitudLocal
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Base de datos SQLite local para caché y modo offline seguro de Lou Araya Macramé.
 */
class LocalCacheDb(context: Context) : SQLiteOpenHelper(context, "lou_araya_cache_v2.db", null, 1) {

    private val gson = Gson()

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS productos_cache (
                id INTEGER PRIMARY KEY,
                codigo TEXT NOT NULL,
                nombre TEXT NOT NULL,
                categoria TEXT NOT NULL,
                material TEXT NOT NULL,
                dimensiones TEXT NOT NULL,
                precio INTEGER NOT NULL,
                stock INTEGER NOT NULL,
                imagenKey TEXT NOT NULL,
                fotos_json TEXT NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS solicitudes_cache (
                id TEXT PRIMARY KEY,
                correo TEXT NOT NULL,
                productoId INTEGER NOT NULL,
                producto TEXT NOT NULL,
                codigo TEXT NOT NULL,
                unidades INTEGER NOT NULL,
                fecha TEXT NOT NULL,
                comentario TEXT,
                estado TEXT NOT NULL,
                creada INTEGER NOT NULL,
                personalizada INTEGER NOT NULL,
                color TEXT NOT NULL,
                material TEXT NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS favoritos_cache (
                productoId INTEGER PRIMARY KEY
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS productos_cache")
        db.execSQL("DROP TABLE IF EXISTS solicitudes_cache")
        db.execSQL("DROP TABLE IF EXISTS favoritos_cache")
        onCreate(db)
    }

    // ==========================================
    // PRODUCTOS
    // ==========================================

    fun guardarProductos(productos: List<ProductoLocal>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("productos_cache", null, null)
            productos.forEach { p ->
                val v = ContentValues().apply {
                    put("id", p.id)
                    put("codigo", p.codigo)
                    put("nombre", p.nombre)
                    put("categoria", p.categoria)
                    put("material", p.material)
                    put("dimensiones", p.dimensiones)
                    put("precio", p.precio)
                    put("stock", p.stock)
                    put("imagenKey", p.imagenKey)
                    put("fotos_json", gson.toJson(p.fotos))
                }
                db.insertWithOnConflict("productos_cache", null, v, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun obtenerProductos(): List<ProductoLocal> {
        val lista = mutableListOf<ProductoLocal>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT id, codigo, nombre, categoria, material, dimensiones, precio, stock, imagenKey, fotos_json FROM productos_cache ORDER BY id ASC", null)
        cursor.use { c ->
            while (c.moveToNext()) {
                val fotosType = object : TypeToken<List<String>>() {}.type
                val fotos: List<String> = try {
                    gson.fromJson(c.getString(9), fotosType) ?: emptyList()
                } catch (_: Exception) {
                    emptyList()
                }
                lista.add(
                    ProductoLocal(
                        id = c.getInt(0),
                        codigo = c.getString(1),
                        nombre = c.getString(2),
                        categoria = c.getString(3),
                        material = c.getString(4),
                        dimensiones = c.getString(5),
                        precio = c.getInt(6),
                        stock = c.getInt(7),
                        imagenKey = c.getString(8),
                        fotos = fotos
                    )
                )
            }
        }
        return lista
    }

    // ==========================================
    // SOLICITUDES
    // ==========================================

    fun guardarSolicitudes(solicitudes: List<SolicitudLocal>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("solicitudes_cache", null, null)
            solicitudes.forEach { s ->
                val v = ContentValues().apply {
                    put("id", s.id)
                    put("correo", s.correo)
                    put("productoId", s.productoId)
                    put("producto", s.producto)
                    put("codigo", s.codigo)
                    put("unidades", s.unidades)
                    put("fecha", s.fecha)
                    put("comentario", s.comentario)
                    put("estado", s.estado)
                    put("creada", s.creada)
                    put("personalizada", if (s.personalizada) 1 else 0)
                    put("color", s.color)
                    put("material", s.material)
                }
                db.insertWithOnConflict("solicitudes_cache", null, v, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun obtenerSolicitudes(): List<SolicitudLocal> {
        val lista = mutableListOf<SolicitudLocal>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT id, correo, productoId, producto, codigo, unidades, fecha, comentario, estado, creada, personalizada, color, material FROM solicitudes_cache ORDER BY creada DESC", null)
        cursor.use { c ->
            while (c.moveToNext()) {
                lista.add(
                    SolicitudLocal(
                        id = c.getString(0),
                        correo = c.getString(1),
                        productoId = c.getInt(2),
                        producto = c.getString(3),
                        codigo = c.getString(4),
                        unidades = c.getInt(5),
                        fecha = c.getString(6),
                        comentario = c.getString(7) ?: "",
                        estado = c.getString(8),
                        creada = c.getLong(9),
                        personalizada = c.getInt(10) == 1,
                        color = c.getString(11),
                        material = c.getString(12)
                    )
                )
            }
        }
        return lista
    }

    // ==========================================
    // FAVORITOS
    // ==========================================

    fun guardarFavoritos(ids: Set<Int>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("favoritos_cache", null, null)
            ids.forEach { id ->
                val v = ContentValues().apply { put("productoId", id) }
                db.insertWithOnConflict("favoritos_cache", null, v, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun obtenerFavoritos(): Set<Int> {
        val set = mutableSetOf<Int>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT productoId FROM favoritos_cache", null)
        cursor.use { c ->
            while (c.moveToNext()) {
                set.add(c.getInt(0))
            }
        }
        return set
    }
}
