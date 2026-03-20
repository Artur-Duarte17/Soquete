import java.io.*;
import java.net.*;

/**
 * Autor: Artur
 * Data: 20/03/2026
 * Resumo: Cliente TCP para a versao concorrente que envia a regiao desejada ao
 * servidor e exibe a resposta formatada recebida.
 *
 * @author Artur
 */
public class ClienteHorarioTcp {
    public static void main(String args[]) {
        Socket s = null;
        try {
            int serverPort = 12345;
            String server = "localhost";
            String regiao = args.length > 0 ? args[0] : "America/Sao_Paulo";

            s = new Socket(server, serverPort);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
            BufferedWriter out = new BufferedWriter(new OutputStreamWriter(s.getOutputStream()));

            out.write(regiao + "\n");
            out.flush();

            String data = in.readLine();
            System.out.println("Recebido: " + data);
        } catch (UnknownHostException e) {
            System.out.println("Sock: " + e.getMessage());
        } catch (EOFException e) {
            System.out.println("EOF: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("IO: " + e.getMessage());
        } finally {
            if (s != null) {
                try {
                    s.close();
                } catch (IOException e) {
                    System.out.println("close: " + e.getMessage());
                }
            }
        }
    }
}
