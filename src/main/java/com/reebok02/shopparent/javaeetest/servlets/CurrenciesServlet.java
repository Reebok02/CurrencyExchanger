package com.reebok02.shopparent.javaeetest.servlets;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.List;



public class CurrenciesServlet extends HttpServlet {

    private final CurrencyService currencyService = new CurrencyService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        List<Currency> list = null;
        try {
            list = currencyService.getAllCurrencies();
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
        ObjectMapper objectMapper = new ObjectMapper();
        Currency currency = objectMapper.readValue(req.getReader(), Currency.class);

        String code = currency.getCode();
        String fullName = currency.getFullName();
        String sign = currency.getSign();


        // Проверка на null или пустые значения
        if (code == null || code.isEmpty() || fullName == null || fullName.isEmpty() || sign == null || sign.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Missing or empty required parameters\"}");
        } else {
            try {
                if (currencyService.getCurrencyByCode(code).isPresent()) {
                    resp.setStatus(HttpServletResponse.SC_CONFLICT);
                    resp.getWriter().write("{\"error\": \"Duplicate currency code\"}");
                } else {
                    currencyService.save(currency);
                    resp.setStatus(HttpServletResponse.SC_CREATED);
                    resp.setContentType("application/json");
                    resp.getWriter().write(new Gson().toJson(currency));
                }
            } catch (DatabaseUnavailableException e) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().println(e.getMessage());
            }
        }
    }
}
