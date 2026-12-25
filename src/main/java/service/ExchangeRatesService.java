package service;

import dao.ExchangeRatesDao;
import exeption.ExchangeNotFoundException;
import model.Currency;
import model.ExchangeRate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ExchangeRatesService {

    final ExchangeRatesDao exchangeRatesDao = new ExchangeRatesDao();

    public List<ExchangeRate> getAllExchangeRates() {
        return exchangeRatesDao.getAllExchangeRates();
    }

    public ExchangeRate getExchangeRatesByCode(String baseCurrencyCode, String targetCurrencyCode) {
        return exchangeRatesDao.getExchangeRateByCodeCurrencies(baseCurrencyCode,targetCurrencyCode);
    }

    public ExchangeRate insertExchangeRates(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        return exchangeRatesDao.insertExchangeRate(baseCurrencyCode, targetCurrencyCode, rate);
    }

    public ExchangeRate updateRate(ExchangeRate exchangeRate, BigDecimal bigDecimal) {
        return exchangeRatesDao.updateRate(exchangeRate, bigDecimal);
    }

    public List<ExchangeRate> getExchangeRatesByTargetCurrency(Currency baseCurrency) {
        return exchangeRatesDao.getExchangeRatesByTargetCurrency(baseCurrency);
    }

    public List<ExchangeRate> getExchangeRatesForScenarioC(List<ExchangeRate> exchangeRatesTargetCurrencyByBaseCurrency, List<ExchangeRate> exchangeRatesTargetCurrencyByTargetCurrency) {
        List<ExchangeRate> exchangeRates = new ArrayList<>();
        for (ExchangeRate exchangeRateTargetCurrencyByBaseCurrency : exchangeRatesTargetCurrencyByBaseCurrency) {
            for (ExchangeRate exchangeRateTargetCurrencyByTargetCurrency : exchangeRatesTargetCurrencyByTargetCurrency) {
                if (isEqualBaseCurrency(exchangeRateTargetCurrencyByBaseCurrency,exchangeRateTargetCurrencyByTargetCurrency)){
                    exchangeRates.add(exchangeRateTargetCurrencyByBaseCurrency);
                    exchangeRates.add(exchangeRateTargetCurrencyByTargetCurrency);
                    return exchangeRates;
                }
            }
        }
        throw new ExchangeNotFoundException();
    }

    private boolean isEqualBaseCurrency(ExchangeRate exchangeRateTargetCurrencyByBaseCurrency, ExchangeRate exchangeRateTargetCurrencyByTargetCurrency) {
        return  exchangeRateTargetCurrencyByBaseCurrency.baseCurrency().code().equals(exchangeRateTargetCurrencyByTargetCurrency.baseCurrency().code());
    }
}
