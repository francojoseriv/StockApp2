package com.example.stockapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat.startActivityForResult
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class AgregarProductoActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private var fotoPath = ""
    private lateinit var ivFoto: ImageView
    private val REQUEST_CAMARA = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_producto)

        db = DatabaseHelper(this)

        ivFoto = findViewById(R.id.ivFotoAgregar)
        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etCantidad = findViewById<EditText>(R.id.etCantidad)
        val etPrecio = findViewById<EditText>(R.id.etPrecio)
        val etEtiqueta = findViewById<EditText>(R.id.etEtiqueta)
        val btnFoto = findViewById<Button>(R.id.btnTomarFoto)
        val btnGuardar = findViewById<Button>(R.id.btnGuardar)
        val btnCancelar = findViewById<Button>(R.id.btnCancelar)

        btnFoto.setOnClickListener { tomarFoto() }

        btnGuardar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val cantidad = etCantidad.text.toString().toIntOrNull()
            val precio = etPrecio.text.toString().toDoubleOrNull()
            val etiqueta = etEtiqueta.text.toString().trim()

            if (nombre.isEmpty()) {
                etNombre.error = "Escribe un nombre"
                return@setOnClickListener
            }
            if (cantidad == null) {
                etCantidad.error = "Escribe la cantidad"
                return@setOnClickListener
            }
            if (precio == null) {
                etPrecio.error = "Escribe el precio"
                return@setOnClickListener
            }

            db.agregarProducto(nombre, cantidad, precio, etiqueta, fotoPath)
            Toast.makeText(this, "✅ Producto guardado", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnCancelar.setOnClickListener { finish() }
    }

    private fun tomarFoto() {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val foto = File.createTempFile("FOTO_$timeStamp", ".jpg", storageDir)
        fotoPath = foto.absolutePath

        val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", foto)
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uri)
        startActivityForResult(intent, REQUEST_CAMARA)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CAMARA && resultCode == Activity.RESULT_OK) {
            val bitmap = android.graphics.BitmapFactory.decodeFile(fotoPath)
            ivFoto.setImageBitmap(bitmap)
            Toast.makeText(this, "Foto guardada", Toast.LENGTH_SHORT).show()
        }
    }
}