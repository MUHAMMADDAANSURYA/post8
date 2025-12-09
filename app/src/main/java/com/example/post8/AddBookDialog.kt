package com.example.post8

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.example.post8.databinding.UploadDialogBinding
import java.text.SimpleDateFormat
import java.util.*

class AddBookDialog(
    private val context: Context,
    private val booksRef: DatabaseReference
) {

    fun show() {
        // Inflate Layout
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        // Setup DatePicker for release date
        dialogBinding.editTextRelease.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance().apply {
                        set(selectedYear, selectedMonth, selectedDay)
                    }
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    dialogBinding.editTextRelease.setText(dateFormat.format(selectedCalendar.time))
                },
                year, month, day
            )
            datePickerDialog.show()
        }

        // Create Dialog
        MaterialAlertDialogBuilder(context)
            .setTitle("Tambah Buku")
            .setView(dialogBinding.root)
            .setPositiveButton("Tambah") { dialog, _ ->

                val title = dialogBinding.editTextTitleBook.text.toString()
                val release = dialogBinding.editTextRelease.text.toString()
                val description =
                    dialogBinding.editTextDescription.text.toString()  // Ambil deskripsi

                // Validate input
                if (title.isEmpty() || release.isEmpty()) {
                    Toast.makeText(context, "Isi semua data!", Toast.LENGTH_SHORT).show()
                } else {
                    // Save data to Firebase including description
                    saveDataToFirebase(title, release, description)
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // Save data to Firebase
    private fun saveDataToFirebase(title: String, release: String, description: String) {
        // Convert release date to a standard format (e.g. yyyy-MM-dd)
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val newReleaseDate = try {
            val date = dateFormat.parse(release)
            val newFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            newFormat.format(date!!)
        } catch (e: Exception) {
            Toast.makeText(context, "Format tanggal salah!", Toast.LENGTH_SHORT).show()
            return
        }

        val id = booksRef.push().key
        val newBook = Book(title, newReleaseDate, description)  // Menambahkan deskripsi

        id?.let {
            booksRef.child(it).setValue(newBook)
                .addOnSuccessListener {
                    Toast.makeText(context, "Data berhasil ditambah!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(context, "Gagal menambah data: ${error.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

}
