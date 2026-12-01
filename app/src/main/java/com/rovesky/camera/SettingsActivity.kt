package com.rovesky.camera

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    private lateinit var editIp: EditText
    private lateinit var editPort: EditText
    private lateinit var editUser: EditText
    private lateinit var editPassword: EditText
    private lateinit var editChannel: EditText
    private lateinit var editSubtype: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        editIp = findViewById(R.id.edit_ip)
        editPort = findViewById(R.id.edit_port)
        editUser = findViewById(R.id.edit_user)
        editPassword = findViewById(R.id.edit_password)
        editChannel = findViewById(R.id.edit_channel)
        editSubtype = findViewById(R.id.edit_subtype)

        val prefs = getSharedPreferences(Config.PREFS, MODE_PRIVATE)
        editIp.setText(prefs.getString("ip", ""))
        editPort.setText(prefs.getString("port", "554"))
        editUser.setText(prefs.getString("user", "admin"))
        editPassword.setText(prefs.getString("password", ""))
        editChannel.setText(prefs.getString("channel", "1"))
        editSubtype.setText(prefs.getString("subtype", "1"))

        findViewById<Button>(R.id.btn_save).setOnClickListener {
            prefs.edit()
                .putString("ip", editIp.text.toString().trim())
                .putString("port", editPort.text.toString().trim().ifEmpty { "554" })
                .putString("user", editUser.text.toString().trim())
                .putString("password", editPassword.text.toString())
                .putString("channel", editChannel.text.toString().trim().ifEmpty { "1" })
                .putString("subtype", editSubtype.text.toString().trim().ifEmpty { "1" })
                .apply()
            finish()
        }
    }
}
