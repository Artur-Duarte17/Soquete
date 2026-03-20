import java.io.*;
import java.net.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Autor: Artur
 * Data: 20/03/2026
 * Resumo: Servidor UDP que permanece em loop aguardando datagramas com a
 * regiao solicitada e devolve a data/hora formatada ou uma mensagem de erro.
 *
 * @author Artur
 */
public class ServidorHorarioUdp {
    private static final DateTimeFormatter FORMATADOR =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss z");

    public static void main(String args[]) {
        DatagramSocket aSocket = null;
        try {
            aSocket = new DatagramSocket(6789);
            byte[] buffer = new byte[1024];
            System.out.println("Servidor UDP rodando na porta 6789");

            while (true) {
                DatagramPacket request = new DatagramPacket(buffer, buffer.length);
                aSocket.receive(request);

                String regiao = new String(request.getData(), 0, request.getLength());
                String resposta = "";

                try {
                    ZonedDateTime horaAtual = ZonedDateTime.now(ZoneId.of(regiao));
                    resposta = horaAtual.format(FORMATADOR);
                } catch (Exception ex) {
                    resposta = "Erro: regiao invalida -> " + regiao;
                }

                byte[] rep = resposta.getBytes();
                DatagramPacket reply = new DatagramPacket(
                        rep,
                        rep.length,
                        request.getAddress(),
                        request.getPort()
                );
                aSocket.send(reply);
            }
        } catch (SocketException e) {
            System.out.println("Socket: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("IO: " + e.getMessage());
        } finally {
            if (aSocket != null) {
                aSocket.close();
            }
        }
    }
}
