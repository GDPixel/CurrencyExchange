package org.example.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.dto.CurrencyCodePair;
import org.example.dto.ExchangeRateDto;
import org.example.service.ExchangeRateService;
import org.example.util.ValidationUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends BaseServlet {
    private ExchangeRateService exchangeRateService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.exchangeRateService = (ExchangeRateService) config.getServletContext().getAttribute("exchangeRateService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<ExchangeRateDto> exchangeRates = exchangeRateService.getAll();
        sendJson(resp, HttpServletResponse.SC_OK, exchangeRates);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String baseCurrencyCode = getRequiredParameter(req, "baseCurrencyCode");
        String targetCurrencyCode = getRequiredParameter(req, "targetCurrencyCode");
        String rawRate = getRequiredParameter(req, "rate");

        CurrencyCodePair pair = new CurrencyCodePair(baseCurrencyCode, targetCurrencyCode);
        ValidationUtil.validateCurrencyCodePair(pair);
        BigDecimal rate = ValidationUtil.parseAndValidateRate(rawRate);

        ExchangeRateDto exchangeRate = exchangeRateService.create(pair.baseCode(), pair.targetCode(), rate);
        sendJson(resp, HttpServletResponse.SC_CREATED, exchangeRate);
    }
}