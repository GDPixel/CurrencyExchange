package org.example.servlet;

import dto.CurrencyCodePair;
import dto.ExchangeDTO;
import dto.ExchangeRateDTO;
import exception.*;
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
    private final ExchangeService exchangeService = ExchangeService.getInstance();
    private final ExchangeRateService exchangeRateService = ExchangeRateService.getInstance();

    @Override
    public void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        super.service(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();
        try {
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
                ValidationUtil.validateCurrencyCode(baseCurrencyCode);
                ValidationUtil.validateCurrencyCode(targetCurrencyCode);
                BigDecimal amount = new BigDecimal(rawAmount);
                //TODO валидировать amount

                ExchangeDTO exchangeDTO = exchangeService.exchange(baseCurrencyCode, targetCurrencyCode, amount);
                sendJson(resp, HttpServletResponse.SC_OK, exchangeDTO);
            }
        } catch (WrongInputException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (ExchangeException e) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (ExchangeRateNotFoundException e) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (DatabaseException e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();
        try {
            if (servletPath.equals("/exchangeRates")) {
                String baseCurrencyCode = getRequiredParameter(req, "baseCurrencyCode");
                String targetCurrencyCode = getRequiredParameter(req, "targetCurrencyCode");
                String rawRate = getRequiredParameter(req, "rate");

                ValidationUtil.validateCurrencyCode(baseCurrencyCode);
                ValidationUtil.validateCurrencyCode(targetCurrencyCode);
                BigDecimal rate = new BigDecimal(rawRate);
                //TODO валидировать rate

                ExchangeRateDTO exchangeRateDTO = exchangeRateService.create(baseCurrencyCode, targetCurrencyCode, rate);
                sendJson(resp, HttpServletResponse.SC_CREATED, exchangeRateDTO);
            }
        } catch (WrongInputException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (CurrencyNotFoundException e) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (ExchangeRateAlreadyExistException e) {
            sendError(resp, HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (DatabaseException e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();
        try {
            if (servletPath.equals("/exchangeRate")) {
                String rawPair = extractPathParameter(req);
                String rawRate = extractRateFromBody(req);

                CurrencyCodePair pair = ValidationUtil.parseAndValidateCurrencyCode(rawPair);
                BigDecimal rate = new BigDecimal(rawRate);
                //TODO валидировать rate

                var exchangeRateDTO = exchangeRateService.updateRate(pair.baseCode(), pair.targetCode(), rate);
                sendJson(resp, HttpServletResponse.SC_OK, exchangeRateDTO);
            }
        } catch (WrongInputException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (ExchangeRateNotFoundException e) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (DatabaseException e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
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
