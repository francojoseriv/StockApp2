package com.example.stockapp

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProductoAdapterTest {

    private lateinit var context: Context
    private val listaProductos = listOf(
        Producto(1, "Manzana", 10, 1.5, "Fruta", "", "01/01/2024"),
        Producto(2, "Leche", 3, 2.0, "Lacteo", "", "02/01/2024")
    )

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        context.setTheme(androidx.appcompat.R.style.Theme_AppCompat_Light)
    }

    @Test
    fun testItemCount() {
        val adapter = ProductoAdapter(listaProductos, {}, {})
        assertEquals(2, adapter.itemCount)
    }

    @Test
    fun testOnBindViewHolder() {
        var editarLlamado = false
        var eliminarLlamado = false
        
        val adapter = ProductoAdapter(
            listaProductos,
            onEditar = { editarLlamado = true },
            onEliminar = { eliminarLlamado = true }
        )

        // Inflar la vista manualmente para evitar problemas de recursos en Robolectric si fallara de nuevo
        val view = LayoutInflater.from(context).inflate(R.layout.item_producto, null)
        val holder = adapter.ViewHolder(view)

        // Probar binding del primer producto (Manzana, 10 pzas - Stock Normal)
        adapter.onBindViewHolder(holder, 0)

        assertEquals("Manzana", view.findViewById<TextView>(R.id.tvNombreProducto).text.toString())
        assertEquals("$ 1.50", view.findViewById<TextView>(R.id.tvPrecioProducto).text.toString())
        assertEquals("10 pzas", view.findViewById<TextView>(R.id.tvCantidadProducto).text.toString())
        assertEquals("🏷 Fruta", view.findViewById<TextView>(R.id.tvEtiquetaProducto).text.toString())
        
        // Verificar color (Stock > 5 -> Verde #1B5E20)
        assertEquals(android.graphics.Color.parseColor("#1B5E20"), view.findViewById<TextView>(R.id.tvCantidadProducto).currentTextColor)

        // Probar clicks
        view.findViewById<ImageButton>(R.id.btnEditarProducto).performClick()
        assertTrue(editarLlamado)

        view.findViewById<ImageButton>(R.id.btnEliminarProducto).performClick()
        assertTrue(eliminarLlamado)
    }

    @Test
    fun testLowStockColor() {
        val adapter = ProductoAdapter(listaProductos, {}, {})
        val view = LayoutInflater.from(context).inflate(R.layout.item_producto, null)
        val holder = adapter.ViewHolder(view)

        // Probar binding del segundo producto (Leche, 3 pzas - Stock Bajo #E65100)
        adapter.onBindViewHolder(holder, 1)

        assertEquals("3 pzas", view.findViewById<TextView>(R.id.tvCantidadProducto).text.toString())
        assertEquals(android.graphics.Color.parseColor("#E65100"), view.findViewById<TextView>(R.id.tvCantidadProducto).currentTextColor)
    }
}
