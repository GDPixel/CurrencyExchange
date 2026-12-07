package org.example.servlet;

import dto.CurrencyDTO;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.CurrencyService;
import util.ValidationUtil;

import java.io.IOException;

@WebServlet({"/currencies", "/currency/*"})
public class CurrencyServlet extends BaseServlet {

    private CurrencyService currencyService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.currencyService = (CurrencyService) config.getServletContext().getAttribute("currencyService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();
        if (servletPath.equals("/currencies")) {
            var currencyDTOs = currencyService.getAll();
            sendJson(resp, HttpServletResponse.SC_OK, currencyDTOs);
        } else if (servletPath.equals("/currency")) {

            String currencyCode = extractPathParameter(req);
            ValidationUtil.validateCurrencyCode(currencyCode);

            var currencyDTO = currencyService.getByCode(currencyCode);
            sendJson(resp, HttpServletResponse.SC_OK, currencyDTO);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String servletPath = req.getServletPath();
        if (servletPath.equals("/currencies")) {
            String name = getRequiredParameter(req, "name");
            String code = getRequiredParameter(req, "code");
            String sign = getRequiredParameter(req, "sign");

            ValidationUtil.validateCurrency(name, code, sign);
            CurrencyDTO currencyDTO = currencyService.create(code, name, sign);
            sendJson(resp, HttpServletResponse.SC_CREATED, currencyDTO);
        }
    }
}
