package com.example.clientestelefonos

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.room.Room
import com.example.clientestelefonos.data.ClienteDatabase
import com.example.clientestelefonos.data.ClienteEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    companion object {
        lateinit var database: ClienteDatabase
        const val DATABASE_NAME = "cliente-db"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        MainActivity.database =  Room.databaseBuilder(this,
            ClienteDatabase::class.java,
            DATABASE_NAME).build()
    }

    fun guardar(view: View){

        val nombre: String = findViewById<TextView>(R.id.txtName).text.toString()
        val apellidos: String = findViewById<TextView>(R.id.txtApellido).text.toString()
        val cliente = ClienteEntity(0, nombre, apellidos);
        val clienteDao = database.clienteDao()

        CoroutineScope(Dispatchers.IO).launch {
            clienteDao.insert(cliente)
        }

    }

    fun mostrar(view: View){
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, ArrayList<String>())
        val lv: Spinner = findViewById<Spinner>(R.id.spinner)

        lv.adapter = adapter
        loadData(adapter)

    }

    fun  loadData(adapter: ArrayAdapter<String>) {
        val datos = ArrayList<String>()

        CoroutineScope(Dispatchers.IO).launch {
            val clienteDao = database.clienteDao()
            val clientes = clienteDao.getAll()
            clientes.forEach { cliente ->
                datos.add("Nombre ${cliente.nombre} y apellidos ${cliente.apellidos}")
            }

            withContext(Dispatchers.Main) {
                adapter.addAll(datos)
                adapter.notifyDataSetChanged()
            }
        }
    }
}