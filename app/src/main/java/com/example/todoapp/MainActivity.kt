package com.example.todoapp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var autenticacion: FirebaseAuth
    private lateinit var referenciaBaseDatos: DatabaseReference
    private lateinit var adaptador: AdaptadorTareas
    private val listaTareas = mutableListOf<Tarea>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        autenticacion = FirebaseAuth.getInstance()
        val usuarioActual = autenticacion.currentUser
        
        if (usuarioActual == null) {
            irALogin()
            return
        }

        referenciaBaseDatos = FirebaseDatabase.getInstance().reference
            .child("usuarios")
            .child(usuarioActual.uid)
            .child("tareas")

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        configurarBordes()
        configurarUI(usuarioActual.email)
        configurarRecyclerView()
        
        findViewById<FloatingActionButton>(R.id.fabAgregarTarea).setOnClickListener {
            mostrarDialogoTarea(null)
        }

        cargarTareasDesdeFirebase()
    }

    private fun configurarBordes() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { vista, insets ->
            val barrasSistema = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            vista.setPadding(barrasSistema.left, barrasSistema.top, barrasSistema.right, barrasSistema.bottom)
            insets
        }
    }

    private fun configurarUI(correo: String?) {
        val nombreUsuario = correo?.split("@")?.get(0) ?: "Usuario"
        findViewById<TextView>(R.id.tvBienvenida).text = "Hola, $nombreUsuario"

        findViewById<Button>(R.id.btnCerrarSesion).setOnClickListener {
            autenticacion.signOut()
            irALogin()
        }
    }

    private fun irALogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun configurarRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rvTareas)
        rv.layoutManager = LinearLayoutManager(this)
        adaptador = AdaptadorTareas(listaTareas, 
            alCambiarEstado = { tarea, completada -> actualizarEstadoTarea(tarea, completada) },
            alEliminarTarea = { tarea -> borrarTarea(tarea) },
            alHacerClickEnTarea = { tarea -> mostrarDialogoTarea(tarea) }
        )
        rv.adapter = adaptador
    }

    private fun cargarTareasDesdeFirebase() {
        referenciaBaseDatos.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaTareas.clear()
                for (tareaSnapshot in snapshot.children) {
                    val tarea = tareaSnapshot.getValue(Tarea::class.java)
                    tarea?.let { listaTareas.add(it) }
                }
                adaptador.actualizarTareas(listaTareas)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error al cargar: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun mostrarDialogoTarea(tareaExistente: Tarea?) {
        val vistaDialogo = LayoutInflater.from(this).inflate(R.layout.dialog_task, null)
        val etTitulo = vistaDialogo.findViewById<EditText>(R.id.editTaskTitle)
        val etDesc = vistaDialogo.findViewById<EditText>(R.id.editTaskDescription)

        if (tareaExistente != null) {
            etTitulo.setText(tareaExistente.titulo)
            etDesc.setText(tareaExistente.descripcion)
        }

        AlertDialog.Builder(this)
            .setTitle(if (tareaExistente == null) "Nueva Tarea" else "Editar Tarea")
            .setView(vistaDialogo)
            .setPositiveButton("Guardar") { _, _ ->
                val titulo = etTitulo.text.toString()
                val desc = etDesc.text.toString()
                if (titulo.isNotEmpty()) {
                    if (tareaExistente == null) {
                        crearNuevaTarea(titulo, desc)
                    } else {
                        editarTarea(tareaExistente.id!!, titulo, desc)
                    }
                } else {
                    Toast.makeText(this, "El título es obligatorio", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun crearNuevaTarea(titulo: String, descripcion: String) {
        val id = referenciaBaseDatos.push().key ?: return
        val nuevaTarea = Tarea(id, titulo, descripcion, "pendiente", System.currentTimeMillis())
        referenciaBaseDatos.child(id).setValue(nuevaTarea)
    }

    private fun editarTarea(id: String, titulo: String, descripcion: String) {
        val actualizaciones = mapOf(
            "titulo" to titulo,
            "descripcion" to descripcion
        )
        referenciaBaseDatos.child(id).updateChildren(actualizaciones)
    }

    private fun actualizarEstadoTarea(tarea: Tarea, completada: Boolean) {
        val nuevoEstado = if (completada) "completada" else "pendiente"
        tarea.id?.let { referenciaBaseDatos.child(it).child("estado").setValue(nuevoEstado) }
    }

    private fun borrarTarea(tarea: Tarea) {
        tarea.id?.let { referenciaBaseDatos.child(it).removeValue() }
    }
}