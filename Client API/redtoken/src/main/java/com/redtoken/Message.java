package com.redtoken;

import java.util.HashMap;
import com.hedera.hashgraph.sdk.*;
import io.github.cdimascio.dotenv.Dotenv;
import java.util.List;
import java.util.Collections;
import java.util.concurrent.TimeoutException;
//import kong.unirest.HttpResponse;
//import kong.unirest.Unirest;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Message {
    private AccountId sender;
    private Type type;
    private String ip;
    private TokenId tokenid;
    private Long serial;
    private String data;

    public enum Type {
        REGISTER,
        LOG_IN,
        REFILL,
        OTHER
    }

    public Message(Type type, String ip, TokenId tokenId, Long serial, String data) {
        this.type = type;
        this.ip = ip;
        this.tokenid = tokenId;
        this.serial = serial;
        this.data = data;
    }

    public Message(TopicId topic, TopicMessage topicmsg) throws IOException, InterruptedException, URISyntaxException {
        // url needs to point at a relevant mirror node:
        String url = "https://testnet.mirrornode.hedera.com/api/v1/topics/" + topic.toString() + "/messages/"
                + topicmsg.sequenceNumber;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(url))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // System.out.println(response.body());

        JSONObject jsonResponse = new JSONObject(response.body());
        String payerAccountId = jsonResponse.getString("payer_account_id");
        sender = AccountId.fromString(payerAccountId);

        String rawMessage = new String(topicmsg.contents);

        String[] dividedString = rawMessage.split("\\s+");
        // consider case/switch
        if (dividedString[0].equals("REGISTER")) {
            this.type = Type.REGISTER;
        } else if (dividedString[0].equals("LOG_IN")) {
            this.type = Type.LOG_IN;
        } else if (dividedString[0].equals("REFILL")) {
            this.type = Type.REFILL;
        } else {
            this.type = Type.OTHER;
        }
        this.ip = dividedString[1];
        this.tokenid = TokenId.fromString(dividedString[2]);
        this.serial = Long.parseLong(dividedString[3]);
        this.data = dividedString[4];

    }

    // used when creating message string for sending: does NOT print sender or
    // topicmessage json body.
    public String toString() {
        // message structure: type + ip + tokenId + serial + data
        return new String(type.toString() + " " + ip + " " + tokenid.toString() + " " + serial.toString() + " " + data);

    }

    public AccountId getSender() {
        return sender;
    }

    public Type getType() {
        return type;
    }

    public TokenId getTokenId() {
        return tokenid;
    }

    public Long getSerial() {
        return serial;
    }

    public String getIp() {
        return ip;
    }

    public String getData() {
        return data;
    }

}
