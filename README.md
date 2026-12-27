# Despertador 7h

Aplicativo Android nativo em **Kotlin + Jetpack Compose** projetado para acordar todos os dias às **07:00 da manhã**, com visual translúcido inspirado em **Liquid Glass**, animação solar em tempo real e suporte completo em português brasileiro (`pt-BR`).

## Funcionalidades

- **Alarme diário automático às 07:00**: Utiliza `AlarmManager.setAlarmClock` com reagendamento diário automático e restauração após reinicialização do aparelho (`BootReceiver`).
- **Tela de despertar em tela cheia (`AlarmActivity`)**: Acende a tela mesmo bloqueada, exibe hora atual, título e mensagem personalizada, com botões de **Desligar Alarme** e **Soneca**.
- **Serviço de áudio e vibração (`AlarmService`)**: Reproduz o toque padrão de alarme em loop pelo canal de alarme (`USAGE_ALARM`), vibração configurável e notificação de alta prioridade com ações rápidas.
- **Relógio em tempo real (Andaraí - BA)**: Cartão dedicado no topo exibindo hora, segundos e indicador AM/PM no fuso `America/Bahia`.
- **Cenário solar animado**: Sol realista nascendo à direita, percorrendo o céu com corona e raios luminosos e se pondo atrás das colinas à esquerda.
- **Temas dinâmicos**: Seleção imediata entre **Pôr do Sol**, **Oceano** e **Floresta** na aba de Configurações (claro e escuro).

## Estrutura do Projeto

- `app/src/main/java/com/example/MainActivity.kt` — Ponto de entrada e gerenciamento da permissão de notificações.
- `app/src/main/java/com/example/ui/ReminderScreen.kt` — Tela principal, cartão solar, relógio de Andaraí - BA e modal de Configurações.
- `app/src/main/java/com/example/ui/theme/` — Esquemas de cores, tipografia (`Outfit` e `Plus Jakarta Sans`) e componentes `LiquidGlass`.
- `app/src/main/java/com/example/ReminderScheduler.kt` — Agendamento exato do alarme das 07:00 e da soneca.
- `app/src/main/java/com/example/AlarmService.kt` — Foreground Service para reprodução do toque, vibração e notificação.
- `app/src/main/java/com/example/AlarmActivity.kt` — Interface de alarme tocando sobre a tela de bloqueio.

## Como Compilar

### Requisitos
- Android Studio (Koala ou superior)
- JDK 11+
- Android SDK (`minSdk 24`, `targetSdk 37`)

### Gerar APK Debug via linha de comando
```bash
./gradlew assembleDebug
```

O APK será gerado em `app/build/outputs/apk/debug/`.
