package org.example.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import dto.CurrencyDTO;
import exception.CodeAlreadyExistException;
import exception.CurrencyNotFoundException;
import exception.DatabaseException;
import exception.WrongInputException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.CurrencyService;
import util.ValidationUtil;

import java.io.IOException;
import java.util.Map;

@WebServlet({"/currencies", "/currency/*"})
public class CurrencyServlet extends HttpServlet {

    private final CurrencyService currencyService = CurrencyService.getInstance();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
    }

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
            if (servletPath.equals("/currencies")) {
                var currencyDTOs = currencyService.getAll();
                sendJson(resp, HttpServletResponse.SC_OK, currencyDTOs);
            } else if (servletPath.equals("/currency")) {

                String currencyCode = extractPathParameter(req);
                ValidationUtil.validateCurrencyCode(currencyCode);

                var currencyDTO = currencyService.getByCode(currencyCode);
                sendJson(resp, HttpServletResponse.SC_OK, currencyDTO);
            }
        } catch (WrongInputException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (CurrencyNotFoundException e) {
            sendError(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (DatabaseException e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();
        try {
            if (servletPath.equals("/currencies")) {
                String name = getRequiredParameter(req, "name");
                String code = getRequiredParameter(req, "code");
                String sign = getRequiredParameter(req, "sign");

                ValidationUtil.validateCurrencyCode(code);
                CurrencyDTO currencyDTO = currencyService.create(code, name, sign);
                sendJson(resp, HttpServletResponse.SC_CREATED, currencyDTO);
            }
        } catch (WrongInputException e) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (CodeAlreadyExistException e) {
            sendError(resp, HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (DatabaseException e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Override
    public void destroy() {
        super.destroy();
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
}
