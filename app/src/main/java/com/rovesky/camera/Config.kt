package com.rovesky.camera

/**
 * Configuração da câmera guardada no próprio aparelho (SharedPreferences).
 * Preenchida pela tela de configurações do app.
 */
object Config {
    const val PREFS = "camera_prefs"

    /** Tempo de espera antes de tentar reconectar após queda. */
    const val RECONNECT_DELAY_MS = 3000L

    fun buildUrl(
        ip: String,
        port: String,
        user: String,
        password: String,
        channel: String,
        subtype: String
    ): String {
        val auth = if (user.isNotEmpty()) "${enc(user)}:${enc(password)}@" else ""
        return "rtsp://$auth$ip:$port/cam/realmonitor?channel=$channel&subtype=$subtype"
    }

    /** Codifica usuário e senha para que caracteres como @ : / # não quebrem o endereço. */
    private fun enc(value: String): String =
        java.net.URLEncoder.encode(value, "UTF-8").replace("+", "%20")
}
