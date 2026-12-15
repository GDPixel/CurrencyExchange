package org.example.servlet;

import org.example.dto.CurrencyCodePair;
import org.example.dto.ExchangeDto;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.service.ExchangeService;
import org.example.util.ValidationUtil;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/exchange")
public class ExchangeServlet extends BaseServlet {
    private ExchangeService exchangeService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.exchangeService = (ExchangeService) config.getServletContext().getAttribute("exchangeService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String servletPath = req.getServletPath();

        if (servletPath.equals("/exchange")) {
            String baseCurrencyCode = getRequiredParameter(req, "from").toUpperCase();
            String targetCurrencyCode = getRequiredParameter(req, "to").toUpperCase();
            String rawAmount = getRequiredParameter(req, "amount");

            CurrencyCodePair pair = new CurrencyCodePair(baseCurrencyCode, targetCurrencyCode);
            ValidationUtil.validateCurrencyCodePair(pair);
            BigDecimal amount = ValidationUtil.parseAndValidateAmount(rawAmount);

            ExchangeDto exchange = exchangeService.exchange(pair.baseCode(), pair.targetCode(), amount);
            sendJson(resp, HttpServletResponse.SC_OK, exchange);
        }
    }
}
