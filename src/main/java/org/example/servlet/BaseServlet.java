package org.example.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.exception.WrongInputException;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

public abstract class BaseServlet extends HttpServlet {
    private ObjectMapper mapper;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.mapper = (ObjectMapper) config.getServletContext().getAttribute("objectMapper");
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("PATCH".equalsIgnoreCase(req.getMethod())) {
            doPatch(req, resp);
        } else {
            super.service(req, resp);
        }
    }

    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    protected void sendJson(HttpServletResponse resp, int statusCode, Object data) throws IOException {
        resp.setStatus(statusCode);
        mapper.writeValue(resp.getWriter(), data);
    }

    protected String extractPathParameter(HttpServletRequest req) {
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

    protected String getRequiredParameter(HttpServletRequest req, String param) {
        String value = req.getParameter(param);
        if (value == null || value.isBlank()) {
            throw new WrongInputException("отсутствует нужное поле: " + param);
        }
        return value.trim();
    }
}
