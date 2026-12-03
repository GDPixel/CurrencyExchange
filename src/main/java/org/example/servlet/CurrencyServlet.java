package org.example.servlet;

import dto.CurrencyDTO;
import exception.CodeAlreadyExistException;
import exception.CurrencyNotFoundException;
import exception.DatabaseException;
import exception.WrongInputException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.CurrencyService;
import util.ValidationUtil;

import java.io.IOException;

@WebServlet({"/currencies", "/currency/*"})
public class CurrencyServlet extends BaseServlet {

    private final CurrencyService currencyService = CurrencyService.getInstance();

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

                ValidationUtil.validateCurrency(name, code, sign);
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
}
