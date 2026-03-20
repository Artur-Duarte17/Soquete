import java.io.*;
import java.net.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Autor: Artur
 * Data: 20/03/2026
 * Resumo: Servidor TCP concorrente que cria uma nova thread para cada cliente
 * conectado, liberando o loop principal para aceitar novas conexoes.
 *
 * @author Artur
 */
public class ServidorHorarioTcpConcorrente {
    private static final DateTimeFormatter FORMATADOR =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss z");

    public static void main(String[] args) {
        int port = 12345;
        AtomicInteger contadorThreads = new AtomicInteger(1);
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Servidor multithread esperando conexoes na porta " + port + "...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                Thread threadCliente = new Thread(
                        new Atendente(clientSocket),
                        "Cliente-" + contadorThreads.getAndIncrement()
                );
                threadCliente.start();
            }
        } catch (IOException e) {
            System.out.println("Erro ao iniciar o servidor: " + e.getMessage());
        }
    }

    public static String formatarHorario(String regiao) {
        try {
            ZonedDateTime horaAtual = ZonedDateTime.now(ZoneId.of(regiao));
            return horaAtual.format(FORMATADOR);
        } catch (Exception ex) {
            return "Erro: regiao invalida -> " + regiao;
        }
    }
}

/**
 * Autor: Artur
 * Data: 20/03/2026
 * Resumo: Thread responsavel por atender um cliente especifico, registrando no
 * console qual thread esta processando qual IP/porta.
 *
 * @author Artur
 */
class Atendente implements Runnable {
    private Socket clientSocket;

    public Atendente(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        String cliente = clientSocket.getInetAddress().getHostAddress() + ":" + clientSocket.getPort();
        String nomeThread = Thread.currentThread().getName();

        System.out.println("Thread " + nomeThread + " atendendo cliente " + cliente);

        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))) {

            String receivedMessage = in.readLine();
            if (receivedMessage != null) {
                String resposta = ServidorHorarioTcpConcorrente.formatarHorario(receivedMessage);

                out.write(resposta + "\n");
                out.flush();
            }
        } catch (IOException e) {
            System.out.println("Erro na comunicacao com o cliente: " + e.getMessage());
        } finally {
            System.out.println("Thread " + nomeThread + " finalizou cliente " + cliente);
            try {
                if (clientSocket != null) {
                    clientSocket.close();
                }
            } catch (IOException e) {
            }
        }
    }
}
