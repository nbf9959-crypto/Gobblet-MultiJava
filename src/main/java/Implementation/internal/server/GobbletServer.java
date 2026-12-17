package implementation.internal.server;

import implementation.internal.server.internal.HttpWebServer;

public class GobbletServer {

    private final int PORT = 9914; 

    public void execution() {
        HttpWebServer instance = new HttpWebServer(this.PORT, GobbletRequestHandler::new); 
        instance.start(); 
    }
    public static void main(String[] args) {
        GobbletServer server = new GobbletServer(); server.execution();
    }
}
