import java.io.IOException;
import java.io.PrintStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

public class ServidorMetricasUDP {
    public static void main(String[] args) throws IOException {
        System.setOut(new PrintStream(System.out, true, "UTF-8"));
        int puerto = 7070;

        try (DatagramSocket socket = new DatagramSocket(puerto)) {
            System.out.println("Servidor UDP de métricas escuchando en el puerto " + puerto);
            byte[] buffer = new byte[1024];

            while (true) {
                DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                socket.receive(peticion);

                String comando = new String(peticion.getData(), 0, peticion.getLength(), StandardCharsets.UTF_8)
                        .trim().toUpperCase();
                System.out.println("Petición de " + peticion.getAddress() + ":" + peticion.getPort() + " -> " + comando);

                String respuesta = procesar(comando);
                byte[] datos = respuesta.getBytes(StandardCharsets.UTF_8);
                DatagramPacket paquete = new DatagramPacket(datos, datos.length,
                        peticion.getAddress(), peticion.getPort());
                socket.send(paquete);
            }
        }
    }

    private static String procesar(String comando) {
        switch (comando) {
            case "TIME":
                return OffsetDateTime.now().toString(); // ISO-8601
            case "RAM":
                Runtime rt = Runtime.getRuntime();
                long libre = rt.freeMemory();
                long instalada = rt.totalMemory();
                long maxima = rt.maxMemory();
                return "RAM libre=" + mb(libre) + " MB (" + libre + " bytes); instalada=" + mb(instalada)
                        + " MB (" + instalada + " bytes); maxima=" + mb(maxima) + " MB (" + maxima + " bytes)";
            case "PING":
                return "PONG";
            default:
                return "ERROR: COMANDO_DESCONOCIDO";
        }
    }

    private static long mb(long bytes) {
        return bytes / (1024 * 1024);
    }
}
