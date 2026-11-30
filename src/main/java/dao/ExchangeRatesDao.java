package dao;

import exeption.DataBaseException;
import exeption.ExchangeRatesNotFoundExсeption;
import model.Currency;
import model.ExchangeRates;
import util.ConnectionManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExchangeRatesDao {
    private CurrencyDao currencyDao = new CurrencyDao();

    public List<ExchangeRates> getAll() {
        List<ExchangeRates> exchangeRates = new ArrayList<>();
        try (
                Connection connection = ConnectionManager.open();
                Statement statement = connection.createStatement();
                ResultSet sql = statement.executeQuery("select * from currency_exchange.public.exchangerates")) {
            while (sql.next()) {
                ExchangeRates exchangeRates1 = new ExchangeRates(sql.getInt(1), currencyDao.getCurrencyID(sql.getInt(2)), currencyDao.getCurrencyID(sql.getInt(3)), sql.getBigDecimal(4));
                exchangeRates.add(exchangeRates1);
            }
        } catch (SQLException e) {
            throw new DataBaseException(e.getMessage());
        }
        return exchangeRates;
    }

    public ExchangeRates getExchangeRateCode(String baseCurrency, String targetCurrency) {
        String sql = "select * from currency_exchange.public.exchangerates e join currency_exchange.public.currencies bc on e.basecurrencyid=bc.id join currency_exchange.public.currencies tc on e.targetcurrencyid=tc.id where bc.code=? and tc.code=?";
        try (Connection connection = ConnectionManager.open();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
        ) {
            preparedStatement.setString(1, baseCurrency);
            preparedStatement.setString(2, targetCurrency);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                Currency currencyBase = currencyDao.getCurrencyID(resultSet.getInt("basecurrencyid"));
                Currency currencyTarget = currencyDao.getCurrencyID(resultSet.getInt("targetcurrencyid"));
                ExchangeRates exchangeRates = new ExchangeRates(resultSet.getInt(1), currencyBase, currencyTarget, resultSet.getBigDecimal(4));
                return exchangeRates;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        throw new ExchangeRatesNotFoundExсeption();
    }

    public ExchangeRates insertExchangeRates(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        ExchangeRates exchangeRates = null;
        String sql = "insert into currency_exchange.public.exchangerates (basecurrencyid, targetcurrencyid, rate) VALUES (?,?,?)";
        try {
            Connection connection = ConnectionManager.open();
            PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setInt(1, currencyDao.getIdCurrency(baseCurrencyCode));
            preparedStatement.setInt(2, currencyDao.getIdCurrency(targetCurrencyCode));
            preparedStatement.setBigDecimal(3, rate);
            preparedStatement.executeUpdate();
            ResultSet resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                exchangeRates = new ExchangeRates(resultSet.getInt(1), currencyDao.getCurrencyCode(baseCurrencyCode), currencyDao.getCurrencyCode(targetCurrencyCode), rate);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return exchangeRates;
    }

    public ExchangeRates updateRate(ExchangeRates exchangeRates, BigDecimal bigDecimal) {
        String sql = "update currency_exchange.public.exchangerates set rate = ? where id = ?";
        try (Connection connection = ConnectionManager.open();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
        ) {
            preparedStatement.setBigDecimal(1, bigDecimal);
            preparedStatement.setInt(2, exchangeRates.getId());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return getExchangeRateCode(exchangeRates.getBaseCurrency().getCode(),exchangeRates.getTargetCurrency().getCode());
    }
}
