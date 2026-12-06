package dao;

import exeption.DataBaseException;
import exeption.ExchangeNotFoundExсeption;
import exeption.ExchangeRatesNotFoundExсeption;
import model.Currency;
import model.ExchangeRate;
import util.ConnectionManager;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExchangeRatesDao {
    private CurrencyDao currencyDao = new CurrencyDao();

    public List<ExchangeRate> getAll() {
        List<ExchangeRate> exchangeRates = new ArrayList<>();
        try (
                Connection connection = ConnectionManager.open();
                Statement statement = connection.createStatement();
                ResultSet sql = statement.executeQuery("select * from currency_exchange.public.exchangerates")) {
            while (sql.next()) {
                ExchangeRate exchangeRate1 = new ExchangeRate(sql.getInt(1), currencyDao.getCurrencyByID(sql.getInt(2)), currencyDao.getCurrencyByID(sql.getInt(3)), sql.getBigDecimal(4));
                exchangeRates.add(exchangeRate1);
            }
        } catch (SQLException e) {
            throw new DataBaseException(e.getMessage());
        }
        return exchangeRates;
    }

    public ExchangeRate getExchangeRateCode(String baseCurrency, String targetCurrency) {
        String sql = "select * from currency_exchange.public.exchangerates e join currency_exchange.public.currencies bc on e.basecurrencyid=bc.id join currency_exchange.public.currencies tc on e.targetcurrencyid=tc.id where bc.code=? and tc.code=?";
        try (Connection connection = ConnectionManager.open();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
        ) {
            preparedStatement.setString(1, baseCurrency);
            preparedStatement.setString(2, targetCurrency);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                Currency currencyBase = currencyDao.getCurrencyByID(resultSet.getInt("basecurrencyid"));
                Currency currencyTarget = currencyDao.getCurrencyByID(resultSet.getInt("targetcurrencyid"));
                ExchangeRate exchangeRate = new ExchangeRate(resultSet.getInt(1), currencyBase, currencyTarget, resultSet.getBigDecimal(4));
                return exchangeRate;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        throw new ExchangeRatesNotFoundExсeption();
    }

    public ExchangeRate insertExchangeRates(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        ExchangeRate exchangeRate = null;
        String sql = "insert into currency_exchange.public.exchangerates (basecurrencyid, targetcurrencyid, rate) VALUES (?,?,?)";
        try {
            Connection connection = ConnectionManager.open();
            PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            preparedStatement.setInt(1, currencyDao.getIdByCurrency(baseCurrencyCode));
            preparedStatement.setInt(2, currencyDao.getIdByCurrency(targetCurrencyCode));
            preparedStatement.setBigDecimal(3, rate);
            preparedStatement.executeUpdate();
            ResultSet resultSet = preparedStatement.getGeneratedKeys();
            if (resultSet.next()) {
                exchangeRate = new ExchangeRate(resultSet.getInt(1), currencyDao.getCurrencyCode(baseCurrencyCode), currencyDao.getCurrencyCode(targetCurrencyCode), rate);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return exchangeRate;
    }

    public ExchangeRate updateRate(ExchangeRate exchangeRate, BigDecimal bigDecimal) {
        String sql = "update currency_exchange.public.exchangerates set rate = ? where id = ?";
        try (Connection connection = ConnectionManager.open();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
        ) {
            preparedStatement.setBigDecimal(1, bigDecimal);
            preparedStatement.setInt(2, exchangeRate.getId());
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return getExchangeRateCode(exchangeRate.getBaseCurrency().getCode(), exchangeRate.getTargetCurrency().getCode());
    }

    public List<ExchangeRate> getExchangeRatesCodeByTargetCurrency(Currency currency) {
        List<ExchangeRate> exchangeRates = new ArrayList<>();
        String sql = "select * from currency_exchange.public.exchangerates e join public.currencies c on c.id = e.targetcurrencyid where c.code=?";
        try (Connection connection = ConnectionManager.open();
        PreparedStatement preparedStatement = connection.prepareStatement(sql);){
            preparedStatement.setString(1, currency.getCode());
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                ExchangeRate exchangeRate = new ExchangeRate(currencyDao.getCurrencyByID(resultSet.getInt("basecurrencyid")), currencyDao.getCurrencyByID(resultSet.getInt("targetcurrencyid")), resultSet.getBigDecimal("rate"));
                exchangeRates.add(exchangeRate);
                return exchangeRates;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        throw new ExchangeNotFoundExсeption();
    }
}
