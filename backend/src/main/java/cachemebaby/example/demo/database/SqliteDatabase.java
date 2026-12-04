package cachemebaby.example.demo.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class SqliteDatabase {
    public interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    public interface Row<T> {
        T read(ResultSet result) throws SQLException;
    }

    private final String url;

    public SqliteDatabase(Path file, String schemaResource) {
        Path absolute = file.toAbsolutePath().normalize();
        url = "jdbc:sqlite:" + absolute;
        try {
            Files.createDirectories(absolute.getParent());
        } catch (IOException e) {
            throw new IllegalStateException("Could not prepare the database at " + absolute, e);
        }
        runScript(schemaResource);
    }

    public void runScript(String resourcePath) {
        write(connection -> {
            runScript(connection, resourcePath);
            return null;
        });
    }

    public static void runScript(Connection connection, String resourcePath) throws SQLException {
        try (InputStream resource = SqliteDatabase.class.getResourceAsStream(resourcePath);
             Statement statement = connection.createStatement()) {
            String sql = new String(Objects.requireNonNull(resource, "Missing " + resourcePath).readAllBytes(),
                    StandardCharsets.UTF_8);
            statement.executeUpdate(sql);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + resourcePath, e);
        }
    }

    public <T> T read(Work<T> work) {
        return transaction("BEGIN", work);
    }

    public <T> T write(Work<T> work) {
        return transaction("BEGIN IMMEDIATE", work);
    }

    private <T> T transaction(String begin, Work<T> work) {
        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA busy_timeout = 10000");
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute(begin);
            try {
                T result = work.run(connection);
                statement.execute("COMMIT");
                return result;
            } catch (SQLException | RuntimeException e) {
                try {
                    statement.execute("ROLLBACK");
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("SQLite database operation failed: " + e.getMessage(), e);
        }
    }

    public static int update(Connection connection, String sql, Object... parameters) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, parameters);
            return statement.executeUpdate();
        }
    }

    public static <T> List<T> query(Connection connection, String sql, Row<T> row, Object... parameters) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, parameters);
            try (ResultSet result = statement.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (result.next()) {
                    rows.add(row.read(result));
                }
                return List.copyOf(rows);
            }
        }
    }

    private static void bind(PreparedStatement statement, Object[] parameters) throws SQLException {
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
    }
}
