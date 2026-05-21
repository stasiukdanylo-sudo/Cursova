package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import database.Database;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RoomHandler implements HttpHandler {

    @Override
    public void handle(
            HttpExchange exchange
    ) throws IOException {

        exchange.getResponseHeaders().add(
                "Access-Control-Allow-Origin",
                "*"
        );

        exchange.getResponseHeaders().add(
                "Access-Control-Allow-Methods",
                "GET, POST, DELETE, OPTIONS"
        );

        exchange.getResponseHeaders().add(
                "Access-Control-Allow-Headers",
                "*"
        );

        if (
                exchange
                        .getRequestMethod()
                        .equals("OPTIONS")
        ) {

            exchange.sendResponseHeaders(
                    204,
                    -1
            );

            return;
        }

        String response = "";

        try {

            Connection connection =
                    Database.connect();

            PreparedStatement ps =
                    connection.prepareStatement(
                            "SELECT * FROM rooms"
                    );

            ResultSet rs =
                    ps.executeQuery();

            response = "[";

            boolean first = true;

            while (rs.next()) {

                if (!first) {

                    response += ",";
                }

                response +=
                        "{"
                                +
                                "\"id\":"
                                + rs.getInt("id")
                                + ","
                                +
                                "\"title\":\""
                                + rs.getString("title")
                                + "\","
                                +
                                "\"type\":\""
                                + rs.getString("type")
                                + "\","
                                +
                                "\"price\":"
                                + rs.getInt("price")
                                +
                                "}";

                first = false;
            }

            response += "]";

        } catch (Exception e) {

            e.printStackTrace();

            response =
                    "{\"error\":\"Database error\"}";
        }

        byte[] bytes =
                response.getBytes();

        exchange.sendResponseHeaders(
                200,
                bytes.length
        );

        OutputStream os =
                exchange.getResponseBody();

        os.write(bytes);

        os.close();
    }
}