package org.example.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import dao.CurrencyDAO;
import dao.ExchangeRateDAO;
import dto.ExchangeDTO;
import dto.ExchangeRateDTO;
import exception.*;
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
        try {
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
                String currencyCodes = extractPathParameter(req);
                if (currencyCodes.length() != 6) {
                    throw new WrongInputException("Коды валют пары отсутствуют в адресе");
                }
                String baseCurrencyCode = currencyCodes.substring(0, 3);
                String targetCurrencyCode = currencyCodes.substring(3, 6);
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
                        throw new ExchangeRateNotFoundException("Обменный курс для пары не найден");
                    }
                } else {
                    throw new ExchangeRateNotFoundException("Обменный курс для пары не найден");
                }

            } else if (servletPath.equals("/exchange")) {
                String baseCurrencyCode = getRequiredParameter(req, "from");
                String targetCurrencyCode = getRequiredParameter(req, "to");
                double amount = Double.parseDouble(getRequiredParameter(req, "amount"));

                var maybeBaseCurrency = currencyDAO.findByCode(baseCurrencyCode);
                var maybeTargetCurrency = currencyDAO.findByCode(targetCurrencyCode);
                if (maybeBaseCurrency.isPresent() && maybeTargetCurrency.isPresent()) {
                    Currency baseCurrency = maybeBaseCurrency.get();
                    Currency targetCurrency = maybeTargetCurrency.get();
                    ExchangeDTO exchangeDTO = exchangeService.exchange(baseCurrency, targetCurrency, amount);
                    sendJson(resp, HttpServletResponse.SC_OK, exchangeDTO);
                }
            }
        } catch (WrongInputException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (ExchangeRateNotFoundException e) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (DatabaseException e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String baseCurrencyCode = getRequiredParameter(req, "baseCurrencyCode");
            String targetCurrencyCode = getRequiredParameter(req, "targetCurrencyCode");
            double rate = Double.parseDouble(getRequiredParameter(req, "rate"));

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
            } else {
                throw new CurrencyNotFoundException("Одна (или обе) валюты из валютной пары не существует в БД");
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

        try {
            String rawRate = extractRateFromBody(req);
            double rate = Double.parseDouble(rawRate);

            String currencyCodes = extractPathParameter(req);
            if (currencyCodes.length() != 6) {
                throw new WrongInputException("Коды валют пары отсутствуют в адресе");
            }
            String baseCurrencyCode = currencyCodes.substring(0, 3);
            String targetCurrencyCode = currencyCodes.substring(3, 6);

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
                } else {
                    throw new ExchangeRateNotFoundException("Валютная пара отсутствует в базе данных");
                }
            } else {
                throw new ExchangeRateNotFoundException("Валютная пара отсутствует в базе данных");
            }
        } catch (WrongInputException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (ExchangeRateNotFoundException e) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (DatabaseException e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }

    }

    private void sendError(HttpServletResponse resp, int statusCode, String message) throws IOException {
        resp.setStatus(statusCode);
        mapper.writeValue(resp.getWriter(), Map.of("message", message));
    }

    private void sendJson(HttpServletResponse resp, int statusCode, Object data) throws IOException {
        resp.setStatus(statusCode);
        mapper.writeValue(resp.getWriter(), data);
    }

    private String extractPathParameter(HttpServletRequest req) {
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            throw new WrongInputException("параметр пути отсутствует");
        }

        String param = pathInfo.substring(1);
        if (param.contains("/")) {
            throw new WrongInputException("неверный URL формат");
        }
        return param;
    }

    private String getRequiredParameter(HttpServletRequest req, String param) {
        String value = req.getParameter(param);
        if (value == null || value.isBlank()) {
            throw new WrongInputException("отсутствует нужное поле: " + param);
        }
        return value.trim();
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
