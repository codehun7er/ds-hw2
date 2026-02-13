package com.codehun7er.cli.commands;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CommandParser {
    public ParsedCommand parseLine(String inputLine) {
        if (inputLine == null || inputLine.isBlank()) {
            return ParsedCommand.empty();
        }
        List<String> tokens = tokenize(inputLine);
        if (tokens.isEmpty()) {
            return ParsedCommand.empty();
        }
        String commandName = tokens.get(0);
        List<String> positionalArguments = new ArrayList<>();
        Map<String, String> optionValueByName = new LinkedHashMap<>();

        int index = 1;
        while (index < tokens.size()) {
            String token = tokens.get(index);
            if (token.startsWith("--")) {
                String optionName = token.substring(2);
                String optionValue = "true";
                if (index + 1 < tokens.size() && !tokens.get(index + 1).startsWith("--")) {
                    optionValue = tokens.get(index + 1);
                    index += 1;
                }
                optionValueByName.put(optionName, optionValue);
            } else {
                positionalArguments.add(token);
            }
            index += 1;
        }
        return new ParsedCommand(commandName, positionalArguments, optionValueByName);
    }

    private List<String> tokenize(String inputLine) {
        List<String> tokens = new ArrayList<>();
        StringBuilder currentTokenBuilder = new StringBuilder();
        boolean insideQuotes = false;

        for (int index = 0; index < inputLine.length(); index++) {
            char currentCharacter = inputLine.charAt(index);
            if (currentCharacter == '"') {
                insideQuotes = !insideQuotes;
                continue;
            }
            if (Character.isWhitespace(currentCharacter) && !insideQuotes) {
                if (!currentTokenBuilder.isEmpty()) {
                    tokens.add(currentTokenBuilder.toString());
                    currentTokenBuilder.setLength(0);
                }
                continue;
            }
            currentTokenBuilder.append(currentCharacter);
        }
        if (!currentTokenBuilder.isEmpty()) {
            tokens.add(currentTokenBuilder.toString());
        }
        return tokens;
    }
}
