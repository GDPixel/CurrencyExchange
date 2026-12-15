package org.example.servlet;

import org.example.dto.CurrencyCodePair;
import org.example.dto.ExchangeRateDto;
import org.example.exception.WrongInputException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.service.ExchangeRateService;
import org.example.util.ValidationUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet({"/exchangeRates", "/exchangeRate/*"})
public class ExchangeRateServlet extends BaseServlet {
    private ExchangeRateService exchangeRateService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.exchangeRateService = (ExchangeRateService) config.getServletContext().getAttribute("exchangeRateService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String servletPath = req.getServletPath();

        if (servletPath.equals("/exchangeRates")) {
            List<ExchangeRateDto> exchangeRates = exchangeRateService.getAll();
            sendJson(resp, HttpServletResponse.SC_OK, exchangeRates);

        } else if (servletPath.equals("/exchangeRate")) {
            String rawPair = extractPathParameter(req);

            CurrencyCodePair pair = ValidationUtil.parseAndValidateCurrencyCode(rawPair);

            ExchangeRateDto exchangeRate = exchangeRateService.getByCodePair(pair.baseCode(), pair.targetCode());
            sendJson(resp, HttpServletResponse.SC_OK, exchangeRate);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String servletPath = req.getServletPath();

        if (servletPath.equals("/exchangeRates")) {
            String baseCurrencyCode = getRequiredParameter(req, "baseCurrencyCode").toUpperCase();
            String targetCurrencyCode = getRequiredParameter(req, "targetCurrencyCode").toUpperCase();
            String rawRate = getRequiredParameter(req, "rate");

            CurrencyCodePair pair = new CurrencyCodePair(baseCurrencyCode, targetCurrencyCode);
            ValidationUtil.validateCurrencyCodePair(pair);
            BigDecimal rate = ValidationUtil.parseAndValidateRate(rawRate);

            ExchangeRateDto exchangeRate = exchangeRateService.create(pair.baseCode(), pair.targetCode(), rate);
            sendJson(resp, HttpServletResponse.SC_CREATED, exchangeRate);
        }
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String servletPath = req.getServletPath();

        if (servletPath.equals("/exchangeRate")) {
            String rawPair = extractPathParameter(req).toUpperCase();
            String rawRate = extractRateFromBody(req);

            CurrencyCodePair pair = ValidationUtil.parseAndValidateCurrencyCode(rawPair);
            BigDecimal rate = ValidationUtil.parseAndValidateRate(rawRate);

            ExchangeRateDto exchangeRate = exchangeRateService.updateRate(pair.baseCode(), pair.targetCode(), rate);
            sendJson(resp, HttpServletResponse.SC_OK, exchangeRate);
        }
    }

    private String extractRateFromBody(HttpServletRequest req) throws IOException {
        BufferedReader reader = req.getReader();
        String body = reader.readLine();

        if (body == null || body.isBlank()) {
            throw new WrongInputException("Тело запроса отсутствует");
        }

        String[] parts = body.split("=", 2);
        if (parts.length != 2 || !parts[0].equals("rate") || parts[1].isBlank()) {
            throw new WrongInputException("Отсутствует или неверен параметр: rate");
        }

        return parts[1].trim();
    }
}
