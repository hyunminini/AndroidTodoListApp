package com.example.myapplication

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import net.zetetic.database.sqlcipher.SQLiteDatabase

class MainActivity : AppCompatActivity() {

    private lateinit var db: SQLiteDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)


        System.loadLibrary("sqlcipher");

        // 1️⃣ DB 열기 (최신 공식 방식)
        db = SQLiteDatabase.openOrCreateDatabase(
            getDatabasePath("todo.db"),
            "my_secure_password",
            null,
            null,
            null
        )

        // 2️⃣ 테이블 생성
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS todo_table (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT
            )
            """.trimIndent()
        )

        // 3️⃣ UI 요소
        val input = findViewById<EditText>(R.id.todoInput)
        val button = findViewById<Button>(R.id.addButton)
        val recyclerView = findViewById<RecyclerView>(R.id.todoList)

        val todoList = mutableListOf<Todo>()
        val adapter = TodoAdapter(todoList)
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 4️⃣ 앱 시작 시 DB에서 Todo 불러오기 + 로그
        val cursor = db.rawQuery("SELECT * FROM todo_table", null)
        while (cursor.moveToNext()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
            todoList.add(Todo(name))
            Log.d("SQLCipherTodo", "Loaded from DB: $name")
        }
        adapter.notifyDataSetChanged()
        cursor.close()

        // 5️⃣ 버튼 클릭 시 DB + 리스트 + 로그
        button.setOnClickListener {
            val text = input.text.toString().trim()
            if (text.isNotBlank()) {
                db.execSQL("INSERT INTO todo_table (name) VALUES (?)", arrayOf(text))

                todoList.add(Todo(text))
                adapter.notifyItemInserted(todoList.size - 1)

                Log.d("SQLCipherTodo", "Inserted into DB: $text")
                input.text.clear()
            }
        }

        // 6️⃣ 안전 영역
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        db.close()
    }
}