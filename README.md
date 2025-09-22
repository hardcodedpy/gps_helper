# GPS Helper Plugin

Plugin Flutter para Android que permite rastrear a **localização do dispositivo** usando `LocationManager`, incluindo:

- Atualizações periódicas de posição
- Cálculo de distância percorrida
- Tempo decorrido desde o início do rastreamento
- Armazenamento e envio da rota completa (`routePoints`)
- Solicitação de permissões diretamente no Android
- Compatível com Android 6+ (runtime permissions)

> ⚠️ Este plugin atualmente é **somente para Android**.

---

## 📦 Instalação

1. Copie o plugin para o diretório do seu projeto Flutter ou use como package local.
2. Adicione no `pubspec.yaml`:

```yaml
dependencies:
  gps_helper:
    path: ../gps_helper
