package org.example.servlet;

import dto.CurrencyCodePair;
import dto.ExchangeDTO;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import service.ExchangeService;
import util.ValidationUtil;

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
}
