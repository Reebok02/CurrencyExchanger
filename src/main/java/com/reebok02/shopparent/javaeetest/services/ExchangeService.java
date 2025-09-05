package com.reebok02.shopparent.javaeetest.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.reebok02.shopparent.javaeetest.dao.ExchangeRatesDao;
import com.reebok02.shopparent.javaeetest.exceptions.DatabaseUnavailableException;
import com.reebok02.shopparent.javaeetest.models.Currency;
import com.reebok02.shopparent.javaeetest.models.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

public class ExchangeService {

    private final ObjectMapper mapper;

    public ExchangeService(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public Optional<ObjectNode> exchange(String from, String to, double amount) throws DatabaseUnavailableException {
        ExchangeRatesDao dao = new ExchangeRatesDao();


        Optional<ExchangeRate> exchange = dao.getExchangeRateByCode(from, to);
        //AB
        if (exchange.isPresent()) {
            double rate = exchange.get().getRate();
            return Optional.of(sendResponse(exchange.get().getBaseCurrency(),
                    exchange.get().getTargetCurrency(),
                    rate, amount));

        }

        //BA
        exchange = dao.getExchangeRateByCode(to, from);
        if (exchange.isPresent()) {
            double inverseRate = BigDecimal.ONE.
                    divide(BigDecimal.valueOf(exchange.get().getRate()), 6, RoundingMode.HALF_UP)
                    .doubleValue();
            return Optional.of(sendResponse(exchange.get().getBaseCurrency(),
                    exchange.get().getTargetCurrency(),
                    inverseRate, amount));

        }

        //USD
        Optional<ExchangeRate> exchangeUSDA = dao.getExchangeRateByCode("USD", from);
        Optional<ExchangeRate> exchangeUSDB = dao.getExchangeRateByCode("USD", to);

        if (exchangeUSDA.isPresent() && exchangeUSDB.isPresent()) {
            double rate = BigDecimal.valueOf(exchangeUSDB.get().getRate())
                    .divide(BigDecimal.valueOf(exchangeUSDA.get().getRate()), 6, RoundingMode.HALF_UP)
                    .doubleValue();
            return Optional.of(sendResponse(exchangeUSDA.get().getBaseCurrency(),
                    exchangeUSDB.get().getTargetCurrency(),
                    rate, amount));

        }
        return Optional.empty();
    }


    private ObjectNode sendResponse(Currency base, Currency target, double rate, double amount) {

        BigDecimal convertedRate = BigDecimal.valueOf(rate)
                .multiply(BigDecimal.valueOf(amount))
                .setScale(2, RoundingMode.HALF_UP);

        ObjectNode rootNode = mapper.createObjectNode();
        rootNode.set("baseCurrency", mapper.valueToTree(base));
        rootNode.set("targetCurrency", mapper.valueToTree(target));
        rootNode.put("rate", rate);
        rootNode.put("amount", amount);
        rootNode.put("convertedAmount", convertedRate.doubleValue());
        return rootNode;
    }


}