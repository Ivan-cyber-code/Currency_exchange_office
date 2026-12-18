package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exeption.CurrencyNotFoundException;
import exeption.ExchangeRatesNotFoundException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ExchangeRate;
import service.CurrencyService;
import service.ExchangeRatesService;
import util.ResponseUtils;
import util.StringUtil;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {
    private final CurrencyService currencyService = new CurrencyService();
    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<ExchangeRate> exchangeRateList = exchangeRatesService.getAllExchangeRates();

        mapper.writeValue(resp.getWriter(), exchangeRateList);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {


        String baseCurrencyCode = req.getParameter("baseCurrencyCode");
        String targetCurrencyCode = req.getParameter("targetCurrencyCode");
        String rateString = req.getParameter("rate");

        if (StringUtil.isBlank(baseCurrencyCode, targetCurrencyCode, rateString) || isCurrenciesValidCode(baseCurrencyCode, targetCurrencyCode) || isRateNegative(new BigDecimal(rateString))) {
            ResponseUtils.sendError(resp, mapper, 400, "Error: One or more fields are invalid for creating exchangeRates");
            return;
        }

        try {
            currencyService.getCurrencyCode(baseCurrencyCode);
            currencyService.getCurrencyCode(targetCurrencyCode);
        } catch (CurrencyNotFoundException e) {
            ResponseUtils.sendError(resp, mapper, 404, "error: one or both currencies do not exist in the database");
            return;
        }

        try {
            exchangeRatesService.getExchangeRatesByCode(baseCurrencyCode, targetCurrencyCode);
            ResponseUtils.sendError(resp, mapper, 409, "error: exchangeRates already exists");
        } catch (ExchangeRatesNotFoundException e) {
            ExchangeRate newExchangeRate = exchangeRatesService.insertExchangeRates(baseCurrencyCode, targetCurrencyCode, new BigDecimal(rateString));
            resp.setStatus(HttpServletResponse.SC_OK);
            mapper.writeValue(resp.getWriter(), newExchangeRate);
        }
    }

     boolean isRateNegative(BigDecimal bigDecimal) {
        return bigDecimal.compareTo(BigDecimal.ZERO) <= 0;
    }

     boolean isCurrenciesValidCode(String baseCurrencyCode, String targetCurrencyCode) {
        return baseCurrencyCode.equalsIgnoreCase(targetCurrencyCode);
    }
}
