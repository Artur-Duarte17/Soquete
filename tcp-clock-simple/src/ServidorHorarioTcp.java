import java.io.*;
import java.net.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Autor: Artur
 * Data: 20/03/2026
 * Resumo: Servidor TCP single-thread que aceita uma conexao por vez, processa
 * a regiao enviada pelo cliente e devolve a data/hora formatada.
 *
 * @author Artur
 */
public class ServidorHorarioTcp {
    private static final DateTimeFormatter FORMATADOR =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss z");

    public static void main(String[] args) {
        int port = 12345;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Servidor esperando conexoes na porta " + port + "...");
            while (true) {
                try (Socket clientSocket = serverSocket.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                     BufferedWriter out = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))) {

                    System.out.println("Cliente conectado: " + clientSocket.getInetAddress());

                    String receivedMessage = in.readLine();
                    if (receivedMessage != null) {
                        System.out.println("Recebido: " + receivedMessage);
                        String resposta = "";

                        try {
                            ZonedDateTime horaAtual = ZonedDateTime.now(ZoneId.of(receivedMessage));
                            resposta = horaAtual.format(FORMATADOR);
                        } catch (Exception ex) {
                            resposta = "Erro: regiao invalida -> " + receivedMessage;
                        }

                        out.write(resposta + "\n");
                        out.flush();
                    }
                } catch (IOException e) {
                    System.out.println("Erro na comunicacao com o cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao iniciar o servidor: " + e.getMessage());
        }
    }
}
