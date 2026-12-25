package service;

import dao.CurrencyDao;
import exeption.CurrencyAlreadyExistsException;
import exeption.CurrencyNotFoundException;
import model.Currency;

import java.sql.SQLException;
import java.util.List;

public class CurrencyService {
    final CurrencyDao currencyDao = new CurrencyDao();

    public List<Currency> getAllCurrencies() {
        return currencyDao.getAllCurrencies();
    }

    public Currency getCurrencyCode(String CurrencyCode) {
        return currencyDao.getCurrencyByCode(CurrencyCode);
    }

    public Currency insertCurrency(Currency currency) throws SQLException {
        try {
            currencyDao.getCurrencyByCode(currency.code());
        } catch (CurrencyNotFoundException e) {
            return currencyDao.insertCurrency(currency);
        }
        throw new CurrencyAlreadyExistsException();
    }
}
