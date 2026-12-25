package dao;

import exeption.DataBaseException;
import exeption.ExchangeNotFoundException;
import exeption.exchangeRatesNotFoundException;
import model.Currency;
import model.ExchangeRate;
import util.ConnectionManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExchangeRatesDao {
    private final CurrencyDao currencyDao = new CurrencyDao();

    public List<ExchangeRate> getAllExchangeRates() {
        List<ExchangeRate> exchangeRates = new ArrayList<>();
        try (
                Connection connection = ConnectionManager.open();
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery("select * from currency_exchange.public.exchangerates")) {
            while (resultSet.next()) {
                ExchangeRate exchangeRate1 = new ExchangeRate(resultSet.getInt(1), currencyDao.getCurrencyById(resultSet.getInt(2)), currencyDao.getCurrencyById(resultSet.getInt(3)), resultSet.getBigDecimal(4));
                exchangeRates.add(exchangeRate1);
            }
        } catch (SQLException e) {
            throw new DataBaseException(e.getMessage());
        }
        return exchangeRates;
    }

    public ExchangeRate getExchangeRateByCodeCurrencies(String baseCurrency, String targetCurrency) {
        String sql = "select * from currency_exchange.public.exchangerates e join currency_exchange.public.currencies bc on e.basecurrencyid=bc.id join currency_exchange.public.currencies tc on e.targetcurrencyid=tc.id where bc.code=? and tc.code=?";
        try (Connection connection = ConnectionManager.open();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, baseCurrency);
            preparedStatement.setString(2, targetCurrency);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                Currency currencyBase = currencyDao.getCurrencyById(resultSet.getInt("basecurrencyid"));
                Currency currencyTarget = currencyDao.getCurrencyById(resultSet.getInt("targetcurrencyid"));
                return new ExchangeRate(resultSet.getInt(
                        "id"
                ), currencyBase, currencyTarget, resultSet.getBigDecimal(4));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        throw new exchangeRatesNotFoundException();
    }

    public ExchangeRate insertExchangeRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        ExchangeRate exchangeRate = null;
        String sql = "insert into currency_exchange.public.exchangerates (basecurrencyid, targetcurrencyid, rate) VALUES (?,?,?)";
        try
                (Connection connection = ConnectionManager.open();
                 PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setInt(1, currencyDao.getIdByCode(baseCurrencyCode));
            preparedStatement.setInt(2, currencyDao.getIdByCode(targetCurrencyCode));
            preparedStatement.setBigDecimal(3, rate);
            preparedStatement.executeUpdate();
            ResultSet resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                exchangeRate = new ExchangeRate(resultSet.getInt("id"), currencyDao.getCurrencyByCode(baseCurrencyCode), currencyDao.getCurrencyByCode(targetCurrencyCode), rate);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return exchangeRate;
    }

    public ExchangeRate updateRate(ExchangeRate exchangeRate, BigDecimal bigDecimal) {
        String sql = "update currency_exchange.public.exchangerates set rate = ? where id = ?";
        try (Connection connection = ConnectionManager.open();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)
        ) {
            preparedStatement.setBigDecimal(1, bigDecimal);
            preparedStatement.setInt(2, exchangeRate.id());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return getExchangeRateByCodeCurrencies(exchangeRate.baseCurrency().code(), exchangeRate.targetCurrency().code());
    }

    public List<ExchangeRate> getExchangeRatesByTargetCurrency(Currency currency) {
        List<ExchangeRate> exchangeRates = new ArrayList<>();
        String sql = "select * from currency_exchange.public.exchangerates e join public.currencies c on c.id = e.targetcurrencyid where c.code=?";
        try (Connection connection = ConnectionManager.open();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, currency.code());
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                ExchangeRate exchangeRate = new ExchangeRate(resultSet.getInt("id"), currencyDao.getCurrencyById(resultSet.getInt("basecurrencyid")), currencyDao.getCurrencyById(resultSet.getInt("targetcurrencyid")), resultSet.getBigDecimal("rate"));
                exchangeRates.add(exchangeRate);
                return exchangeRates;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        throw new ExchangeNotFoundException();
    }
}
