package com.example.todoapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdaptadorTareas(
    private var listaDeTareas: List<Tarea>,
    private val alCambiarEstado: (Tarea, Boolean) -> Unit,
    private val alEliminarTarea: (Tarea) -> Unit,
    private val alHacerClickEnTarea: (Tarea) -> Unit
) : RecyclerView.Adapter<AdaptadorTareas.TareaViewHolder>() {

    class TareaViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val tvTitulo: TextView = vista.findViewById(R.id.tvTituloTarea)
        val tvDescripcion: TextView = vista.findViewById(R.id.tvDescripcionTarea)
        val tvFecha: TextView = vista.findViewById(R.id.tvFechaTarea)
        val cbRealizada: CheckBox = vista.findViewById(R.id.cbTareaRealizada)
        val btnEliminar: ImageButton = vista.findViewById(R.id.btnEliminarTarea)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TareaViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.task_item, parent, false)
        return TareaViewHolder(vista)
    }

    override fun onBindViewHolder(holder: TareaViewHolder, position: Int) {
        val tarea = listaDeTareas[position]
        holder.tvTitulo.text = tarea.titulo
        holder.tvDescripcion.text = tarea.descripcion
        
        // Formatear fecha
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val fechaLegible = tarea.fechaCreacion?.let { formato.format(Date(it)) } ?: ""
        holder.tvFecha.text = "Fecha: $fechaLegible"

        holder.cbRealizada.setOnCheckedChangeListener(null)
        holder.cbRealizada.isChecked = tarea.estado == "completada"
        
        holder.cbRealizada.setOnCheckedChangeListener { _, estaMarcado ->
            alCambiarEstado(tarea, estaMarcado)
        }

        holder.btnEliminar.setOnClickListener {
            alEliminarTarea(tarea)
        }

        holder.itemView.setOnClickListener {
            alHacerClickEnTarea(tarea)
        }
    }

    override fun getItemCount() = listaDeTareas.size

    fun actualizarTareas(nuevasTareas: List<Tarea>) {
        listaDeTareas = nuevasTareas
        notifyDataSetChanged()
    }
}