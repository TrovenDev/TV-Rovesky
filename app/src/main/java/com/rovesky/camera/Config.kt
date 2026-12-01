package com.rovesky.camera

/**
 * Endereço RTSP da câmera na rede local.
 * Troque usuário, senha e IP pelos da sua câmera.
 * subtype=1 é a substream (menor resolução, mais estável na TV); subtype=0 é a principal.
 */
object Config {
    const val RTSP_URL = "rtsp://admin:SENHA@192.168.0.100:554/cam/realmonitor?channel=1&subtype=1"

    /** Tempo de espera antes de tentar reconectar após queda. */
    const val RECONNECT_DELAY_MS = 3000L
}
