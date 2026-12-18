package com.mtg.commander.webapp;

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CardArtMigrationTest {
    @Test
    void cardArtMigrationAddsColumnsToCatalog() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:cardartmigration;MODE=PostgreSQL", "sa", "");
             Liquibase liquibase = new Liquibase("db/changelog/iteration.xml", new ClassLoaderResourceAccessor(),
                     new JdbcConnection(connection))) {
            liquibase.update(2, new Contexts(), new LabelExpression());
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("insert into cards (name, normal_image_uri, image_path) "
                        + "values ('Card', 'https://cards.scryfall.io/card.jpg', 'card.jpg')");
                try (ResultSet rows = statement.executeQuery("select normal_image_uri, image_path from cards")) {
                    assertThat(rows.next()).isTrue();
                    assertThat(rows.getString(1)).isEqualTo("https://cards.scryfall.io/card.jpg");
                    assertThat(rows.getString(2)).isEqualTo("card.jpg");
                }
            }
        }
    }
}
