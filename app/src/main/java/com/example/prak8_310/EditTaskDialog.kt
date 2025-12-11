package com.example.prak8_310

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import com.google.firebase.database.DatabaseReference
import  com.example.prak8_310.databinding.DialogEditTaskBinding
import java.util.Calendar

class EditTaskDialog(
    context: Context,
    private val ref: DatabaseReference,
    private val book: Book
) : Dialog(context) {

    private lateinit var bind: DialogEditTaskBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = DialogEditTaskBinding.inflate(layoutInflater)
        setContentView(bind.root)

        setCancelable(true)
        window?.setBackgroundDrawableResource(android.R.color.transparent)

        val width = (context.resources.displayMetrics.widthPixels * 0.9).toInt()
        val height = WindowManager.LayoutParams.WRAP_CONTENT
        window?.setLayout(width, height)

        bind.etTitle.setText(book.title)
        bind.etDescription.setText(book.desc)
        bind.etDeadline.setText(book.releaseDate)

        bind.btnPickDate.setOnClickListener {
            showDatePicker()
        }

        bind.btnSave.setOnClickListener {
            saveChanges()
        }

        bind.btnCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()

        val picker = DatePickerDialog(
            context,
            { _, y, m, d ->
                val mm = m + 1
                bind.etDeadline.setText("$d/$mm/$y")
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )

        picker.datePicker.minDate = System.currentTimeMillis()

        picker.show()
    }

    private fun saveChanges() {
        val newTitle = bind.etTitle.text.toString()
        val newDesc = bind.etDescription.text.toString()
        val newDate = bind.etDeadline.text.toString()

        if (newTitle.isEmpty()) {
            Toast.makeText(context, "Judul Tugas tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        val id = book.id
        if (id == null) {
            Toast.makeText(context, "ID tugas tidak ditemukan!", Toast.LENGTH_SHORT).show()
            return
        }

        val updatedBook = Book(
            id = id,
            title = newTitle,
            desc = newDesc,
            releaseDate = newDate,
            isChecked = book.isChecked
        )

        ref.child(id).setValue(updatedBook)
            .addOnSuccessListener {
                Toast.makeText(context, "Berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                dismiss()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Gagal: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}