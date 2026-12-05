package listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import util.DataSource;

import java.sql.DriverManager;
import java.sql.SQLException;

@WebListener
public class AppListener implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        DataSource.close();

        // Отменяем регистрацию JDBC-драйвера, чтобы избежать утечки памяти в Tomcat
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        DriverManager.drivers()
                .filter(driver -> driver.getClass().getClassLoader() == cl)
                .forEach(driver -> {
                    try {
                        DriverManager.deregisterDriver(driver);
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                });
    }
}