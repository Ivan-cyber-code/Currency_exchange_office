package service;

import dao.ExchangeRatesDao;
import model.Currency;
import model.ExchangeRate;

import java.math.BigDecimal;
import java.util.List;

public class ExchangeRatesService {

    ExchangeRatesDao exchangeRatesDao = new ExchangeRatesDao();

    public List<ExchangeRate> getAllExchangeRates() {
        return exchangeRatesDao.getAll();
    }

    public ExchangeRate getExchangeRatesByCode(String baseCurrencyCode, String targetCurrencyCode) {
        return exchangeRatesDao.getExchangeRateCode(baseCurrencyCode,targetCurrencyCode);
    }

    public ExchangeRate insertExchangeRates(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        ExchangeRate exchangeRate = exchangeRatesDao.insertExchangeRates(baseCurrencyCode, targetCurrencyCode, rate);
        return exchangeRate;
    }

    public ExchangeRate updateRate(ExchangeRate exchangeRate, BigDecimal bigDecimal) {
        return exchangeRatesDao.updateRate(exchangeRate, bigDecimal);
    }

    public List<ExchangeRate> getExchangeRatesByTargetCurrency(Currency baseCurrency) {
        return exchangeRatesDao.getExchangeRatesCodeByTargetCurrency(baseCurrency);
    }

    public List<ExchangeRate> getExchangeRatesforScanarioC(List<ExchangeRate> exchangeRateTargetCurrencyBaseCurrency, List<ExchangeRate> exchangeRateTargetCurrencyTargetCurrency) {
        return null;
    }
}
