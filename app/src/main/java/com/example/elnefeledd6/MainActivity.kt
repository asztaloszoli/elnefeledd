package com.example.elnefeledd6

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.elnefeledd6.data.Note
import com.example.elnefeledd6.databinding.ActivityMainBinding
import com.example.elnefeledd6.databinding.DialogEditNoteBinding
import com.example.elnefeledd6.viewmodel.NoteViewModel
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: NoteViewModel
    private lateinit var adapter: NoteAdapter
    private val PERMISSION_CODE = 123

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[NoteViewModel::class.java]

        setupUI()
        setupObservers()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            checkNotificationPermission()
        }
    }

    private fun checkNotificationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                PERMISSION_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Értesítési engedély megadva", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Értesítési engedély megtagadva. Egyes funkciók nem fognak működni.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupUI() {
        adapter = NoteAdapter(
            onItemClick = { note -> showEditNoteDialog(note) },
            onDeleteClick = { note -> deleteNote(note) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.addNoteButton.setOnClickListener {
            showEditNoteDialog(null)
        }
    }

    private fun setupObservers() {
        viewModel.allNotes.observe(this) { notes ->
            adapter.submitList(notes)
        }
    }

    private fun showEditNoteDialog(note: Note?) {
        val dialogBinding = DialogEditNoteBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setTitle(if (note == null) "Új jegyzet" else "Jegyzet szerkesztése")
            .setPositiveButton("Mentés", null)
            .setNegativeButton("Mégse", null)
            .create()

        if (note != null) {
            dialogBinding.editTextTitle.setText(note.title)
            dialogBinding.editTextContent.setText(note.content)
        }

        var reminderTime: Long = note?.reminderTime ?: 0

        dialogBinding.buttonSetReminder.setOnClickListener {
            showDateTimePicker { selectedTime ->
                reminderTime = selectedTime
                Toast.makeText(this, "Emlékeztető beállítva", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = dialogBinding.editTextTitle.text.toString()
                val content = dialogBinding.editTextContent.text.toString()

                if (title.isNotEmpty() && content.isNotEmpty()) {
                    val updatedNote = Note(
                        id = note?.id ?: 0,
                        title = title,
                        content = content,
                        reminderTime = reminderTime
                    )

                    if (note == null) {
                        viewModel.insert(updatedNote)
                    } else {
                        viewModel.update(updatedNote)
                    }

                    if (reminderTime > 0) {
                        setReminder(updatedNote)
                    }

                    dialog.dismiss()
                } else {
                    Toast.makeText(this, "Kérjük, töltse ki az összes mezőt",
                        Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    private fun deleteNote(note: Note) {
        AlertDialog.Builder(this)
            .setTitle("Jegyzet törlése")
            .setMessage("Biztosan törölni szeretné ezt a jegyzetet?")
            .setPositiveButton("Igen") { _, _ ->
                viewModel.delete(note)
                cancelReminder(note)
            }
            .setNegativeButton("Nem", null)
            .show()
    }

    private fun showDateTimePicker(callback: (Long) -> Unit) {
        val currentDateTime = Calendar.getInstance()
        val startYear = currentDateTime.get(Calendar.YEAR)
        val startMonth = currentDateTime.get(Calendar.MONTH)
        val startDay = currentDateTime.get(Calendar.DAY_OF_MONTH)
        val startHour = currentDateTime.get(Calendar.HOUR_OF_DAY)
        val startMinute = currentDateTime.get(Calendar.MINUTE)

        DatePickerDialog(this, { _, year, month, day ->
            TimePickerDialog(this, { _, hour, minute ->
                val pickedDateTime = Calendar.getInstance()
                pickedDateTime.set(year, month, day, hour, minute)
                callback(pickedDateTime.timeInMillis)
            }, startHour, startMinute, true).show()
        }, startYear, startMonth, startDay).show()
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun setReminder(note: Note) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Toast.makeText(this, "Értesítési engedély szükséges az emlékeztető beállításához", Toast.LENGTH_LONG).show()
                return
            }
        }

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, ReminderReceiver::class.java).apply {
            putExtra("NOTE_ID", note.id)
            putExtra("NOTE_TITLE", note.title)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            note.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExact(AlarmManager.RTC_WAKEUP, note.reminderTime, pendingIntent)
    }

    private fun cancelReminder(note: Note) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            note.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
    }
}