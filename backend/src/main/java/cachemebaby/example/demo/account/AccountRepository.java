package cachemebaby.example.demo.account;

import cachemebaby.example.demo.database.SqliteDatabase;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public final class AccountRepository {
    private final SqliteDatabase database;

    public AccountRepository(Path databaseFile) {
        database = new SqliteDatabase(databaseFile, "/db/accounts.sql");
    }

    public void addSampleProfiles() {
        database.runScript("/db/sample-accounts.sql");
    }

    public Optional<Account> findById(long accountId) {
        String sql = "SELECT account_id, full_name, role FROM accounts WHERE account_id = ?";
        var matches = database.read(connection ->
                SqliteDatabase.query(connection, sql, AccountRepository::readAccount, accountId));
        return matches.stream().findFirst();
    }

    public Optional<String> passwordHash(long accountId) {
        String sql = "SELECT password_hash FROM account_credentials WHERE account_id = ?";
        return database.read(connection -> SqliteDatabase.query(connection, sql,
                row -> row.getString("password_hash"), accountId)).stream().findFirst();
    }

    public void addInitialPassword(long accountId, String passwordHash) {
        String sql = """
                INSERT INTO account_credentials(account_id, password_hash) VALUES (?, ?)
                ON CONFLICT(account_id) DO NOTHING
                """;
        database.write(connection -> SqliteDatabase.update(connection, sql, accountId, passwordHash));
    }

    private static Account readAccount(ResultSet row) throws SQLException {
        return new Account(row.getLong("account_id"), row.getString("full_name"),
                Account.Role.valueOf(row.getString("role")));
    }
}
