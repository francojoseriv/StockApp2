package com.example.stockapp

import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class DetalleProductoActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private var productoId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle_producto)

        db = DatabaseHelper(this)
        productoId = intent.getIntExtra("producto_id", 0)

        val productos = db.obtenerProductos()
        val producto = productos.find { it.id == productoId }

        if (producto == null) {
            finish()
            return
        }

        // Llenar datos
        findViewById<TextView>(R.id.tvDetalleNombre).text = producto.nombre
        findViewById<TextView>(R.id.tvDetallePrecio).text = "Precio: ${"%.2f".format(producto.precio)}"
        findViewById<TextView>(R.id.tvDetalleEtiqueta).text = "Categoría: ${producto.etiqueta}"
        findViewById<TextView>(R.id.tvDetalleFecha).text = "Agregado: ${producto.fechaAgregado}"

        val tvCantidad = findViewById<TextView>(R.id.tvDetalleCantidad)
        tvCantidad.text = "${producto.cantidad} piezas"
        tvCantidad.setTextColor(
            if (producto.cantidad <= 5)
                android.graphics.Color.parseColor("#E65100")
            else
                android.graphics.Color.parseColor("#1B5E20")
        )

        // Foto
        val ivFoto = findViewById<ImageView>(R.id.ivDetalleFoto)
        if (producto.fotoPath.isNotEmpty()) {
            val file = File(producto.fotoPath)
            if (file.exists()) {
                ivFoto.setImageBitmap(BitmapFactory.decodeFile(producto.fotoPath))
            }
        }

        // Historial del producto
        cargarHistorial(producto)

        // Botón editar cantidad
        findViewById<Button>(R.id.btnDetalleEditar).setOnClickListener {
            editarCantidad(producto)
        }

        // Botón regresar
        findViewById<Button>(R.id.btnDetalleRegresar).setOnClickListener {
            finish()
        }
    }

    private fun cargarHistorial(producto: Producto) {
        val tvHistorial = findViewById<TextView>(R.id.tvDetalleHistorial)
        val historial = db.obtenerHistorialPorFecha("")
            .filter { it.nombreProducto == producto.nombre }
            .sortedByDescending { it.fecha }
            .take(10)

        if (historial.isEmpty()) {
            tvHistorial.text = "Sin movimientos registrados"
        } else {
            tvHistorial.text = historial.joinToString("\n") {
                "• ${it.fecha} — ${it.accion} (${it.cantidadCambio} pzas)"
            }
        }
    }
    private fun editarCantidad(producto: Producto) {
        val input = EditText(this)
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        input.hint = "Nueva cantidad (actual: ${producto.cantidad})"
        AlertDialog.Builder(this)
            .setTitle("Actualizar ${producto.nombre}")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                val nueva = input.text.toString().toIntOrNull()
                if (nueva != null) {
                    db.actualizarCantidad(producto.id, nueva, "Actualización desde detalle")
                    Toast.makeText(this, "Cantidad actualizada", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}