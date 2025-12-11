package com.example.prak8_310

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import com.google.firebase.database.DatabaseReference
import com.example.prak8_310.databinding.UploadDialogBinding

class AddBookDialog(
    context: Context,
    private val ref: DatabaseReference
) : Dialog(context) {

    private lateinit var binding: UploadDialogBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = UploadDialogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setBackgroundDrawableResource(android.R.color.transparent)
        setCancelable(true)

        val width = (context.resources.displayMetrics.widthPixels * 0.9).toInt() // 90% layar
        val height = WindowManager.LayoutParams.WRAP_CONTENT
        window?.setLayout(width, height)

        binding.btnPickDate.setOnClickListener {
            val cal = java.util.Calendar.getInstance()
            val picker = android.app.DatePickerDialog(
                context,
                { _, y, m, d ->
                    val mm = m + 1
                    binding.etDeadline.setText("$d/$mm/$y")
                },
                cal.get(java.util.Calendar.YEAR),
                cal.get(java.util.Calendar.MONTH),
                cal.get(java.util.Calendar.DAY_OF_MONTH)
            )
            picker.datePicker.minDate = System.currentTimeMillis()
            picker.show()
        }

        binding.btnCancel.setOnClickListener { dismiss() }

        binding.btnSave.setOnClickListener {
            val title = binding.etTitle.text.toString()
            val desc = binding.etDescription.text.toString()
            val date = binding.etDeadline.text.toString()

            if (title.isEmpty()) {
                Toast.makeText(context, "Judul tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val id = ref.push().key ?: return@setOnClickListener

            val item = Book(
                id = id,
                title = title,
                desc = desc,
                releaseDate = date,
                isChecked = false
            )

            ref.child(id).setValue(item)
                .addOnSuccessListener {
                    Toast.makeText(context, "Berhasil ditambah!", Toast.LENGTH_SHORT).show()
                    dismiss()
                }
                .addOnFailureListener {
                    Toast.makeText(context, "Gagal: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}