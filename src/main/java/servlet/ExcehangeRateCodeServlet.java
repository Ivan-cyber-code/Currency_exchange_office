package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exeption.ExchangeRatesNotFoundExсeption;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ExchangeRates;
import service.ExchangeRatesService;
import util.ResponseUtils;
import util.StringUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/exchangeRate/*")
public class ExcehangeRateCodeServlet extends HttpServlet{
    private final ExchangeRatesServlet exchangeRatesServlet = new ExchangeRatesServlet();
    private final ExchangeRatesService exchangeRatesService = new ExchangeRatesService();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String CodeExchangeRate = req.getPathInfo().substring(1);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        if (StringUtil.isBlank(CodeExchangeRate) || !StringUtil.isValid(CodeExchangeRate)) {
            ResponseUtils.sendError(resp, mapper, 400, "error: invalid value Exchange Rates");
            return;
        }
        String baseCurrencyCode = createdBaseCurrency(CodeExchangeRate);
        String targetCurrencyCode = getTargetCurrency(CodeExchangeRate);
        ExchangeRates exchangeRates;
        try {
            exchangeRates = exchangeRatesService.getExchangeRatesByCode(baseCurrencyCode, targetCurrencyCode);
        } catch (ExchangeRatesNotFoundExсeption e) {
            ResponseUtils.sendError(resp, mapper, 404, "error: this ExchangeRate does not exist in the database");
            return;
        }
        mapper.writeValue(resp.getWriter(), exchangeRates);
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String CodeExchangeRate = req.getPathInfo().substring(1);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        Map<String,String> params = parseFormBody(req);
        String rateString = params.get("rate");

        if (StringUtil.isBlank(CodeExchangeRate) || !StringUtil.isValid(CodeExchangeRate)) {
            ResponseUtils.sendError(resp, mapper, 400, "error: invalid value code Exchange Rates");
            return;
        }

        String baseCurrencyCode = createdBaseCurrency(CodeExchangeRate);
        String targetCurrencyCode = getTargetCurrency(CodeExchangeRate);

        if (StringUtil.isBlank(baseCurrencyCode, targetCurrencyCode, rateString) || exchangeRatesServlet.isCyrrenciesValidCode(baseCurrencyCode, targetCurrencyCode) || exchangeRatesServlet.isRateNegative(new BigDecimal(rateString))) {
            ResponseUtils.sendError(resp, mapper, 400, "error: invalid value code Exchange Rates");
            return;
        }
        ExchangeRates exchangeRates;
        try {
            exchangeRates = exchangeRatesService.getExchangeRatesByCode(baseCurrencyCode, targetCurrencyCode);
        } catch (ExchangeRatesNotFoundExсeption e) {
            ResponseUtils.sendError(resp, mapper, 404, "error: this ExchangeRate does not exist in the database");
            return;
        }
        ExchangeRates exchangeRatesNew = exchangeRatesService.updateRate(exchangeRates, new BigDecimal(rateString));
        resp.setStatus(HttpServletResponse.SC_OK);
        mapper.writeValue(resp.getWriter(), exchangeRatesNew);
    }

    private Map<String, String> parseFormBody(HttpServletRequest req) throws IOException {
        Map<String, String> params = new HashMap<>();
        StringBuilder  sb = new StringBuilder();
        BufferedReader reader = req.getReader();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        String body = sb.toString();
        String[] keyValue = body.split("=");
        if (keyValue.length == 2) {
            params.put(keyValue[0],keyValue[1]);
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
