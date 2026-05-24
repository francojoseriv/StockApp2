package com.example.stockapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat.startActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: ProductoAdapter
    private var listaCompleta = listOf<Producto>()
    private var tabActual = "todos"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = DatabaseHelper(this)

        // Fecha en header
        val tvFecha = findViewById<TextView>(R.id.tvFecha)
        val sdf = SimpleDateFormat("dd 'de' MMMM yyyy", Locale("es", "MX"))
        tvFecha.text = sdf.format(Date())

        // RecyclerView
        recycler = findViewById(R.id.recyclerProductos)
        recycler.layoutManager = LinearLayoutManager(this)

        // FAB agregar
        val fab = findViewById<FloatingActionButton>(R.id.fabAgregar)
        fab.setOnClickListener {
            startActivity(Intent(this, AgregarProductoActivity::class.java))
        }

        // Tabs
        findViewById<Button>(R.id.btnTabTodos).setOnClickListener { cambiarTab("todos") }
        findViewById<Button>(R.id.btnTabBajoStock).setOnClickListener { cambiarTab("stock") }
        findViewById<Button>(R.id.btnTabHistorial).setOnClickListener { cambiarTab("historial") }
        findViewById<Button>(R.id.btnTabAvisos).setOnClickListener { cambiarTab("avisos") }

        // Busqueda
        findViewById<EditText>(R.id.etBuscar).addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { filtrar(s.toString()) }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        cargarDatos()
    }

    override fun onResume() {
        super.onResume()
        cargarDatos()
    }

    private fun cargarDatos() {
        listaCompleta = db.obtenerProductos()

        // Alerta stock bajo
        val bajoStock = db.obtenerProductosBajoStock()
        val layoutAlerta = findViewById<LinearLayout>(R.id.layoutAlertaStock)
        val tvAlerta = findViewById<TextView>(R.id.tvAlertaStock)
        if (bajoStock.isNotEmpty()) {
            layoutAlerta.visibility = android.view.View.VISIBLE
            tvAlerta.text = "${bajoStock.size} producto(s) con stock bajo: ${bajoStock.joinToString(", ") { it.nombre }}"
        } else {
            layoutAlerta.visibility = android.view.View.GONE
        }

        mostrarProductos(listaCompleta)
    }

    private fun cambiarTab(tab: String) {
        tabActual = tab
        val coloresActivo = 0xFF1B5E20.toInt()
        val coloresInactivo = 0xFFBDBDBD.toInt()

        findViewById<Button>(R.id.btnTabTodos).backgroundTintList =
            android.content.res.ColorStateList.valueOf(if (tab == "todos") coloresActivo else coloresInactivo)
        findViewById<Button>(R.id.btnTabBajoStock).backgroundTintList =
            android.content.res.ColorStateList.valueOf(if (tab == "stock") coloresActivo else coloresInactivo)
        findViewById<Button>(R.id.btnTabHistorial).backgroundTintList =
            android.content.res.ColorStateList.valueOf(if (tab == "historial") coloresActivo else coloresInactivo)
        findViewById<Button>(R.id.btnTabAvisos).backgroundTintList =
            android.content.res.ColorStateList.valueOf(if (tab == "avisos") coloresActivo else coloresInactivo)

        when (tab) {
            "todos" -> mostrarProductos(listaCompleta)
            "stock" -> mostrarProductos(db.obtenerProductosBajoStock())
            "historial" -> mostrarHistorial()
            "avisos" -> mostrarAvisos()
        }
    }

    private fun mostrarProductos(lista: List<Producto>) {
        adapter = ProductoAdapter(lista,
            onEditar = { producto -> editarCantidad(producto) },
            onEliminar = { producto -> confirmarEliminar(producto) }
        )
        recycler.adapter = adapter
    }

    private fun mostrarHistorial() {
        val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val historial = db.obtenerHistorialPorFecha(hoy)
        val textos = historial.map {
            "${it.fecha.substring(11)} — ${it.nombreProducto}: ${it.accion} (${it.cantidadCambio} pzas)"
        }
        val arrayAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, textos)
        val listView = ListView(this)
        listView.adapter = arrayAdapter
        recycler.adapter = null

        // Mostrar dialogo con historial de hoy
        AlertDialog.Builder(this)
            .setTitle("📋 Historial de hoy")
            .setAdapter(arrayAdapter) { _, _ -> }
            .setPositiveButton("Cerrar") { d, _ -> d.dismiss() }
            .show()

        cambiarTab("todos")
    }

    private fun mostrarAvisos() {
        val avisos = db.obtenerAvisos()
        if (avisos.isEmpty()) {
            Toast.makeText(this, "No hay avisos", Toast.LENGTH_SHORT).show()
            cambiarTab("todos")
            return
        }
        val textos = avisos.map { "📢 ${it.fecha}\n${it.mensaje}" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("📢 Avisos")
            .setItems(textos) { _, _ -> }
            .setPositiveButton("Nuevo aviso") { _, _ -> pedirAviso() }
            .setNegativeButton("Cerrar") { d, _ -> d.dismiss() }
            .show()
        cambiarTab("todos")
    }

    private fun pedirAviso() {
        val input = EditText(this)
        input.hint = "Escribe el aviso..."
        AlertDialog.Builder(this)
            .setTitle("Nuevo aviso")
            .setView(input)
            .setPositiveButton("Guardar") { _, _ ->
                if (input.text.isNotEmpty()) {
                    db.agregarAviso(input.text.toString())
                    Toast.makeText(this, "Aviso guardado", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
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
                    db.actualizarCantidad(producto.id, nueva, "Actualización manual")
                    cargarDatos()
                    Toast.makeText(this, "Cantidad actualizada", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarEliminar(producto: Producto) {
        AlertDialog.Builder(this)
            .setTitle("¿Eliminar ${producto.nombre}?")
            .setMessage("Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                db.eliminarProducto(producto.id)
                cargarDatos()
                Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun filtrar(query: String) {
        val filtrada = listaCompleta.filter {
            it.nombre.contains(query, ignoreCase = true) ||
                    it.etiqueta.contains(query, ignoreCase = true)
        }
        mostrarProductos(filtrada)
    }
}