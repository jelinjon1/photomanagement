/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cz.cvut.fel.photomanagement;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.DatabaseException;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 *
 * @author jelinjon
 */
@Singleton
@Startup
public class LiquibaseIntegration {

    private static final Logger log = Logger.getLogger(LiquibaseIntegration.class.getName());
    private static final String CHANGELOG_FILE = "/db/db.changelog-master.xml";

    @Inject
    private Pbkdf2PasswordHash hasher;

    @Inject
    @ConfigProperty(name = "admin.initial.password", defaultValue = "admin")
    private String initialAdminPassword;

    @PostConstruct
    public void bootstrap() {
        log.info("LiquibaseIntegration start");

        try {
            DataSource ds = (DataSource) (new InitialContext().lookup("jdbc/photomanagement"));
            try (Connection conn = ds.getConnection()) {
                JdbcConnection jdbcConnection = new JdbcConnection(conn);
                Database db = DatabaseFactory.getInstance().findCorrectDatabaseImplementation(jdbcConnection);
                Liquibase liquibase = new Liquibase(CHANGELOG_FILE, new ClassLoaderResourceAccessor(), db);
                liquibase.update();
                log.info("LiquibaseIntegration sucessfully finished");

                createFirstAdminIfNoUsers(jdbcConnection);
            }
        } catch (Exception ex) {
            log.log(Level.SEVERE, "Failed to upgrade the database", ex);
            throw new RuntimeException("Unable to initialize database via Liquibase! " + ex.getMessage(), ex);
        }
    }

    private void createFirstAdminIfNoUsers(JdbcConnection conn) throws SQLException, DatabaseException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            rs.next();
            if (rs.getInt(1) > 0) {
                return;
            }
        }
        log.warning("No users found, creating first user, 'admin'/...");
        String hash = hasher.generate(initialAdminPassword.toCharArray());
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (username, password, role) VALUES (?, ?, ?)")) {
            ps.setString(1, "admin");
            ps.setString(2, hash);
            ps.setString(3, "admin");
            ps.executeUpdate();
        }
        if (!conn.getAutoCommit()) {
            conn.commit();
        }
        log.warning("First admin created. Change its password.");
    }
}
