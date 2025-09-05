package com.reebok02.shopparent.javaeetest.servlets;

import com.google.gson.Gson;
import com.reebok02.shopparent.javaeetest.exceptions.DatabaseUnavailableException;
import com.reebok02.shopparent.javaeetest.models.Currency;
import com.reebok02.shopparent.javaeetest.models.ExchangeRate;
import com.reebok02.shopparent.javaeetest.services.ExchangeRatesService;
import com.reebok02.shopparent.javaeetest.utils.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

public class ExchangeRateServlet extends HttpServlet {

    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathCodeInfo = req.getPathInfo();

        if (pathCodeInfo != null && pathCodeInfo.startsWith("/")) {
            pathCodeInfo = pathCodeInfo.substring(1);
        }
        if (pathCodeInfo != null || !pathCodeInfo.isEmpty()) {
            if (pathCodeInfo.length() != 6) {
                resp.setContentType("application/json");
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "The pair's currency codes are missing in the address");
            }
            String baseCode = pathCodeInfo.substring(0, 3);
            String targetCode = pathCodeInfo.substring(3);
            System.out.println(baseCode + " " + targetCode);

            Optional<ExchangeRate> exchangeRate = null;
            try {
                exchangeRate = exchangeRatesService.getByCode(baseCode, targetCode);
            } catch (DatabaseUnavailableException e) {
                resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                resp.getWriter().println(e.getMessage());
            }

            //System.out.println(exchangeRate.isPresent());

            if (exchangeRate.isPresent()) {
                resp.setContentType("application/json");
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().print(new Gson().toJson(exchangeRate));
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\": \"ExchangeRate not found\"}");
            }
        } else {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            //resp.setContentType("application/json");
            resp.getWriter().write("{\"error\": \"Missing or empty required parameters\"}");
        }

    }

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (request.getMethod().equalsIgnoreCase("PATCH")) {
            try {
                doPatch(request, response);
            } catch (DatabaseUnavailableException e) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().println(e.getMessage());
            }
        } else {
            super.service(request, response);
        }
    }

    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException, DatabaseUnavailableException {
        String pathCodeInfo = req.getPathInfo();
        String requestBody = req.getReader().readLine();
        Optional<Double> validRate = Validator.validatePATCHRate(requestBody);

        if (validRate.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"error\": \"Missing form field: rate\"}");
            return;
        }


        if (pathCodeInfo != null && pathCodeInfo.startsWith("/")) {
            pathCodeInfo = pathCodeInfo.substring(1);
        }


        if (pathCodeInfo == null || pathCodeInfo.length() != 6) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"error\": \"Invalid currency pair format\"}");
            return;
        }
        String baseCode = pathCodeInfo.substring(0, 3);
        String targetCode = pathCodeInfo.substring(3);

        Optional<ExchangeRate> exchangeRate = exchangeRatesService.getByCode(baseCode, targetCode);
        if (exchangeRate.isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"error\": \"ExchangeRate not found\"}");
            return;
        }

        Optional<ExchangeRate> updatedExchangeRate = exchangeRatesService.update(exchangeRate.get(), validRate.get());
        if (updatedExchangeRate.isPresent()) {
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.setContentType("application/json");
            resp.getWriter().print(new Gson().toJson(updatedExchangeRate.get()));
        } else {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.setContentType("application/json");
            resp.getWriter().write("{\"error\": \"Failed to update ExchangeRate\"}");
        }

    }
}

