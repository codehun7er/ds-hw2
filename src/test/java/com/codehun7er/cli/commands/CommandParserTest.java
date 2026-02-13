package com.codehun7er.cli.commands;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CommandParserTest {
    private final CommandParser commandParser = new CommandParser();

    @Test
    void shouldParsePutCommandWithOptionsAndQuotedValue() {
        ParsedCommand parsedCommand = commandParser.parseLine("put key \"value with spaces\" --target node-b --client client-1");

        assertThat(parsedCommand.getCommandName()).isEqualTo("put");
        assertThat(parsedCommand.getPositionalArguments()).containsExactly("key", "value with spaces");
        assertThat(parsedCommand.getOptionValueByName().get("target")).isEqualTo("node-b");
        assertThat(parsedCommand.getOptionValueByName().get("client")).isEqualTo("client-1");
    }
}
