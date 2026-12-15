package org.example.servlet;

import org.example.dto.CurrencyDto;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.service.CurrencyService;
import org.example.util.ValidationUtil;

import java.io.IOException;
import java.util.List;

@WebServlet({"/currencies", "/currency/*"})
public class CurrencyServlet extends BaseServlet {

    private CurrencyService currencyService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.currencyService = (CurrencyService) config.getServletContext().getAttribute("currencyService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String servletPath = req.getServletPath();

        if (servletPath.equals("/currencies")) {
            List<CurrencyDto> currencies = currencyService.getAll();
            sendJson(resp, HttpServletResponse.SC_OK, currencies);

        } else if (servletPath.equals("/currency")) {
            String currencyCode = extractPathParameter(req).toUpperCase();
            ValidationUtil.validateCurrencyCode(currencyCode);

            CurrencyDto currency = currencyService.getByCode(currencyCode);
            sendJson(resp, HttpServletResponse.SC_OK, currency);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String servletPath = req.getServletPath();

        if (servletPath.equals("/currencies")) {
            String name = getRequiredParameter(req, "name");
            String code = getRequiredParameter(req, "code").toUpperCase();
            String sign = getRequiredParameter(req, "sign");

            ValidationUtil.validateCurrency(name, code, sign);

            CurrencyDto currency = currencyService.create(code, name, sign);
            sendJson(resp, HttpServletResponse.SC_CREATED, currency);
        }
    }
}
