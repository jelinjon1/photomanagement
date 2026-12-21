/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cz.cvut.fel.photomanagement;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import java.sql.Connection;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import liquibase.resource.ResourceAccessor;

/**
 *
 * @author jelinjon
 */
@Singleton
@Startup
public class LiquibaseIntegration {

    private static final Logger log = Logger.getLogger(LiquibaseIntegration.class.getName());
    private static final String CHANGELOG_FILE = "/db/db.changelog-master.xml";

    @PostConstruct
    public void bootstrap() {
        log.info("LiquibaseIntegration start");
        ResourceAccessor resourceAccessor = new ClassLoaderResourceAccessor(getClass().getClassLoader());
        Connection conn = null;

        try {
            DataSource ds = (DataSource) (new InitialContext().lookup("jdbc/photomanagement"));
            conn = ds.getConnection();

            Database db = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(conn));
            Liquibase liquibase = new Liquibase(CHANGELOG_FILE,
                    new ClassLoaderResourceAccessor(), db);
            liquibase.update();
            log.info("LiquibaseIntegration sucessfully finished");
        } catch (Exception ex) {
            log.log(Level.SEVERE, "Failed to upgrade the database", ex);
            throw new RuntimeException("Unable to initialize database via Liquibase! " + ex.getMessage(), ex);
        }
    }
}
