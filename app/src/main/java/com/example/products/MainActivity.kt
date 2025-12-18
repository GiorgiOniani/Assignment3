package com.example.products

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var progress: View
    private lateinit var emptyText: View

    private val adapter = ProductAdapter(mutableListOf()) { p ->
        Toast.makeText(this, "Clicked: ${p.name}, $${p.price}", Toast.LENGTH_SHORT).show()
    }

    private val ref by lazy {
        FirebaseDatabase.getInstance().getReference("products")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recycler = findViewById(R.id.recycler)
        progress = findViewById(R.id.progress)
        emptyText = findViewById(R.id.emptyText)

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        listenRealtime()
    }

    private fun listenRealtime() {
        progress.visibility = View.VISIBLE

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Product>()
                for (child in snapshot.children) {
                    val p = child.getValue(Product::class.java) ?: continue
                    list.add(p)
                }
                adapter.update(list)

                progress.visibility = View.GONE
                emptyText.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onCancelled(error: DatabaseError) {
                progress.visibility = View.GONE
                Toast.makeText(this@MainActivity, "DB error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }


}

