import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

public class ClienteMetricasUDP {
    public static void main(String[] args) throws IOException {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));
        String host = "127.0.0.1";
        int puerto = 7070;
        InetAddress direccion = InetAddress.getByName(host);

        try (DatagramSocket socket = new DatagramSocket();
             BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in))) {
            socket.setSoTimeout(3000); // 3 segundos de espera como máximo

            System.out.println("Cliente UDP de métricas. Servidor: " + host + ":" + puerto);
            System.out.println("Comandos: TIME, RAM, PING, SALIR");

            while (true) {
                System.out.print("Comando> ");
                String comando = teclado.readLine();
                if (comando == null || comando.trim().equalsIgnoreCase("SALIR")) {
                    break;
                }

                byte[] datos = comando.trim().getBytes(StandardCharsets.UTF_8);
                socket.send(new DatagramPacket(datos, datos.length, direccion, puerto));

                byte[] buffer = new byte[1024];
                DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
                try {
                    socket.receive(respuesta);
                    System.out.println("Respuesta: "
                            + new String(respuesta.getData(), 0, respuesta.getLength(), StandardCharsets.UTF_8));
                } catch (SocketTimeoutException e) {
                    System.out.println("Error: Paquete UDP perdido o servidor inalcanzable");
                }
            }
        }
    }
}
