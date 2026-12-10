package listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import dao.CurrencyDAO;
import dao.ExchangeRateDAO;
import filter.CharsetAndContentFilter;
import filter.ExceptionHandlingFilter;
import jakarta.servlet.FilterRegistration;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import service.CurrencyService;
import service.ExchangeRateService;
import service.ExchangeService;
import util.DataSource;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

@WebListener
public class AppListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        initDatabase();

        ServletContext servletContext = sce.getServletContext();

        ObjectMapper objectMapper = new ObjectMapper();

        CurrencyDAO currencyDAO = new CurrencyDAO();
        ExchangeRateDAO exchangeRateDAO = new ExchangeRateDAO();

        CurrencyService currencyService = new CurrencyService(currencyDAO);
        ExchangeService exchangeService = new ExchangeService(exchangeRateDAO, currencyDAO);
        ExchangeRateService exchangeRateService = new ExchangeRateService(currencyDAO, exchangeRateDAO);


        servletContext.setAttribute("objectMapper", objectMapper);
        servletContext.setAttribute("currencyDAO", currencyDAO);
        servletContext.setAttribute("exchangeRateDAO", exchangeRateDAO);
        servletContext.setAttribute("currencyService", currencyService);
        servletContext.setAttribute("exchangeService", exchangeService);
        servletContext.setAttribute("exchangeRateService", exchangeRateService);


        FilterRegistration.Dynamic encodingFilter = servletContext.addFilter("CharsetAndContentFilter", new CharsetAndContentFilter());
        encodingFilter.addMappingForUrlPatterns(null, false, "/*");

        FilterRegistration.Dynamic exceptionFilter = servletContext.addFilter("ExceptionHandlingFilter", new ExceptionHandlingFilter(objectMapper));
        exceptionFilter.addMappingForUrlPatterns(null, false, "/*");
    }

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

    private void initDatabase() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("init.sql")) {
            if (is == null) {
                throw new RuntimeException("init.sql not found in resources");
            }
            String sqlScript = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            try (Connection conn = DataSource.getConnection();
                 Statement stmt = conn.createStatement()) {

                for (String sql : sqlScript.split(";")) {
                    if (!sql.isBlank()) {
                        stmt.execute(sql.trim());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize database", e);
        }
    }
}