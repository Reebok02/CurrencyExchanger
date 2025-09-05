package com.reebok02.shopparent.javaeetest.dao;

import com.reebok02.shopparent.javaeetest.exceptions.DatabaseUnavailableException;
import com.reebok02.shopparent.javaeetest.models.Currency;
import com.reebok02.shopparent.javaeetest.utils.DatabaseConnection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CurrencyDao {


    public List<Currency> getAll() throws DatabaseUnavailableException {
        List<Currency> currencyList = new ArrayList<>();
        String sql = "select * from Currencies";

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                Currency currency = new Currency();
                currency.setId(resultSet.getInt("id"));
                currency.setCode(resultSet.getString("code"));
                currency.setFullName(resultSet.getString("fullName"));
                currency.setSign(resultSet.getString("sign"));
                currencyList.add(currency);
            }

        } catch (SQLException e) {
            throw new DatabaseUnavailableException();
        }
        return currencyList;
    }

    public Currency save(Currency currency) throws DatabaseUnavailableException {
        if (currency.getCode() == null || currency.getCode().isEmpty()) {
            throw new IllegalArgumentException("Code cannot be null or empty");
        } else if (getAll().stream().anyMatch(c -> currency.getCode().equals(c.getCode()))) {
            throw new IllegalArgumentException("Code already exists");
        } else {

            String sql = "insert into Currencies (code, fullName, sign) values (?, ?, ?)";
            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, currency.getCode());
                statement.setString(2, currency.getFullName());
                statement.setString(3, currency.getSign());
                statement.executeUpdate();

                ResultSet generatedKeys = statement.getGeneratedKeys();
                if (generatedKeys.next()) {
                    currency.setId(generatedKeys.getInt(1));
                }
            } catch (SQLException e) {
                throw new DatabaseUnavailableException();
            }
            return currency;
        }

    }


    public Currency findCurrencyByCode(String code) throws DatabaseUnavailableException {
        Currency currency = null;
        String sql = "select * from Currencies where code = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                currency = new Currency();
                currency.setId(resultSet.getInt("id"));
                currency.setCode(resultSet.getString("code"));
                currency.setFullName(resultSet.getString("fullName"));
                currency.setSign(resultSet.getString("sign"));
            }
        } catch (SQLException e) {
            throw new DatabaseUnavailableException();
        }
        return currency;
    }
}
