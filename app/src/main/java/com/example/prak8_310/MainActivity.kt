package com.example.prak8_310

import com.example.prak8_310.AddBookDialog
import com.example.prak8_310.Book
import com.example.prak8_310.BookAdapter
import com.example.prak8_310.EditTaskDialog


import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.example.prak8_310.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var bookAdapter: BookAdapter
    private lateinit var database: DatabaseReference
    private val dataList = mutableListOf<Book>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance().getReference("books")

        bookAdapter = BookAdapter(
            dataList,
            onDelete = { deleteBook(it) },
            onClick = { openEdit(it) },
            onCheckToggle = { book, state -> updateCheck(book, state) }
        )

        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        binding.rvBooks.adapter = bookAdapter

        binding.fabAddBooks.setOnClickListener {
            AddBookDialog(this, database).show()
        }

        loadData()
    }

    private fun loadData() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                dataList.clear()

                if (snapshot.exists()) {
                    for (data in snapshot.children) {
                        val item = data.getValue(Book::class.java)

                        if (item != null) {
                            item.id = data.key
                            dataList.add(item)
                        }
                    }
                }

                bookAdapter.notifyDataSetChanged()
                updateUI()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun updateCheck(book: Book, state: Boolean) {
        database.child(book.id!!).child("isChecked").setValue(state)
    }

    private fun deleteBook(book: Book) {
        database.child(book.id!!).removeValue()
    }

    private fun openEdit(book: Book) {
        EditTaskDialog(this, database, book).show()
    }

    private fun updateUI() {
        if (dataList.isEmpty()) {
            binding.rvBooks.visibility = View.GONE
            binding.emptyStateLayout.visibility = View.VISIBLE
        } else {
            binding.rvBooks.visibility = View.VISIBLE
            binding.emptyStateLayout.visibility = View.GONE
        }
    }
}