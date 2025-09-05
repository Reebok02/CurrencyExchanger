package com.reebok02.shopparent.javaeetest.services;


import com.reebok02.shopparent.javaeetest.dao.CurrencyDao;
import com.reebok02.shopparent.javaeetest.exceptions.DatabaseUnavailableException;
import com.reebok02.shopparent.javaeetest.models.Currency;

import java.util.List;
import java.util.Optional;

public class CurrencyService {

    public final CurrencyDao currencyDao = new CurrencyDao();

    public List<Currency> getAllCurrencies() throws DatabaseUnavailableException {
        return currencyDao.getAll();
    }

    public Currency save(Currency currency) throws DatabaseUnavailableException {
        return currencyDao.save(currency);
    }

    public Optional<Currency> getCurrencyByCode(String code) throws DatabaseUnavailableException {
        return Optional.ofNullable(currencyDao.findCurrencyByCode(code));
    }
}
