package service;

import dao.ExchangeRatesDao;
import model.ExchangeRates;

import java.math.BigDecimal;
import java.util.List;

public class ExchangeRatesService {

    ExchangeRatesDao exchangeRatesDao = new ExchangeRatesDao();

    public List<ExchangeRates> getAllExchangeRates() {
        return exchangeRatesDao.getAll();
    }

    public ExchangeRates getExchangeRatesByCode(String baseCurrencyCode, String targetCurrencyCode) {
        return exchangeRatesDao.getExchangeRateCode(baseCurrencyCode,targetCurrencyCode);
    }

    public ExchangeRates insertExchangeRates(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        ExchangeRates exchangeRates = exchangeRatesDao.insertExchangeRates(baseCurrencyCode, targetCurrencyCode, rate);
        return exchangeRates;
    }

    public ExchangeRates updateRate(ExchangeRates exchangeRates, BigDecimal bigDecimal) {
        return exchangeRatesDao.updateRate(exchangeRates, bigDecimal);
    }
}
