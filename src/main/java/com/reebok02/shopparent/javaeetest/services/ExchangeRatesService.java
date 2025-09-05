package com.reebok02.shopparent.javaeetest.services;

import com.reebok02.shopparent.javaeetest.dao.ExchangeRatesDao;
import com.reebok02.shopparent.javaeetest.exceptions.DatabaseUnavailableException;
import com.reebok02.shopparent.javaeetest.models.ExchangeRate;

import java.util.List;
import java.util.Optional;

public class ExchangeRatesService {

    private final ExchangeRatesDao exchangeRatesDao = new ExchangeRatesDao();

    public List<ExchangeRate> getAllExchangeRates() throws DatabaseUnavailableException {
        return exchangeRatesDao.getAll();
    }

    public Optional<ExchangeRate> save(ExchangeRate exchangeRates) throws DatabaseUnavailableException {
        return exchangeRatesDao.save(exchangeRates);
    }

    public Optional<ExchangeRate> getByCode (String baseCode, String targetCode)throws DatabaseUnavailableException  {
        return exchangeRatesDao.getExchangeRateByCode(baseCode, targetCode);
    }

    public Optional<ExchangeRate> update(ExchangeRate exchangeRate, Double rate)throws DatabaseUnavailableException  {
        return exchangeRatesDao.update(exchangeRate, rate);
    }
}
