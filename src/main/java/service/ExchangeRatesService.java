package service;

import dao.ExchangeRatesDao;
import exeption.ExchangeNotFoundExсeption;
import model.Currency;
import model.ExchangeRate;

import java.math.BigDecimal;
import java.util.ArrayList;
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

    public List<ExchangeRate> getExchangeRatesforScanarioC(List<ExchangeRate> exchangeRatesTargetCurrencyByBaseCurrency, List<ExchangeRate> exchangeRatesTargetCurrencyByTargetCurrency) {
        List<ExchangeRate> exchangeRates = new ArrayList<>();
        for (ExchangeRate exchangeRateTargetCurrencyByBaseCurrency : exchangeRatesTargetCurrencyByBaseCurrency) {
            for (ExchangeRate exchangeRateTargetCurrencyByTargetCurrency : exchangeRatesTargetCurrencyByTargetCurrency) {
                if (isEqualBaseCurrency(exchangeRateTargetCurrencyByBaseCurrency,exchangeRateTargetCurrencyByTargetCurrency)){
                    exchangeRates.add(exchangeRateTargetCurrencyByBaseCurrency);
                    exchangeRates.add(exchangeRateTargetCurrencyByTargetCurrency);
                    return exchangeRates;
                }
            }
            exchangeRates.clear();
        }
        throw new ExchangeNotFoundExсeption();
    }

    private boolean isEqualBaseCurrency(ExchangeRate exchangeRateTargetCurrencyByBaseCurrency, ExchangeRate exchangeRateTargetCurrencyByTargetCurrency) {
        return  exchangeRateTargetCurrencyByBaseCurrency.getBaseCurrency().getCode().equals(exchangeRateTargetCurrencyByTargetCurrency.getBaseCurrency().getCode());
    }
}
