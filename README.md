# Sistema Distribuido de Relogio Mundial (TCP/UDP)

## Resumo do Projeto

Este projeto implementa um sistema distribuido simples em Java para consulta de horario mundial usando identificadores de fuso, como `America/Sao_Paulo`, `Europe/London` e `Asia/Tokyo`.

A atividade foi separada em tres versoes:

- `udp-clock`: comunicacao UDP, sem conexao, no estilo classico de `DatagramSocket` mostrado em aula.
- `tcp-clock-simple`: comunicacao TCP simples, com atendimento sequencial e `BufferedReader`/`BufferedWriter`.
- `tcp-clock-multithread`: comunicacao TCP com multithread para atender varios clientes ao mesmo tempo.

Em todas as versoes, o cliente envia o nome de uma regiao e o servidor responde com a data e hora formatada. Quando a regiao e invalida, o servidor devolve uma mensagem de erro.

## Organizacao de Pastas

```text
udp-clock/
  src/
    ClienteHorarioUdp.java
    ServidorHorarioUdp.java

tcp-clock-simple/
  src/
    ClienteHorarioTcp.java
    ServidorHorarioTcp.java

tcp-clock-multithread/
  src/
    ClienteHorarioTcp.java
    ServidorHorarioTcpConcorrente.java
```

## Instrucoes de Execucao

### Requisito

Instale um JDK 8 ou superior e garanta que `java` e `javac` estejam disponiveis no terminal.

### 1. Versao UDP

No terminal do servidor:

```powershell
cd udp-clock
if (!(Test-Path bin)) { New-Item -ItemType Directory -Path bin | Out-Null }
javac -d bin src\*.java
java -cp bin ServidorHorarioUdp
```

No terminal do cliente:

```powershell
cd udp-clock
java -cp bin ClienteHorarioUdp America/Sao_Paulo
```

- O cliente envia para `localhost` na porta `6789`.
- O codigo segue o estilo classico com `aSocket`, `request`, `reply` e fechamento no `finally`.
- O cliente usa `setSoTimeout(5000)` e exibe `Servidor ocupado ou offline` se nao houver resposta em 5 segundos.

### 2. Versao TCP Single-Thread

No terminal do servidor:

```powershell
cd tcp-clock-simple
if (!(Test-Path bin)) { New-Item -ItemType Directory -Path bin | Out-Null }
javac -d bin src\*.java
java -cp bin ServidorHorarioTcp
```

No terminal do cliente:

```powershell
cd tcp-clock-simple
java -cp bin ClienteHorarioTcp America/Sao_Paulo
```

- O cliente se conecta em `localhost` na porta `12345`.
- O servidor usa `BufferedReader` e `BufferedWriter`, no estilo dos slides.

### 3. Versao TCP Multithread

No terminal do servidor:

```powershell
cd tcp-clock-multithread
if (!(Test-Path bin)) { New-Item -ItemType Directory -Path bin | Out-Null }
javac -d bin src\*.java
java -cp bin ServidorHorarioTcpConcorrente
```

No terminal do cliente:

```powershell
cd tcp-clock-multithread
java -cp bin ClienteHorarioTcp America/Sao_Paulo
```

- O cliente tambem se conecta em `localhost` na porta `12345`.
- O servidor principal aceita a conexao e repassa o atendimento para uma `Thread`.
- Cada thread registra no console qual nome de thread esta atendendo qual cliente (IP/porta).

## Analise Tecnica

Na versao `tcp-clock-simple`, o servidor atende um cliente por vez. Enquanto uma conexao esta sendo processada, as demais precisam esperar na fila do sistema operacional. Isso tende a aumentar o tempo de espera percebido quando varios clientes tentam se conectar ao mesmo tempo.

Na versao `tcp-clock-multithread`, cada conexao aceita pelo `accept()` e entregue para uma nova `Thread`. Assim, o loop principal volta imediatamente a esperar novos clientes, reduzindo a fila de espera e melhorando a percepcao de desempenho em acessos simultaneos.

Em resumo:

- A versao UDP segue o formato basico de request-reply por datagramas.
- A versao TCP simples e mais direta para entender o fluxo cliente-servidor.
- A versao TCP multithread melhora o atendimento concorrente com uma thread por cliente.
