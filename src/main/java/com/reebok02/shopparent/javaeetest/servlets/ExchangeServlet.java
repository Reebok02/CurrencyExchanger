package com.reebok02.shopparent.javaeetest.servlets;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.gson.Gson;
import com.reebok02.shopparent.javaeetest.models.Currency;
import com.reebok02.shopparent.javaeetest.models.ExchangeRate;
import com.reebok02.shopparent.javaeetest.services.CurrencyService;
import com.reebok02.shopparent.javaeetest.services.ExchangeRatesService;
import com.reebok02.shopparent.javaeetest.services.ExchangeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Optional;

public class ExchangeServlet extends HttpServlet {

    private final Gson gson = new Gson();
    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();
    private final CurrencyService currencyService = new CurrencyService();
    private ObjectMapper mapper;

    @Override
    public void init() throws ServletException {
        super.init();
        mapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String from = req.getParameter("from");
            String to = req.getParameter("to");
            Double amount = Double.valueOf(req.getParameter("amount"));


            if (from == null || from.isBlank() || to == null || to.isBlank() || amount.isInfinite() || amount.isNaN()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Required field is missing: from, to, amount\"}");
                return;
            }

            ExchangeService service = new ExchangeService(mapper);
            Optional<ObjectNode> exchange = service.exchange(from, to, amount);

            if (exchange.isPresent()) {
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write(exchange.get().toString());

            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\":\"Exchange rate not found\"}");
            }
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Fatal error");
        }


    }
}
