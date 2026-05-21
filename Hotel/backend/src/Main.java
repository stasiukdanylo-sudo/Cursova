import com.sun.net.httpserver.HttpServer;

import database.Database;
import handlers.AdminHandler;
import handlers.AuthHandler;
import handlers.BookingHandler;
import handlers.RoomHandler;

import java.net.InetSocketAddress;

public class Main {

    public static void main(String[] args)
            throws Exception {

        System.setProperty(
                "file.encoding",
                "UTF-8"
        );

        HttpServer server =
                HttpServer.create(
                        new InetSocketAddress(8888),
                        0
                );

        server.createContext(
                "/rooms",
                new RoomHandler()
        );

        server.createContext(
                "/register",
                new AuthHandler()
        );

        server.createContext(
                "/login",
                new AuthHandler()
        );

        server.createContext(
                "/book",
                new BookingHandler()
        );

        server.createContext(
                "/admin/rooms",
                new AdminHandler()
        );

        server.createContext(
                "/admin/bookings",
                new AdminHandler()
        );

        server.setExecutor(null);

        System.out.println("Server started!");

        server.start();
    }
}