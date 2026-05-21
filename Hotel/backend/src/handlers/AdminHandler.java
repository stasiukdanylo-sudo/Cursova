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

public class AdminHandler implements HttpHandler {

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
                    path.equals("/admin/rooms")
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
                                "INSERT INTO rooms(title,type,price) VALUES(?,?,?)"
                        );

                ps.setString(1, data[0]);

                ps.setString(2, data[1]);

                ps.setInt(
                        3,
                        Integer.parseInt(data[2])
                );

                ps.executeUpdate();

                response =
                        "{\"success\":true}";
            }

            if (
                    path.equals("/admin/rooms")
                            &&
                            method.equals("DELETE")
            ) {

                String query =
                        exchange
                                .getRequestURI()
                                .getQuery();

                int roomId =
                        Integer.parseInt(
                                query.split("=")[1]
                        );

                PreparedStatement deleteBookings =
                        connection.prepareStatement(
                                "DELETE FROM bookings WHERE room_id=?"
                        );

                deleteBookings.setInt(
                        1,
                        roomId
                );

                deleteBookings.executeUpdate();

                PreparedStatement deleteRoom =
                        connection.prepareStatement(
                                "DELETE FROM rooms WHERE id=?"
                        );

                deleteRoom.setInt(
                        1,
                        roomId
                );

                deleteRoom.executeUpdate();

                response =
                        "{\"success\":true}";
            }

            if (
                    path.equals("/admin/bookings")
                            &&
                            method.equals("GET")
            ) {

                PreparedStatement ps =
                        connection.prepareStatement(
                                "SELECT * FROM bookings"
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
                                    "\"userId\":"
                                    + rs.getInt("user_id")
                                    + ","
                                    +
                                    "\"roomId\":"
                                    + rs.getInt("room_id")
                                    + ","
                                    +
                                    "\"startDate\":\""
                                    + rs.getDate("start_date")
                                    + "\","
                                    +
                                    "\"endDate\":\""
                                    + rs.getDate("end_date")
                                    + "\""
                                    +
                                    "}";

                    first = false;
                }

                response += "]";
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