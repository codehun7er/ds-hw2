package com.codehun7er.common.net;

import com.codehun7er.common.json.ObjectMapperFactory;
import com.codehun7er.common.protocol.Envelope;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class JsonLineConnection {
    private final Socket socket;
    private final BufferedReader bufferedReader;
    private final BufferedWriter bufferedWriter;
    private final ObjectMapper objectMapper;

    public JsonLineConnection(Socket socket) throws IOException {
        this.socket = socket;
        this.bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        this.objectMapper = ObjectMapperFactory.getObjectMapper();
    }

    public Envelope readEnvelope() throws IOException {
        String line = bufferedReader.readLine();
        if (line == null || line.isBlank()) {
            return null;
        }
        return objectMapper.readValue(line, Envelope.class);
    }

    public void writeEnvelope(Envelope envelope) throws IOException {
        String serializedLine = objectMapper.writeValueAsString(envelope);
        bufferedWriter.write(serializedLine);
        bufferedWriter.write('\n');
        bufferedWriter.flush();
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException ignoredException) {
        }
    }
}
