package com.codehun7er.cli.commands;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ParsedCommand {
    private final String commandName;
    private final List<String> positionalArguments;
    private final Map<String, String> optionValueByName;

    public ParsedCommand(String commandName, List<String> positionalArguments, Map<String, String> optionValueByName) {
        this.commandName = commandName;
        this.positionalArguments = positionalArguments;
        this.optionValueByName = optionValueByName;
    }

    public static ParsedCommand empty() {
        return new ParsedCommand("", Collections.emptyList(), Collections.emptyMap());
    }

    public boolean isEmpty() {
        return commandName == null || commandName.isBlank();
    }

    public String getCommandName() {
        return commandName;
    }

    public List<String> getPositionalArguments() {
        return positionalArguments;
    }

    public Map<String, String> getOptionValueByName() {
        return optionValueByName;
    }
}
