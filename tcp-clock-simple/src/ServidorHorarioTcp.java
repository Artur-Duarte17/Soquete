import java.io.*;
import java.net.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class ServidorHorarioTcp {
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
                            resposta = horaAtual.toString();
                        } catch (Exception ex) {
                            resposta = "Regiao invalida";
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
