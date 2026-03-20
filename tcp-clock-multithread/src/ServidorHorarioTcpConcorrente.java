import java.io.*;
import java.net.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class ServidorHorarioTcpConcorrente {
    public static void main(String[] args) {
        int port = 12345;
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Servidor multithread esperando conexoes na porta " + port + "...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Cliente conectado: " + clientSocket.getInetAddress());

                new Thread(new Atendente(clientSocket)).start();
            }
        } catch (IOException e) {
            System.out.println("Erro ao iniciar o servidor: " + e.getMessage());
        }
    }
}

class Atendente implements Runnable {
    private Socket clientSocket;

    public Atendente(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             BufferedWriter out = new BufferedWriter(new OutputStreamWriter(clientSocket.getOutputStream()))) {

            String receivedMessage = in.readLine();
            if (receivedMessage != null) {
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
        } finally {
            try {
                if (clientSocket != null) {
                    clientSocket.close();
                }
            } catch (IOException e) {
            }
        }
    }
}
