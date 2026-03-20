import java.io.*;
import java.net.*;

/**
 * Autor: Artur
 * Data: 20/03/2026
 * Resumo: Cliente UDP que envia uma regiao ao servidor e aguarda a resposta
 * por ate 5 segundos antes de informar que o servidor esta indisponivel.
 *
 * @author Artur
 */
public class ClienteHorarioUdp {
    public static void main(String args[]) {
        DatagramSocket aSocket = null;
        try {
            aSocket = new DatagramSocket();
            aSocket.setSoTimeout(5000);

            String regiao = args.length > 0 ? args[0] : "America/Sao_Paulo";
            byte[] msg = regiao.getBytes();

            InetAddress aHost = InetAddress.getByName("localhost");
            int serverPort = 6789;

            DatagramPacket request = new DatagramPacket(msg, msg.length, aHost, serverPort);
            aSocket.send(request);

            byte[] buffer = new byte[1024];
            DatagramPacket reply = new DatagramPacket(buffer, buffer.length);
            aSocket.receive(reply);

            System.out.println("Reply: " + new String(reply.getData(), 0, reply.getLength()));
        } catch (SocketTimeoutException e) {
            System.out.println("Servidor ocupado ou offline");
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
