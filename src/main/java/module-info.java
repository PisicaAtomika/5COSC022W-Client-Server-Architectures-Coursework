module org.example.module {
    requires jakarta.ws.rs;

    requires org.glassfish.grizzly.http.server;

    requires org.glassfish.jersey.core.server;
    requires org.glassfish.jersey.container.grizzly2.http;

    exports org.example;
}