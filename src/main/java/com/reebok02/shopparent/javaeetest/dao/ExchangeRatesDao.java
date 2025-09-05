package com.reebok02.shopparent.javaeetest.dao;

import com.reebok02.shopparent.javaeetest.exceptions.DatabaseUnavailableException;
import com.reebok02.shopparent.javaeetest.models.Currency;
import com.reebok02.shopparent.javaeetest.models.ExchangeRate;
import com.reebok02.shopparent.javaeetest.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExchangeRatesDao {

    public List<ExchangeRate> getAll() throws DatabaseUnavailableException {
        List<ExchangeRate> exchangeRatesList = new ArrayList<>();

        String sql = """
                            SELECT ExchangeRates.id, base.*, target.*, rate FROM ExchangeRates
                            JOIN Currencies AS base ON ExchangeRates.baseCurrencyId = base.id 
                            JOIN Currencies AS target ON ExchangeRates.targetCurrencyId = target.id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                exchangeRatesList.add(getExchangeFromQuery(resultSet));
            }

        } catch (SQLException e) {
            throw new DatabaseUnavailableException();
        }
        return exchangeRatesList;
    }

    public Optional<ExchangeRate> save(ExchangeRate exchangeRates) throws DatabaseUnavailableException {

        String sql = """
                INSERT INTO ExchangeRates (baseCurrencyId, targetCurrencyId, rate)
                VALUES ((SELECT id FROM currencies WHERE code=?),
                        (SELECT id FROM currencies WHERE code=?),
                        ?)""";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, exchangeRates.getBaseCurrency().getCode());
            statement.setString(2, exchangeRates.getTargetCurrency().getCode());
            statement.setDouble(3, exchangeRates.getRate());
            statement.executeUpdate();

            return getExchangeRateByCode(exchangeRates.getBaseCurrency().getCode(), exchangeRates.getTargetCurrency().getCode());

        } catch (SQLException e) {
            throw new DatabaseUnavailableException();
        }
    }

    public Optional<ExchangeRate> getExchangeRateByCode(String baseCode, String targetCode) throws DatabaseUnavailableException {
        ExchangeRate exchangeRate = null;
        String sql = """
                select ExchangeRates.id, base.*, target.*, rate from ExchangeRates 
                 JOIN Currencies AS base ON ExchangeRates.baseCurrencyId = base.id
                 JOIN Currencies AS target ON ExchangeRates.targetCurrencyId = target.id
                where base.code = ? and target.code = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
        ) {

            statement.setString(1, baseCode);
            statement.setString(2, targetCode);
            ResultSet resultSet = statement.executeQuery();

            //System.out.println(resultSet.next());

            while (resultSet.next()) {
                exchangeRate = getExchangeFromQuery(resultSet);
                System.out.println(exchangeRate.toString());
            }
            return Optional.ofNullable(exchangeRate);

        } catch (SQLException e) {
            throw new DatabaseUnavailableException();
        }

    }



    public Optional<ExchangeRate> update(ExchangeRate exchangeRate, Double rate) throws DatabaseUnavailableException {

        String sql = """
                UPDATE ExchangeRates SET rate = ? 
                WHERE (SELECT id FROM Currencies where code = ?) = baseCurrencyId 
                AND (SELECT id FROM Currencies where code = ?) = targetCurrencyId
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setDouble(1, rate);
            preparedStatement.setString(2, exchangeRate.getBaseCurrency().getCode()); // Используем ID
            preparedStatement.setString(3, exchangeRate.getTargetCurrency().getCode());

            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return getExchangeRateByCode(exchangeRate.getBaseCurrency().getCode(), exchangeRate.getTargetCurrency().getCode());
    }

    private ExchangeRate getExchangeFromQuery(ResultSet result) throws SQLException {
        int exchangeRateId = result.getInt(1);

        int currencyId = result.getInt(2);
        String currencyCode = result.getString(3);
        String currencyFullName = result.getString(4);
        String currencySign = result.getString(5);
        Currency base = new Currency(currencyId, currencyCode, currencyFullName, currencySign);

        currencyId = result.getInt(6);
        currencyCode = result.getString(7);
        currencyFullName = result.getString(8);
        currencySign = result.getString(9);
        Currency target = new Currency(currencyId, currencyCode, currencyFullName, currencySign);

        double rate = result.getDouble(10);

        return new ExchangeRate(exchangeRateId, base, target, rate);
    }

}

