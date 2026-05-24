package com.example.stockapp

import android.content.Intent
import android.graphics.BitmapFactory
import android.view.*
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import java.io.File

class ProductoAdapter(
    private val lista: List<Producto>,
    private val onEditar: (Producto) -> Unit,
    private val onEliminar: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivFoto: ImageView = view.findViewById(R.id.ivFotoProducto)
        val tvNombre: TextView = view.findViewById(R.id.tvNombreProducto)
        val tvCantidad: TextView = view.findViewById(R.id.tvCantidadProducto)
        val tvPrecio: TextView = view.findViewById(R.id.tvPrecioProducto)
        val tvEtiqueta: TextView = view.findViewById(R.id.tvEtiquetaProducto)
        val btnEditar: ImageButton = view.findViewById(R.id.btnEditarProducto)
        val btnEliminar: ImageButton = view.findViewById(R.id.btnEliminarProducto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val p = lista[position]

        holder.tvNombre.text = p.nombre
        holder.tvPrecio.text = "$ ${"%.2f".format(p.precio)}"
        holder.tvEtiqueta.text = if (p.etiqueta.isNotEmpty()) "🏷 ${p.etiqueta}" else ""

        // Color cantidad según stock
        holder.tvCantidad.text = "${p.cantidad} pzas"
        holder.tvCantidad.setTextColor(
            if (p.cantidad <= 5)
                android.graphics.Color.parseColor("#E65100")
            else
                android.graphics.Color.parseColor("#1B5E20")
        )

        // Foto
        if (p.fotoPath.isNotEmpty()) {
            val file = File(p.fotoPath)
            if (file.exists()) {
                holder.ivFoto.setImageBitmap(BitmapFactory.decodeFile(p.fotoPath))
            } else {
                holder.ivFoto.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        } else {
            holder.ivFoto.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        holder.btnEditar.setOnClickListener { onEditar(p) }
        holder.btnEliminar.setOnClickListener { onEliminar(p) }

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, DetalleProductoActivity::class.java)
            intent.putExtra("producto_id", p.id)
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount() = lista.size
}
