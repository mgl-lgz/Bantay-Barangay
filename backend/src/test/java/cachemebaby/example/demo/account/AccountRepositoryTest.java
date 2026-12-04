package cachemebaby.example.demo.account;

import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountRepositoryTest {
    @Test
    void restartingLocalSetupPreservesProfiles(@TempDir Path directory) throws SQLException {
        Path file = directory.resolve("test.db");
        var accounts = new AccountRepository(file);
        assertTrue(accounts.findById(2).isEmpty());
        accounts.addSampleProfiles();

        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + file);
             var statement = connection.createStatement()) {
            statement.executeUpdate("UPDATE accounts SET full_name = 'Ana Santos' WHERE account_id = 2");
        }

        var reopened = new AccountRepository(file);
        reopened.addSampleProfiles();
        assertEquals("Ana Santos", reopened.findById(2).orElseThrow().fullName());
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + file);
             var statement = connection.createStatement();
             var result = statement.executeQuery("SELECT count(*) FROM accounts")) {
            assertTrue(result.next());
            assertEquals(5, result.getInt(1));
        }
    }
}
