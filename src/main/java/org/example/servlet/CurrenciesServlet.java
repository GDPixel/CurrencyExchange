package org.example.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.dto.CurrencyDto;
import org.example.service.CurrencyService;
import org.example.util.ValidationUtil;

import java.io.IOException;
import java.util.List;

@WebServlet("/currencies")
public class CurrenciesServlet extends BaseServlet {
    private CurrencyService currencyService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.currencyService = (CurrencyService) config.getServletContext().getAttribute("currencyService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<CurrencyDto> currencies = currencyService.getAll();
        sendJson(resp, HttpServletResponse.SC_OK, currencies);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String name = getRequiredParameter(req, "name");
        String code = getRequiredParameter(req, "code");
        String sign = getRequiredParameter(req, "sign");

        ValidationUtil.validateCurrency(name, code, sign);

        CurrencyDto currency = currencyService.create(code, name, sign);
        sendJson(resp, HttpServletResponse.SC_CREATED, currency);
    }
}
