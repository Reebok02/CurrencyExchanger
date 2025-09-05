package com.reebok02.shopparent.javaeetest.utils;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Validator {

    public static Optional<Double> validatePATCHRate(String requestBody) {
        if (requestBody == null) {
            return Optional.empty();
        }
        Pattern pattern = Pattern.compile("rate=([+-]?\\d+(\\.\\d+)?)(?=\\D|$)");
        Matcher matcher = pattern.matcher(requestBody);
        if (matcher.find()) {
            String validRate = matcher.group(1);
            double rate = Double.parseDouble(validRate);
            return Optional.of(rate);
        }
        return Optional.empty();
    }
}
