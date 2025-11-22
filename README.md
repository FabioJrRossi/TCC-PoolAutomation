# Sistema de Automação IoT (Esp8266 + Node.js + Android)

![C++](https://img.shields.io/badge/Firmware-C%2B%2B-blue?logo=c%2B%2B)
![PlatformIO](https://img.shields.io/badge/Platform-PlatformIO-orange?logo=platformio)
![Node.js](https://img.shields.io/badge/Server-Node.js-green?logo=node.js)
![Android](<https://img.shields.io/badge/Mobile-Android%20(Java)-3DDC84?logo=android>)

## 📖 Introdução e Visão Geral

Este projeto é uma solução completa de **Internet das Coisas (IoT)** desenvolvida para o controle de atuadores (relés e iluminação RGB) e monitoramento de sensores de temperatura para piscinas.

O sistema opera em uma **arquitetura híbrida**, garantindo robustez e acessibilidade:

1.  **Modo Local (Servidor):** O firmware atua como um servidor WebSocket não-bloqueante, permitindo controle direto e instantâneo dentro da mesma rede Wi-Fi (LAN), garantindo funcionamento mesmo sem conexão com a internet.

2.  **Modo Nuvem (Cliente):** O firmware se conecta a um servidor Node.js remoto via WebSocket Seguro (WSS), permitindo controle de qualquer lugar do mundo. O servidor atua como um broker, retransmitindo mensagens entre o aplicativo Android e o hardware.

---

## 🛠️ 1. Firmware (NodeMCU ESP8266)

O firmware foi desenvolvido em **C++** utilizando o framework Arduino/PlatformIO. Ele gerencia o hardware de forma assíncrona, permitindo a execução simultânea de leitura de sensores, efeitos de LED, automação térmica e comunicação de rede.

### Mapeamento de Hardware e Comandos

A tabela abaixo descreve a relação entre os pinos físicos da NodeMCU, sua função no circuito e o comando JSON correspondente.

| Componente | Pino Físico | Função                            | Chave JSON (Comando)         |  Tipo de Dado  |
| :--------- | :---------: | :-------------------------------- | :--------------------------- | :------------: |
| **Config** | D0 (GPIO16) | Chave Seletora (Modo Nuvem/Local) | N/A (Hardware)               | Digital Input  |
| **Relé 1** | D6 (GPIO12) | Controle da **Cascata (Fall)**    | `"relayFall"`                |    Boolean     |
| **Relé 2** | D5 (GPIO14) | Controle do **Filtro**            | `"relayFilter"`              |    Boolean     |
| **Relé 3** | D2 (GPIO4)  | Controle da **Hidro**             | `"relayHydro"`               |    Boolean     |
| **Relé 4** | D1 (GPIO5)  | Controle do **Aquecimento (Hot)** | `"relayHot"`                 |    Boolean     |
| **LED R**  | D3 (GPIO0)  | Canal Vermelho (Red)              | `"rgbColor"` (Valor: 2)      |    Integer     |
| **LED G**  | D7 (GPIO13) | Canal Verde (Green)               | `"rgbColor"` (Valor: 3)      |    Integer     |
| **LED B**  | D8 (GPIO15) | Canal Azul (Blue)                 | `"rgbColor"` (Valor: 5)      |    Integer     |
| **Sensor** | D4 (GPIO2)  | Seletor do Multiplexador          | N/A (Controle Interno)       | Digital Output |
| **Sensor** |  A0 (ADC0)  | Leitura Analógica de Temperatura  | `"sensorOne"`, `"sensorTwo"` |     Double     |

> **Notas de Comandos:**
>
> - `"autoHeat"` (Boolean): Ativa a automação de aquecimento solar embarcada na placa.
> - `"rgbStrobe"` (Boolean): Ativa o efeito estroboscópico nos LEDs.
> - `"rgbColor"`(Integer): Quando for 1 ativa o efeito _ColorLoop_ (troca de cores automática).
>   > - 0 = Led desligado.
>   > - 1 = Loop de cores.
>   > - 2 = Vermelho
>   > - 3 = Verde.
>   > - 4 = Azul.
>   > - 5 = Turquesa.
>   > - 6 = Laranja.
>   > - 7 = Roxo.

> **Notas de Hardware:**
>
> - `"CI 74HC4052"`: Circuito integrado utilizado para multiplexar a porta analógica A0 e permitir a leitura de mais sensores.

### Principais Bibliotecas e Funções

- **Externas:**

  - `ESP8266WiFi.h`: Gerencia a conexão Wi-Fi e configurações de IP estático.
  - `ArduinoWebsockets.h` (Gilmaimon): Cliente WebSocket leve usado para a conexão segura (SSL/TLS) com a **Nuvem**.
  - `WebSocketsServer.h` (Links2004): Servidor WebSocket assíncrono usado para a conexão **Local**, garantindo que o processador não trave aguardando conexões.
  - `ArduinoJson.h` (v7): Serialização e desserialização eficiente de objetos JSON.

- **Customizadas (Desenvolvidas para o Projeto):**
  - `WebSocketController`: Orquestrador do sistema. Gerencia o modo híbrido (Cliente/Servidor), reconexão automática e a lógica de automação solar (Diferencial de Temperatura).
  - `RelayControl`: Gerencia os 4 relés com proteção de estado.
  - `RGBLed`: Controla o PWM dos LEDs com timers independentes para efeitos visuais sem uso de `delay()`.
  - `SB70Sensor`: Implementa leitura multiplexada (CI 74HC4052) com estabilização de sinal e média de leituras para evitar ruídos no ADC.

---

## ☁️ 2. Servidor Nuvem (Node.js)

O servidor atua como um _broker_ de mensagens em tempo real, hospedado na plataforma **Render**.

### Estrutura e Bibliotecas

- **`express`**: Framework web utilizado para criar o servidor HTTP e rotas de _Health Check_ (para manter o serviço ativo).
- **`ws`**: Biblioteca robusta de WebSocket.
  - **Broadcast**: Implementa a replicação de mensagens: tudo que chega de um cliente (App ou Placa) é retransmitido para todos os outros conectados.
  - **Heartbeat**: Implementação de Ping/Pong para manter a conexão viva através de Load Balancers.
- **`model.js`**: Define o Schema de dados padrão.
- **`controller.js`**: Manipula a validação e atualização do estado do sistema.

---

## 📱 3. Aplicativo Mobile (Android)

Interface de controle desenvolvida em Java nativo, focada em experiência de usuário (Material Design) e feedback em tempo real.

### Estrutura e Bibliotecas

- **Bibliotecas:**

  - `OkHttp3`: Cliente HTTP/WebSocket moderno. Gerencia timeouts, falhas de rede e a lógica de _Heartbeat_ no lado do cliente.
  - `Gson`: Conversão de objetos Java para JSON.

- **Arquitetura:**
  - **`WebSocketClient` (Singleton)**: Gerencia a conexão única. Implementa lógica de reconexão inteligente e _Thread Safety_ para operações de rede.
  - **`UserControlStatus`**: Classe estática que mantém a "Verdade Única" (Single Source of Truth) do estado dos dispositivos e armazena o histórico de logs.
  - **`FragHome`**: Tela principal com lógica de proteção visual para o modo "Auto Aquecimento" (bloqueia botão manual se automático estiver ativo).
  - **Atualização de UI**: Utiliza `Handler` e `Runnable` para atualizar a interface a cada 1 segundo sem bloquear a Thread Principal (evitando erros ANR).

---

## 🚀 Como Utilizar

1.  **Firmware:**

    - Configure as credenciais Wi-Fi no arquivo `websocket_controller.cpp` (ou `main.cpp`).
    - Defina o IP/URL do servidor Node.js.
    - Compile e faça upload via PlatformIO.

2.  **Servidor:**

    - Execute `npm install`.
    - Inicie com `node server.js`.

3.  **App Android:**
    - Configure o IP local da NodeMCU (`ws://...`) e a URL da nuvem (`wss://...`) em `WebSocketClient.java`.
    - Compile o APK via Android Studio.
