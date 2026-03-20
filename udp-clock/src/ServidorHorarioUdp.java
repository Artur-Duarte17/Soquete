import java.io.*;
import java.net.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class ServidorHorarioUdp {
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
                    resposta = horaAtual.toString();
                } catch (Exception ex) {
                    resposta = "Regiao Invalida";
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
