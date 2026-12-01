# TV-Rovesky

## Câmera Rovesky (app Android TV)

Toca o RTSP da câmera na rede local. Configuração (IP, usuário, senha) é digitada no próprio app, pelo botão Menu do controle.

### Atualização automática
Ao abrir, o app consulta a última release deste repositório (`releases/latest`). Se a tag for maior que a versão instalada e a release tiver um arquivo `.apk`, ele oferece atualizar.

Para publicar uma versão nova:
1. Aumente `versionName` e `versionCode` em `app/build.gradle.kts`.
2. Gere o APK (`./gradlew :app:assembleDebug`) **assinado com a mesma chave de sempre**. Uma chave diferente impede a instalação por cima.
3. No GitHub, crie uma release com tag igual à versão (ex.: `v1.1.1`) e anexe o `.apk`.

O repositório precisa ser público para o app conseguir consultar as releases.
