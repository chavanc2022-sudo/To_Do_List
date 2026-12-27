package com.example.to_do_list

import android.app.AlertDialog
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import org.json.JSONArray

class MainActivity : AppCompatActivity() {
    private lateinit var taskInput: EditText
    private lateinit var addButton: Button
    private lateinit var taskList: ListView

    private val tasks = ArrayList<String>()
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var preferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        taskInput = findViewById(R.id.taskInput)
        addButton = findViewById(R.id.addButton)
        taskList = findViewById(R.id.taskList)

        preferences = getSharedPreferences("TodoData", MODE_PRIVATE)

        loadTasks()

        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            tasks
        )

        taskList.adapter = adapter

        // Add Task
        addButton.setOnClickListener {
            val task = taskInput.text.toString().trim()
            if (task.isNotEmpty()) {
                tasks.add(task)
                adapter.notifyDataSetChanged()

                taskInput.setText("")
                saveTasks()

                Toast.makeText(
                    this,
                    "Task Added Successfully",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                taskInput.error = "Enter a task"
            }
        }

        // Edit Task
        taskList.setOnItemClickListener { _, _, position, _ ->
            val editText = EditText(this).apply {
                setText(tasks[position])
                isSingleLine = true
            }
            AlertDialog.Builder(this)
                .setTitle("Edit Task")
                .setView(editText)
                .setPositiveButton("Update") { _, _ ->
                    val updatedTask = editText.text.toString().trim()
                    if (updatedTask.isNotEmpty()) {
                        tasks[position] = updatedTask
                        adapter.notifyDataSetChanged()
                        saveTasks()

                        Toast.makeText(
                            this,
                            "Task Updated",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            this,
                            "Task cannot be empty",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Delete Task
        taskList.setOnItemLongClickListener { _, _, position, _ ->
            AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Delete") { _, _ ->
                    tasks.removeAt(position)
                    adapter.notifyDataSetChanged()
                    saveTasks()
                    Toast.makeText(
                        this,
                        "Task Deleted",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .setNegativeButton("Cancel", null)
                .show()
            true
        }
    }

    // Save tasks using SharedPreferences
    private fun saveTasks() {
        val jsonArray = JSONArray()
        for (task in tasks) {
            jsonArray.put(task)
        }

        preferences.edit {
            putString("tasks", jsonArray.toString())
        }
    }

    // Load saved tasks
    private fun loadTasks() {
        val savedTasks = preferences.getString("tasks", "[]") ?: "[]"
        try {
            val jsonArray = JSONArray(savedTasks)
            tasks.clear()
            for (i in 0 until jsonArray.length()) {
                tasks.add(jsonArray.getString(i))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
