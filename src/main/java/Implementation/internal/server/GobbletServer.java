package implementation.internal.server;

import implementation.internal.server.internal.HttpWebServer;

public class GobbletServer {
    public static void main(String[] args) {
        HttpWebServer server = new HttpWebServer(8081, GobbletRequestHandler::new);
        server.start();
    }
}
