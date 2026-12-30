package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exeption.exchangeRatesNotFoundException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ExchangeRate;
import service.ExchangeRatesService;
import util.ResponseUtils;
import util.StringUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/exchangeRate/*")
public class ExchangeRateCodeServlet extends HttpServlet {
    private final ExchangeRatesServlet exchangeRatesServlet = new ExchangeRatesServlet();
    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String CodeExchangeRate = req.getPathInfo().substring(1);
        if (StringUtil.isBlank(CodeExchangeRate) || !StringUtil.isValidCodeExchangeRate(CodeExchangeRate)) {
            ResponseUtils.sendResponse(resp, mapper, 400, "error: invalid value Exchange Rates");
            return;
        }
        String baseCurrencyCode = createdBaseCurrency(CodeExchangeRate);
        String targetCurrencyCode = getTargetCurrency(CodeExchangeRate);

        if (StringUtil.isBlank(baseCurrencyCode, targetCurrencyCode) || !StringUtil.isCurrenciesValidCode(baseCurrencyCode, targetCurrencyCode)) {
            ResponseUtils.sendResponse(resp, mapper, 400, "error: invalid value code Exchange Rates");
            return;
        }
        ExchangeRate exchangeRate;
        try {
            exchangeRate = exchangeRatesService.getExchangeRatesByCode(baseCurrencyCode, targetCurrencyCode);
        } catch (exchangeRatesNotFoundException e) {
            ResponseUtils.sendResponse(resp, mapper, 404, "error: this ExchangeRate does not exist in the database");
            return;
        }
        mapper.writeValue(resp.getWriter(), exchangeRate);
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String CodeExchangeRate = req.getPathInfo().substring(1);

        Map<String, String> params = parseFormBody(req);
        String rateString = params.get("rate");

        if (StringUtil.isBlank(CodeExchangeRate) || !StringUtil.isValidCodeExchangeRate(CodeExchangeRate)) {
            ResponseUtils.sendResponse(resp, mapper, 400, "error: invalid value code Exchange Rates");
            return;
        }

        String baseCurrencyCode = createdBaseCurrency(CodeExchangeRate);
        String targetCurrencyCode = getTargetCurrency(CodeExchangeRate);

        if (StringUtil.isBlank(baseCurrencyCode, targetCurrencyCode, rateString) || !StringUtil.isCurrenciesValidCode(baseCurrencyCode, targetCurrencyCode) || !StringUtil.isRateValid(rateString)) {
            ResponseUtils.sendResponse(resp, mapper, 400, "error: invalid value code and rate Exchange Rates");
            return;
        }
        ExchangeRate exchangeRate;
        try {
            exchangeRate = exchangeRatesService.getExchangeRatesByCode(baseCurrencyCode, targetCurrencyCode);
        } catch (exchangeRatesNotFoundException e) {
            ResponseUtils.sendResponse(resp, mapper, 404, "error: this ExchangeRate does not exist in the database");
            return;
        }
        ExchangeRate exchangeRateNew = exchangeRatesService.updateRate(exchangeRate, new BigDecimal(rateString));
        resp.setStatus(HttpServletResponse.SC_OK);
        mapper.writeValue(resp.getWriter(), exchangeRateNew);
    }

    private Map<String, String> parseFormBody(HttpServletRequest req) throws IOException {
        Map<String, String> params = new HashMap<>();
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        String body = sb.toString();
        String[] keyValue = body.split("=");
        if (keyValue.length == 2) {
            params.put(keyValue[0], keyValue[1]);
        }
        return params;
    }

    private static String getTargetCurrency(String exchangeRate) {
        return exchangeRate.substring(3, 6);
    }

    private String createdBaseCurrency(String exchangeRate) {
        return exchangeRate.substring(0, 3);
    }
}
