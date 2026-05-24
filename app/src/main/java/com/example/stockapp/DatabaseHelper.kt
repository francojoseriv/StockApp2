package com.example.stockapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.*

data class Producto(
    val id: Int,
    val nombre: String,
    val cantidad: Int,
    val precio: Double,
    val etiqueta: String,
    val fotoPath: String,
    val fechaAgregado: String
)

data class Historial(
    val id: Int,
    val nombreProducto: String,
    val accion: String,
    val cantidadCambio: Int,
    val fecha: String
)

data class Aviso(
    val id: Int,
    val mensaje: String,
    val fecha: String
)

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "StockDB"
        private const val DATABASE_VERSION = 2

        // Tablas
        private const val TABLE_PRODUCTOS = "productos"
        private const val TABLE_HISTORIAL = "historial"
        private const val TABLE_AVISOS = "avisos"

        // Columnas Productos
        private const val COLUMN_ID = "id"
        private const val COLUMN_NOMBRE = "nombre"
        private const val COLUMN_CANTIDAD = "cantidad"
        private const val COLUMN_PRECIO = "precio"
        private const val COLUMN_ETIQUETA = "etiqueta"
        private const val COLUMN_FOTO = "foto"
        private const val COLUMN_FECHA_AGREGADO = "fecha_agregado"

        // Columnas Historial
        private const val COLUMN_H_ID = "id"
        private const val COLUMN_H_NOMBRE = "nombre_producto"
        private const val COLUMN_H_ACCION = "accion"
        private const val COLUMN_H_CANTIDAD = "cantidad_cambio"
        private const val COLUMN_H_FECHA = "fecha"

        // Columnas Avisos
        private const val COLUMN_A_ID = "id"
        private const val COLUMN_A_MENSAJE = "mensaje"
        private const val COLUMN_A_FECHA = "fecha"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createProductos = ("CREATE TABLE $TABLE_PRODUCTOS (" +
                "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COLUMN_NOMBRE TEXT," +
                "$COLUMN_CANTIDAD INTEGER," +
                "$COLUMN_PRECIO REAL," +
                "$COLUMN_ETIQUETA TEXT," +
                "$COLUMN_FOTO TEXT," +
                "$COLUMN_FECHA_AGREGADO TEXT)")

        val createHistorial = ("CREATE TABLE $TABLE_HISTORIAL (" +
                "$COLUMN_H_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COLUMN_H_NOMBRE TEXT," +
                "$COLUMN_H_ACCION TEXT," +
                "$COLUMN_H_CANTIDAD INTEGER," +
                "$COLUMN_H_FECHA TEXT)")

        val createAvisos = ("CREATE TABLE $TABLE_AVISOS (" +
                "$COLUMN_A_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "$COLUMN_A_MENSAJE TEXT," +
                "$COLUMN_A_FECHA TEXT)")

        db.execSQL(createProductos)
        db.execSQL(createHistorial)
        db.execSQL(createAvisos)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORIAL")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_AVISOS")
        onCreate(db)
    }

    // --- PRODUCTOS ---

    fun agregarProducto(nombre: String, cantidad: Int, precio: Double, etiqueta: String, fotoPath: String) {
        val db = this.writableDatabase
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val fechaActual = sdf.format(Date())

        val values = ContentValues().apply {
            put(COLUMN_NOMBRE, nombre)
            put(COLUMN_CANTIDAD, cantidad)
            put(COLUMN_PRECIO, precio)
            put(COLUMN_ETIQUETA, etiqueta)
            put(COLUMN_FOTO, fotoPath)
            put(COLUMN_FECHA_AGREGADO, fechaActual)
        }
        db.insert(TABLE_PRODUCTOS, null, values)
        registrarHistorial(nombre, "Creación", cantidad)
        db.close()
    }

    fun obtenerProductos(): List<Producto> {
        val lista = mutableListOf<Producto>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUCTOS", null)

        if (cursor.moveToFirst()) {
            do {
                lista.add(Producto(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CANTIDAD)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRECIO)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ETIQUETA)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FOTO)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FECHA_AGREGADO))
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    fun obtenerProductosBajoStock(): List<Producto> {
        return obtenerProductos().filter { it.cantidad <= 5 }
    }

    fun actualizarCantidad(id: Int, nuevaCantidad: Int, motivo: String) {
        val db = this.writableDatabase
        
        // Obtener nombre antes de actualizar para el historial
        val cursor = db.rawQuery("SELECT $COLUMN_NOMBRE, $COLUMN_CANTIDAD FROM $TABLE_PRODUCTOS WHERE $COLUMN_ID = ?", arrayOf(id.toString()))
        var nombre = ""
        var viejaCantidad = 0
        if (cursor.moveToFirst()) {
            nombre = cursor.getString(0)
            viejaCantidad = cursor.getInt(1)
        }
        cursor.close()

        val values = ContentValues().apply {
            put(COLUMN_CANTIDAD, nuevaCantidad)
        }
        db.update(TABLE_PRODUCTOS, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
        
        registrarHistorial(nombre, motivo, nuevaCantidad - viejaCantidad)
        db.close()
    }

    fun eliminarProducto(id: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_PRODUCTOS, "$COLUMN_ID = ?", arrayOf(id.toString()))
        db.close()
    }

    // --- HISTORIAL ---

    private fun registrarHistorial(nombre: String, accion: String, cambio: Int) {
        val db = this.writableDatabase
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val fecha = sdf.format(Date())

        val values = ContentValues().apply {
            put(COLUMN_H_NOMBRE, nombre)
            put(COLUMN_H_ACCION, accion)
            put(COLUMN_H_CANTIDAD, cambio)
            put(COLUMN_H_FECHA, fecha)
        }
        db.insert(TABLE_HISTORIAL, null, values)
    }

    fun obtenerHistorialPorFecha(fechaPrefijo: String): List<Historial> {
        val lista = mutableListOf<Historial>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_HISTORIAL WHERE $COLUMN_H_FECHA LIKE ?", arrayOf("$fechaPrefijo%"))

        if (cursor.moveToFirst()) {
            do {
                lista.add(Historial(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_H_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_H_NOMBRE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_H_ACCION)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_H_CANTIDAD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_H_FECHA))
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }

    // --- AVISOS ---

    fun agregarAviso(mensaje: String) {
        val db = this.writableDatabase
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val fecha = sdf.format(Date())

        val values = ContentValues().apply {
            put(COLUMN_A_MENSAJE, mensaje)
            put(COLUMN_A_FECHA, fecha)
        }
        db.insert(TABLE_AVISOS, null, values)
        db.close()
    }

    fun obtenerAvisos(): List<Aviso> {
        val lista = mutableListOf<Aviso>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_AVISOS ORDER BY $COLUMN_A_ID DESC", null)

        if (cursor.moveToFirst()) {
            do {
                lista.add(Aviso(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_A_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_A_MENSAJE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_A_FECHA))
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }
}
