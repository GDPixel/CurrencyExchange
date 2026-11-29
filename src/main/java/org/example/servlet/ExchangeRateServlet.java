package org.example.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import dao.CurrencyDAO;
import dao.ExchangeRateDAO;
import dto.ExchangeDTO;
import dto.ExchangeRateDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Currency;
import model.ExchangeRate;
import service.ExchangeService;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@WebServlet({"/exchangeRates", "/exchangeRate/*", "/exchange"})
public class ExchangeRateServlet extends HttpServlet {
    private final ObjectMapper mapper = new ObjectMapper();
    private final ExchangeRateDAO exchangeRateDAO = ExchangeRateDAO.getInstance();
    private final CurrencyDAO currencyDAO = CurrencyDAO.getInstance();
    private final ExchangeService exchangeService = ExchangeService.getInstance();

    @Override
    public void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        super.service(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();
        if (servletPath.equals("/exchangeRates")) {
            List<ExchangeRate> exchangeRates = exchangeRateDAO.findAll();
            List<ExchangeRateDTO> exchangeRateDTOs = new ArrayList<>();

            for (ExchangeRate exchangeRate : exchangeRates) {
                Optional<Currency> maybeBaseCurrency = currencyDAO.findById(exchangeRate.getBaseCurrencyId());
                Optional<Currency> maybeTargetCurrency = currencyDAO.findById(exchangeRate.getTargetCurrencyId());
                if (maybeBaseCurrency.isPresent() && maybeTargetCurrency.isPresent()) {
                    ExchangeRateDTO exchangeRateDTO = new ExchangeRateDTO(exchangeRate.getId(),
                            maybeBaseCurrency.get(),
                            maybeTargetCurrency.get(),
                            exchangeRate.getRate());
                    exchangeRateDTOs.add(exchangeRateDTO);
                }
            }

            sendJson(resp, HttpServletResponse.SC_OK, exchangeRateDTOs);
        } else if (servletPath.equals("/exchangeRate")) {
            // TODO USDRUB -> USD RUB проверить длину на 6 символов, 7 вместе с '/'
            String baseCurrencyCode = req.getPathInfo().substring(1, 4);
            String targetCurrencyCode = req.getPathInfo().substring(4, 7);
            var maybeBaseCurrency = currencyDAO.findByCode(baseCurrencyCode);
            var maybeTargetCurrency = currencyDAO.findByCode(targetCurrencyCode);
            if (maybeBaseCurrency.isPresent() && maybeTargetCurrency.isPresent()) {
                Currency baseCurrency = maybeBaseCurrency.get();
                Currency targetCurrency = maybeTargetCurrency.get();
                var maybeExchangeRate = exchangeRateDAO.findByBaseAndTargetIds(baseCurrency.getId(), targetCurrency.getId());
                if (maybeExchangeRate.isPresent()) {
                    ExchangeRate exchangeRate = maybeExchangeRate.get();
                    ExchangeRateDTO exchangeRateDTO = new ExchangeRateDTO(exchangeRate.getId(),
                            baseCurrency,
                            targetCurrency,
                            exchangeRate.getRate());
                    sendJson(resp, HttpServletResponse.SC_OK, exchangeRateDTO);
                } else {
                    // ошибка! нету такой пары
                }

            } else {
                // ошибка! одна из пар не существует либо обе..
            }

        } else if (servletPath.equals("/exchange")) {
            // 1. парсим данные
            String baseCurrencyCode = req.getParameter("from");
            String targetCurrencyCode = req.getParameter("to");
            double amount = Double.parseDouble(req.getParameter("amount"));

            var maybeBaseCurrency = currencyDAO.findByCode(baseCurrencyCode);
            var maybeTargetCurrency = currencyDAO.findByCode(targetCurrencyCode);
            if (maybeBaseCurrency.isPresent() && maybeTargetCurrency.isPresent()) {
                Currency baseCurrency = maybeBaseCurrency.get();
                Currency targetCurrency = maybeTargetCurrency.get();
                ExchangeDTO exchangeDTO = exchangeService.exchange(baseCurrency, targetCurrency, amount);
                sendJson(resp, HttpServletResponse.SC_OK, exchangeDTO);

            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String baseCurrencyCode = req.getParameter("baseCurrencyCode");
        String targetCurrencyCode = req.getParameter("targetCurrencyCode");
        double rate = Double.parseDouble(req.getParameter("rate"));
        // TODO проверить введенные данные
        // 1. создать два объекта валют и если они не существуют в бд то исключение
        // 2. создать exchangeRate
        // 3. добавить его в бд
        // 4. сформировать ДТО

        var maybeBaseCurrency = currencyDAO.findByCode(baseCurrencyCode);
        var maybeTargetCurrency = currencyDAO.findByCode(targetCurrencyCode);
        if (maybeBaseCurrency.isPresent() && maybeTargetCurrency.isPresent()) {
            Currency baseCurrency = maybeBaseCurrency.get();
            Currency targetCurrency = maybeTargetCurrency.get();

            ExchangeRate exchangeRate = new ExchangeRate();
            exchangeRate.setBaseCurrencyId(baseCurrency.getId());
            exchangeRate.setTargetCurrencyId(targetCurrency.getId());
            exchangeRate.setRate(rate);

            exchangeRate = exchangeRateDAO.save(exchangeRate);
            ExchangeRateDTO exchangeRateDTO = new ExchangeRateDTO(exchangeRate.getId(),
                    baseCurrency,
                    targetCurrency,
                    exchangeRate.getRate());
            sendJson(resp, HttpServletResponse.SC_CREATED, exchangeRateDTO);
        }
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        BufferedReader reader = req.getReader();
        String body = reader.readLine();
        // TODO проверить что это именно "rate=0.1" и не null
        String rateValue = body.split("=")[1];
        double rate = Double.parseDouble(rateValue);

        // TODO USDRUB -> USD RUB проверить длину на 6 символов, 7 вместе с '/'
        String baseCurrencyCode = req.getPathInfo().substring(1, 4);
        String targetCurrencyCode = req.getPathInfo().substring(4, 7);

        var maybeBaseCurrency = currencyDAO.findByCode(baseCurrencyCode);
        var maybeTargetCurrency = currencyDAO.findByCode(targetCurrencyCode);
        if (maybeBaseCurrency.isPresent() && maybeTargetCurrency.isPresent()) {
            Currency baseCurrency = maybeBaseCurrency.get();
            Currency targetCurrency = maybeTargetCurrency.get();
            var maybeExchangeRate = exchangeRateDAO.findByBaseAndTargetIds(baseCurrency.getId(), targetCurrency.getId());
            if (maybeExchangeRate.isPresent()) {
                ExchangeRate exchangeRate = maybeExchangeRate.get();

                exchangeRate.setRate(rate);
                exchangeRateDAO.update(exchangeRate);
                ExchangeRateDTO exchangeRateDTO = new ExchangeRateDTO(exchangeRate.getId(),
                        baseCurrency,
                        targetCurrency,
                        exchangeRate.getRate());
                sendJson(resp, HttpServletResponse.SC_OK, exchangeRateDTO);
            }
        }

        //TODO ловим ошибки и исключения PATCH
    }

    private void sendError(HttpServletResponse resp, int statusCode, String message) throws IOException {
        resp.setStatus(statusCode);
        mapper.writeValue(resp.getWriter(), Map.of("message", message));
    }

    private void sendJson(HttpServletResponse resp, int statusCode, Object data) throws IOException {
        resp.setStatus(statusCode);
        mapper.writeValue(resp.getWriter(), data);
    }
}
