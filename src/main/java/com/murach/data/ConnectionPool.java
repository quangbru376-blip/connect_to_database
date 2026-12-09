package com.murach.data;

import org.postgresql.ds.PGSimpleDataSource;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.stream.Collectors;

public class ConnectionPool {
    private static ConnectionPool connectionPool;
    private static DataSource dataSource;

    private ConnectionPool() {
        String databaseUrl = getEnv("DATABASE_URL");
        String dbUrl = getEnv("DB_URL");

        if (databaseUrl != null) {
            dataSource = createDataSourceFromEnv(databaseUrl, getEnv("DB_USER"), getEnv("DB_PASSWORD"));
        } else if (dbUrl != null) {
            dataSource = createDataSourceFromEnv(dbUrl, getEnv("DB_USER"), getEnv("DB_PASSWORD"));
        } else {
            try {
                InitialContext ic = new InitialContext();
                dataSource = (DataSource) ic.lookup("java:comp/env/jdbc/murach");
                ic.close();
            } catch (NamingException e) {
                System.out.println(e);
            }
        }
    }

    private static String getEnv(String name) {
        String value = System.getenv(name);
        return (value != null && !value.isBlank()) ? value.trim() : null;
    }

    private static DataSource createDataSourceFromEnv(String rawUrl, String envUser, String envPassword) {
        PGSimpleDataSource ds = new PGSimpleDataSource();

        if (rawUrl.startsWith("jdbc:")) {
            ds.setUrl(rawUrl);
            if (envUser != null) {
                ds.setUser(envUser);
            }
            if (envPassword != null) {
                ds.setPassword(envPassword);
            }
            return ds;
        }

        try {
            URI uri = new URI(rawUrl);
            String user = envUser;
            String password = envPassword;

            String rawUserInfo = uri.getRawUserInfo();
            if (rawUserInfo != null && !rawUserInfo.isEmpty()) {
                String[] parts = rawUserInfo.split(":", 2);
                user = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                if (parts.length > 1) {
                    password = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
                }
            }

            String rawQuery = uri.getRawQuery();
            String query = "";
            if (rawQuery != null && !rawQuery.isBlank()) {
                query = Arrays.stream(rawQuery.split("&"))
                        .filter(p -> !p.isBlank() && !p.startsWith("channel_binding="))
                        .collect(Collectors.joining("&"));
            }
            if (!query.contains("sslmode=")) {
                query = query.isEmpty() ? "sslmode=require" : query + "&sslmode=require";
            }

            String portPart = uri.getPort() > 0 ? ":" + uri.getPort() : "";
            String jdbcUrl = "jdbc:postgresql://" + uri.getHost() + portPart + uri.getRawPath() + "?" + query;

            ds.setUrl(jdbcUrl);
            if (user != null) {
                ds.setUser(user);
            }
            if (password != null) {
                ds.setPassword(password);
            }
            return ds;
        } catch (URISyntaxException e) {
            System.out.println("Invalid DATABASE_URL: " + e.getMessage());
            return null;
        }
    }

    public static synchronized ConnectionPool getInstance() {
        if (connectionPool == null) {
            connectionPool = new ConnectionPool();
        }
        return connectionPool;
    }

    public Connection getConnection() {
        if (dataSource == null) {
            return null;
        }
        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            System.out.println(e);
            return null;
        }
    }

    public void freeConnection(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.close();
        } catch (SQLException e) {
            System.out.println(e);
        }
    }
}
