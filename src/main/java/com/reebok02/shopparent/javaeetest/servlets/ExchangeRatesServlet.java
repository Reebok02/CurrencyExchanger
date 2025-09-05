package com.reebok02.shopparent.javaeetest.servlets;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.reebok02.shopparent.javaeetest.exceptions.DatabaseUnavailableException;
import com.reebok02.shopparent.javaeetest.models.Currency;
import com.reebok02.shopparent.javaeetest.models.ExchangeRate;
import com.reebok02.shopparent.javaeetest.services.CurrencyService;
import com.reebok02.shopparent.javaeetest.services.ExchangeRatesService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Optional;

public class ExchangeRatesServlet extends HttpServlet {

    private final Gson gson = new Gson();
    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();
    private final CurrencyService currencyService = new CurrencyService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        List<ExchangeRate> list = null;
        try {
            list = exchangeRatesService.getAllExchangeRates();
        } catch (DatabaseUnavailableException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().println(e.getMessage());
        }

        // Преобразуем список валют в JSON строку
        String jsonResponse = new Gson().toJson(list); // Используем Gson для сериализации

        try (PrintWriter printWriter = resp.getWriter()) {  // Используем try-with-resources для автоматического закрытия потока
            printWriter.write(jsonResponse);  // Пишем JSON в ответ

        }
        if (!list.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_OK);
        } else {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String baseCurrencyCode = req.getParameter("baseCurrencyCode");
        String targetCurrencyCode = req.getParameter("targetCurrencyCode");
        String rate = req.getParameter("rate");


        if (baseCurrencyCode == null || targetCurrencyCode == null || rate == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Missing or empty required parameters\"}");
        }

        try {
            if (exchangeRatesService.getByCode(baseCurrencyCode, targetCurrencyCode).isPresent()) {
                resp.setStatus(HttpServletResponse.SC_CONFLICT);
                resp.getWriter().write("{\"error\": \"ExchangeRate already exists\"}");
            } else {
                if (currencyService.getCurrencyByCode(baseCurrencyCode).isPresent() &&
                        currencyService.getCurrencyByCode(targetCurrencyCode).isPresent()
                        && rate != null) {

                    ExchangeRate exchangeRate = new ExchangeRate(currencyService.getCurrencyByCode(baseCurrencyCode).get(),
                            currencyService.getCurrencyByCode(targetCurrencyCode).get(), Double.parseDouble(rate));
                    Optional<ExchangeRate> savedExchangeRates = exchangeRatesService.save(exchangeRate);
                    if (savedExchangeRates.isPresent()) {
                        resp.setStatus(HttpServletResponse.SC_CREATED);
                        resp.setContentType("application/json");
                        resp.setCharacterEncoding("UTF-8");

                        resp.getWriter().write(gson.toJson(savedExchangeRates.get()));
                    }
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"error\": \"Currency not found\"}");
                }

            }
        } catch (DatabaseUnavailableException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().println(e.getMessage());
        }


    }
}
