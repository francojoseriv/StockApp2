package com.example.stockapp

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.text.SimpleDateFormat
import java.util.*

@RunWith(RobolectricTestRunner::class)
class DatabaseHelperTest {

    private lateinit var db: DatabaseHelper
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = DatabaseHelper(context)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun testAgregarProducto() {
        db.agregarProducto("Manzana", 10, 1.5, "Fruta", "/path/foto.jpg")
        val productos = db.obtenerProductos()
        
        assertEquals(1, productos.size)
        assertEquals("Manzana", productos[0].nombre)
        assertEquals(10, productos[0].cantidad)
        assertEquals(1.5, productos[0].precio, 0.0)
        assertEquals("Fruta", productos[0].etiqueta)
        
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val fechaEsperada = sdf.format(Date())
        assertEquals(fechaEsperada, productos[0].fechaAgregado)
    }

    @Test
    fun testObtenerProductosBajoStock() {
        db.agregarProducto("Producto 1", 3, 10.0, "Etiqueta", "")
        db.agregarProducto("Producto 2", 10, 20.0, "Etiqueta", "")
        
        val bajoStock = db.obtenerProductosBajoStock()
        assertEquals(1, bajoStock.size)
        assertEquals("Producto 1", bajoStock[0].nombre)
    }

    @Test
    fun testActualizarCantidad() {
        db.agregarProducto("Producto Test", 5, 10.0, "Test", "")
        val id = db.obtenerProductos()[0].id
        
        db.actualizarCantidad(id, 15, "Suministro")
        
        val productos = db.obtenerProductos()
        assertEquals(15, productos[0].cantidad)
        
        // Verificar historial
        val historial = db.obtenerHistorialPorFecha("")
        val ultimoMovimiento = historial.find { it.nombreProducto == "Producto Test" && it.accion == "Suministro" }
        assertNotNull(ultimoMovimiento)
        assertEquals(10, ultimoMovimiento?.cantidadCambio) // 15 - 5 = 10
    }

    @Test
    fun testEliminarProducto() {
        db.agregarProducto("Producto a eliminar", 1, 1.0, "X", "")
        val id = db.obtenerProductos()[0].id
        
        db.eliminarProducto(id)
        
        val productos = db.obtenerProductos()
        assertTrue(productos.isEmpty())
    }

    @Test
    fun testAgregarYAvisos() {
        db.agregarAviso("Aviso de prueba")
        val avisos = db.obtenerAvisos()
        
        assertEquals(1, avisos.size)
        assertEquals("Aviso de prueba", avisos[0].mensaje)
        assertNotNull(avisos[0].fecha)
    }
}
