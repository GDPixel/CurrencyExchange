package org.example.servlet;

import dto.CurrencyCodePair;
import dto.ExchangeDTO;
import dto.ExchangeRateDTO;
import exception.WrongInputException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.ExchangeRateService;
import service.ExchangeService;
import util.ValidationUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet({"/exchangeRates", "/exchangeRate/*", "/exchange"})
public class ExchangeRateServlet extends BaseServlet {
    private ExchangeService exchangeService;
    private ExchangeRateService exchangeRateService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.exchangeService = (ExchangeService) config.getServletContext().getAttribute("exchangeService");
        this.exchangeRateService = (ExchangeRateService) config.getServletContext().getAttribute("exchangeRateService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();
        if (servletPath.equals("/exchangeRates")) {
            List<ExchangeRateDTO> exchangeRateDTOs = exchangeRateService.getAll();
            sendJson(resp, HttpServletResponse.SC_OK, exchangeRateDTOs);

        } else if (servletPath.equals("/exchangeRate")) {
            String rawPair = extractPathParameter(req);

            CurrencyCodePair pair = ValidationUtil.parseAndValidateCurrencyCode(rawPair);

            ExchangeRateDTO exchangeRateDTO = exchangeRateService.getByCodePair(pair.baseCode(), pair.targetCode());
            sendJson(resp, HttpServletResponse.SC_OK, exchangeRateDTO);

        } else if (servletPath.equals("/exchange")) {
            String baseCurrencyCode = getRequiredParameter(req, "from");
            String targetCurrencyCode = getRequiredParameter(req, "to");
            String rawAmount = getRequiredParameter(req, "amount");

            CurrencyCodePair pair = new CurrencyCodePair(baseCurrencyCode, targetCurrencyCode);
            ValidationUtil.validateCurrencyCodePair(pair);
            BigDecimal amount = ValidationUtil.parseAndValidateAmount(rawAmount);

            ExchangeDTO exchangeDTO = exchangeService.exchange(pair.baseCode(), pair.targetCode(), amount);
            sendJson(resp, HttpServletResponse.SC_OK, exchangeDTO);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();
        if (servletPath.equals("/exchangeRates")) {
            String baseCurrencyCode = getRequiredParameter(req, "baseCurrencyCode");
            String targetCurrencyCode = getRequiredParameter(req, "targetCurrencyCode");
            String rawRate = getRequiredParameter(req, "rate");

            CurrencyCodePair pair = new CurrencyCodePair(baseCurrencyCode, targetCurrencyCode);
            ValidationUtil.validateCurrencyCodePair(pair);
            BigDecimal rate = ValidationUtil.parseAndValidateRate(rawRate);

            ExchangeRateDTO exchangeRateDTO = exchangeRateService.create(pair.baseCode(), pair.targetCode(), rate);
            sendJson(resp, HttpServletResponse.SC_CREATED, exchangeRateDTO);
        }
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();
        if (servletPath.equals("/exchangeRate")) {
            String rawPair = extractPathParameter(req);
            String rawRate = extractRateFromBody(req);

            CurrencyCodePair pair = ValidationUtil.parseAndValidateCurrencyCode(rawPair);
            BigDecimal rate = ValidationUtil.parseAndValidateRate(rawRate);

            var exchangeRateDTO = exchangeRateService.updateRate(pair.baseCode(), pair.targetCode(), rate);
            sendJson(resp, HttpServletResponse.SC_OK, exchangeRateDTO);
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
