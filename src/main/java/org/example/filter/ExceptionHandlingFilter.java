package org.example.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.exception.*;

import java.io.IOException;
import java.util.Map;

@RequiredArgsConstructor
public class ExceptionHandlingFilter extends HttpFilter {
    private final ObjectMapper mapper;

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        try {
            chain.doFilter(req, res);
        } catch (WrongInputException e) {
            sendError(res, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (CurrencyNotFoundException | ExchangeRateNotFoundException | ExchangeException e) {
            sendError(res, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (CurrencyAlreadyExistException | ExchangeRateAlreadyExistException e) {
            sendError(res, HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (DatabaseException e) {
            getServletContext().log("Unexpected DB error", e);
            sendError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        } catch (Exception e) {
            sendError(res, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Internal server error");
        }
    }

    private void sendError(HttpServletResponse res, int statusCode, String message) throws IOException {
        res.setStatus(statusCode);
        mapper.writeValue(res.getWriter(), Map.of("message", message));
    }
}
