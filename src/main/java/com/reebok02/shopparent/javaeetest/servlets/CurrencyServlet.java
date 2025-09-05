package com.reebok02.shopparent.javaeetest.servlets;

import com.google.gson.Gson;
import com.reebok02.shopparent.javaeetest.exceptions.DatabaseUnavailableException;
import com.reebok02.shopparent.javaeetest.models.Currency;
import com.reebok02.shopparent.javaeetest.services.CurrencyService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Optional;


public class CurrencyServlet extends HttpServlet {

    private final CurrencyService currencyService = new CurrencyService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathCodeInfo = req.getPathInfo();

        if (pathCodeInfo != null && pathCodeInfo.startsWith("/")) {
            pathCodeInfo = pathCodeInfo.substring(1);
        }

        String code = pathCodeInfo;
        System.out.println(code);
        if (code != null || !code.isEmpty()) {
            Optional<Currency> currency = Optional.empty();
            try {
                currency = currencyService.getCurrencyByCode(code);
            } catch (DatabaseUnavailableException e) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().println(e.getMessage());
            }
            System.out.println(currency.toString());
            if (currency.isPresent()) {
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.setContentType("application/json");
                resp.getWriter().print(new Gson().toJson(currency));
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\": \"Currency not found\"}");
            }
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Missing currency code\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        super.doPost(req, resp);
    }
}
