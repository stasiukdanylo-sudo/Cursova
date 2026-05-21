package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import database.Database;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class AuthHandler implements HttpHandler {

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

            String path =
                    exchange
                            .getRequestURI()
                            .getPath();

            String method =
                    exchange
                            .getRequestMethod();

            if (
                    path.equals("/register")
                            &&
                            method.equals("POST")
            ) {

                Scanner scanner =
                        new Scanner(
                                exchange.getRequestBody()
                        );

                String body =
                        scanner.useDelimiter("\\A")
                                .next();

                String[] data =
                        body.split(",");

                PreparedStatement ps =
                        connection.prepareStatement(
                                "INSERT INTO users(name,email,password,role) VALUES(?,?,?,?)"
                        );

                ps.setString(1, data[0]);

                ps.setString(2, data[1]);

                ps.setString(3, data[2]);

                ps.setString(4, "client");

                ps.executeUpdate();

                response =
                        "{\"success\":true}";
            }

            if (
                    path.equals("/login")
                            &&
                            method.equals("POST")
            ) {

                Scanner scanner =
                        new Scanner(
                                exchange.getRequestBody()
                        );

                String body =
                        scanner.useDelimiter("\\A")
                                .next();

                String[] data =
                        body.split(",");

                PreparedStatement ps =
                        connection.prepareStatement(
                                "SELECT * FROM users WHERE email=? AND password=?"
                        );

                ps.setString(1, data[0]);

                ps.setString(2, data[1]);

                ResultSet rs =
                        ps.executeQuery();

                if (rs.next()) {

                    response =
                            "{"
                                    +
                                    "\"success\":true,"
                                    +
                                    "\"id\":"
                                    + rs.getInt("id")
                                    + ","
                                    +
                                    "\"name\":\""
                                    + rs.getString("name")
                                    + "\","
                                    +
                                    "\"role\":\""
                                    + rs.getString("role")
                                    + "\""
                                    +
                                    "}";

                } else {

                    response =
                            "{\"success\":false}";
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            response =
                    "{\"error\":\"Server error\"}";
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