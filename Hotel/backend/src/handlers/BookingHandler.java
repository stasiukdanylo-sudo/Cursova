package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import database.Database;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class BookingHandler implements HttpHandler {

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

            String method =
                    exchange
                            .getRequestMethod();

            if (method.equals("POST")) {

                Scanner scanner =
                        new Scanner(
                                exchange.getRequestBody()
                        );

                String body =
                        scanner.useDelimiter("\\A")
                                .next();

                String[] data =
                        body.split(",");

                int userId =
                        Integer.parseInt(data[0]);

                int roomId =
                        Integer.parseInt(data[1]);

                String startDate =
                        data[2];

                String endDate =
                        data[3];

                if (
                        startDate.isEmpty()
                                ||
                                endDate.isEmpty()
                ) {

                    response =
                            "{\"success\":false,"
                                    +
                                    "\"message\":\"Choose dates\"}";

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

                    return;
                }

                Date newStart =
                        Date.valueOf(startDate);

                Date newEnd =
                        Date.valueOf(endDate);

                if (
                        newStart.after(newEnd)
                                ||
                                newStart.equals(newEnd)
                ) {

                    response =
                            "{\"success\":false,"
                                    +
                                    "\"message\":\"Invalid dates\"}";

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

                    return;
                }

                PreparedStatement check =
                        connection.prepareStatement(
                                "SELECT * FROM bookings WHERE room_id=?"
                        );

                check.setInt(1, roomId);

                ResultSet rs =
                        check.executeQuery();

                boolean conflict = false;

                while (rs.next()) {

                    Date oldStart =
                            rs.getDate(
                                    "start_date"
                            );

                    Date oldEnd =
                            rs.getDate(
                                    "end_date"
                            );

                    if (
                            !(newEnd.before(oldStart)
                                    ||
                                    newStart.after(oldEnd))
                    ) {

                        conflict = true;

                        break;
                    }
                }

                if (conflict) {

                    response =
                            "{\"success\":false,"
                                    +
                                    "\"message\":\"Room already booked\"}";

                } else {

                    PreparedStatement ps =
                            connection.prepareStatement(
                                    "INSERT INTO bookings(user_id,room_id,start_date,end_date) VALUES(?,?,?,?)"
                            );

                    ps.setInt(1, userId);

                    ps.setInt(2, roomId);

                    ps.setDate(
                            3,
                            Date.valueOf(startDate)
                    );

                    ps.setDate(
                            4,
                            Date.valueOf(endDate)
                    );

                    ps.executeUpdate();

                    response =
                            "{\"success\":true}";
                }
            }

            if (method.equals("DELETE")) {

                String query =
                        exchange
                                .getRequestURI()
                                .getQuery();

                int bookingId =
                        Integer.parseInt(
                                query.split("=")[1]
                        );

                PreparedStatement ps =
                        connection.prepareStatement(
                                "DELETE FROM bookings WHERE id=?"
                        );

                ps.setInt(1, bookingId);

                ps.executeUpdate();

                response =
                        "{\"success\":true}";
            }

            if (method.equals("GET")) {

                String query =
                        exchange
                                .getRequestURI()
                                .getQuery();

                int userId =
                        Integer.parseInt(
                                query.split("=")[1]
                        );

                PreparedStatement ps =
                        connection.prepareStatement(
                                "SELECT * FROM bookings WHERE user_id=?"
                        );

                ps.setInt(1, userId);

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