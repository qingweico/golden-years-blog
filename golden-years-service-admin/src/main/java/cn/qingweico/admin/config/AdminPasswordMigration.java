package cn.qingweico.admin.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Pattern;

/** Upgrades credentials copied from installations that stored the original password. */
@Component
public class AdminPasswordMigration implements ApplicationRunner {
    private static final Pattern BCRYPT = Pattern.compile("^\\$2[aby]?\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    private final JdbcTemplate database;
    private final PasswordEncoder passwords;

    public AdminPasswordMigration(JdbcTemplate database, PasswordEncoder passwords) {
        this.database = database;
        this.passwords = passwords;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        for (Map<String, Object> row : database.queryForList(
                "SELECT user_id, password FROM sys_user WHERE password IS NOT NULL AND password <> ''")) {
            String password = (String) row.get("password");
            if (!BCRYPT.matcher(password).matches()) {
                database.update("UPDATE sys_user SET password = ? WHERE user_id = ? AND BINARY password = ?",
                        passwords.encode(password), row.get("user_id"), password);
            }
        }
    }
}
