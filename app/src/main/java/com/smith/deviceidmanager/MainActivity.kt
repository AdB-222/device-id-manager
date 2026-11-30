package com.smith.deviceidmanager

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.DataOutputStream
import java.io.InputStreamReader
import java.util.Locale
import java.util.Random

class MainActivity : AppCompatActivity() {

    private lateinit var tvCurrentId: TextView
    private lateinit var etCustomId: EditText
    private lateinit var prefs: SharedPreferences

    companion object {
        private const val PREFS_NAME = "device_id_manager"
        private const val KEY_BACKUP_ID = "backup_android_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        tvCurrentId = findViewById(R.id.tvCurrentId)
        etCustomId = findViewById(R.id.etCustomId)

        val btnRefresh: Button = findViewById(R.id.btnRefresh)
        val btnRandom: Button = findViewById(R.id.btnRandom)
        val btnApplyCustom: Button = findViewById(R.id.btnApplyCustom)
        val btnBackup: Button = findViewById(R.id.btnBackup)
        val btnRestore: Button = findViewById(R.id.btnRestore)
        val btnReboot: Button = findViewById(R.id.btnReboot)

        refreshCurrentId()

        btnRefresh.setOnClickListener { refreshCurrentId() }

        btnRandom.setOnClickListener {
            val newId = generateRandomAndroidId()
            etCustomId.setText(newId)
            Toast.makeText(this, "ID acak dibuat: $newId", Toast.LENGTH_SHORT).show()
        }

        btnApplyCustom.setOnClickListener {
            val newId = etCustomId.text.toString().trim().lowercase(Locale.US)
            if (newId.isEmpty()) {
                Toast.makeText(this, "Masukkan ID dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!isValidAndroidId(newId)) {
                Toast.makeText(
                    this,
                    "ID harus 16 karakter heksadesimal (0-9, a-f)",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }
            applyAndroidId(newId)
        }

        btnBackup.setOnClickListener {
            val current = getAndroidId()
            if (current.isNullOrEmpty()) {
                Toast.makeText(this, "Tidak bisa membaca Android ID", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            prefs.edit().putString(KEY_BACKUP_ID, current).apply()
            Toast.makeText(this, "Backup tersimpan: $current", Toast.LENGTH_LONG).show()
        }

        btnRestore.setOnClickListener {
            val backup = prefs.getString(KEY_BACKUP_ID, null)
            if (backup.isNullOrEmpty()) {
                Toast.makeText(this, "Belum ada backup", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            applyAndroidId(backup)
        }

        btnReboot.setOnClickListener {
            val result = runSuCommand("reboot")
            if (!result) {
                Toast.makeText(this, "Gagal reboot (butuh root)", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun refreshCurrentId() {
        val id = getAndroidId()
        tvCurrentId.text = if (id.isNullOrEmpty()) "Tidak bisa dibaca" else id
    }

    private fun getAndroidId(): String? {
        return try {
            Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        } catch (e: Exception) {
            null
        }
    }

    private fun generateRandomAndroidId(): String {
        val hex = "0123456789abcdef"
        val random = Random()
        val sb = StringBuilder()
        repeat(16) { sb.append(hex[random.nextInt(16)]) }
        return sb.toString()
    }

    private fun isValidAndroidId(id: String): Boolean {
        if (id.length != 16) return false
        return id.all { it in '0'..'9' || it in 'a'..'f' }
    }

    private fun applyAndroidId(newId: String) {
        // Simpan backup otomatis sebelum mengubah, kalau belum ada backup
        val current = getAndroidId()
        if (!current.isNullOrEmpty() && prefs.getString(KEY_BACKUP_ID, null).isNullOrEmpty()) {
            prefs.edit().putString(KEY_BACKUP_ID, current).apply()
        }

        val ok = runSuCommand("settings put secure android_id $newId")
        if (ok) {
            Toast.makeText(
                this,
                "Android ID diubah ke $newId. Reboot HP untuk menerapkan penuh.",
                Toast.LENGTH_LONG
            ).show()
            refreshCurrentId()
        } else {
            Toast.makeText(
                this,
                "Gagal mengubah. Pastikan HP sudah root dan beri akses root ke aplikasi ini.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * Menjalankan satu perintah shell sebagai root (su).
     * Mengembalikan true kalau perintah selesai dengan exit code 0.
     */
    private fun runSuCommand(command: String): Boolean {
        return try {
            val process = Runtime.getRuntime().exec("su")
            val os = DataOutputStream(process.outputStream)
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            os.writeBytes(command + "\n")
            os.writeBytes("exit\n")
            os.flush()
            // Baca output (buang saja, tapi harus dibaca supaya tidak deadlock)
            try {
                while (reader.readLine() != null) {
                    // buang
                }
            } catch (ignored: Exception) {
            }
            val exitCode = process.waitFor()
            os.close()
            exitCode == 0
        } catch (e: Exception) {
            false
        }
    }
}
