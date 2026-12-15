package org.example.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dao.CurrencyDao;
import org.example.dao.ExchangeRateDao;
import org.example.filter.CharsetAndContentFilter;
import org.example.filter.ExceptionHandlingFilter;
import jakarta.servlet.FilterRegistration;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.example.service.CurrencyService;
import org.example.service.ExchangeRateService;
import org.example.service.ExchangeService;
import org.example.util.DataSource;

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

        CurrencyDao currencyDao = new CurrencyDao();
        ExchangeRateDao exchangeRateDao = new ExchangeRateDao();

        CurrencyService currencyService = new CurrencyService(currencyDao);
        ExchangeService exchangeService = new ExchangeService(exchangeRateDao, currencyDao);
        ExchangeRateService exchangeRateService = new ExchangeRateService(currencyDao, exchangeRateDao);


        servletContext.setAttribute("objectMapper", objectMapper);
        servletContext.setAttribute("currencyDao", currencyDao);
        servletContext.setAttribute("exchangeRateDao", exchangeRateDao);
        servletContext.setAttribute("currencyService", currencyService);
        servletContext.setAttribute("exchangeService", exchangeService);
        servletContext.setAttribute("exchangeRateService", exchangeRateService);


        FilterRegistration.Dynamic encodingFilter = servletContext.addFilter(
                "CharsetAndContentFilter",
                new CharsetAndContentFilter()
        );

        encodingFilter.addMappingForUrlPatterns(null, false,
                "/currencies",
                "/currency/*",
                "/exchangeRates",
                "/exchangeRate/*",
                "/exchange"
        );

        FilterRegistration.Dynamic exceptionFilter = servletContext.addFilter(
                "ExceptionHandlingFilter",
                new ExceptionHandlingFilter(objectMapper)
        );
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