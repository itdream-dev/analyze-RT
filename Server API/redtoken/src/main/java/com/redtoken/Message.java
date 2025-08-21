package com.redtoken;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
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



/*
Parses messages into class object, and handles fetching sender id from mirror node.

 */
public class Message {
    private AccountId sender;
    private Type type;
    private String nonce;
    private TokenId tokenid;
    private Long serial;
    private String data;

    private String hash;

    private String uuid;

    private String timestamp;

    private Status responseState;
    public enum Type {
        REGISTER,
        LOG_IN,
        REFILL,
        MINT,

        CHANGE_TOPIC,

        RESPONSE,
        OTHER
    }

    public Message(Type type, String nonce, TokenId tokenId, Long serial, String data) {
        this.type = type;
        this.nonce = nonce;
        this.tokenid = tokenId;
        this.serial = serial;
        this.data = data;
    }

    // used for changetopic
    public Message (Type type, String data) {
        this.type = type;
        this.data = data;
    }

    public Message(TopicId topic, TopicMessage topicmsg) throws IOException, InterruptedException, URISyntaxException {


        String rawMessage = new String(topicmsg.contents);
        System.out.println("message: " + rawMessage);
        String[] dividedString = rawMessage.split("#");
        // consider case/switch


        if (dividedString[0].equals("RESPONSE")) {
            this.type = Type.RESPONSE;
            return;
        } else if (dividedString[0].equals("REGISTER")) {
            this.type = Type.REGISTER;
            this.nonce = dividedString[1];
            this.tokenid = TokenId.fromString(dividedString[2]);
            this.serial = Long.parseLong(dividedString[3]);
            this.timestamp = dividedString[4];
            this.uuid = dividedString[5];
            this.hash = dividedString[7];
            this.data = dividedString[6];
        } else if (dividedString[0].equals("MINT")){
            this.type = Type.MINT;
            this.nonce = dividedString[1];
            this.tokenid = TokenId.fromString(dividedString[2]);
            this.serial = Long.parseLong(dividedString[3]);
            this.timestamp = dividedString[4];
            this.uuid = dividedString[5];
            this.hash = dividedString[7];
            this.data = dividedString[6];

        } else if (dividedString[0].equals("LOG_IN")) {
            this.type = Type.LOG_IN;
            this.nonce = dividedString[1];
            this.tokenid = TokenId.fromString(dividedString[2]);
            this.serial = Long.parseLong(dividedString[3]);
            this.timestamp = dividedString[4];
            this.uuid = dividedString[5];
            this.hash = dividedString[6];

        } else if (dividedString[0].equals("REFILL")) {
            this.type = Type.REFILL;
            this.nonce = dividedString[1];
            this.tokenid = TokenId.fromString(dividedString[2]);
            this.serial = Long.parseLong(dividedString[3]);
            this.timestamp = dividedString[4];
            this.uuid = dividedString[5];
            this.hash = dividedString[6];
        } else {
            this.type = Type.OTHER;
            return;

        }
        /*
        // url needs to point at a relevant mirror node:
        String url = "https://testnet.mirrornode.hedera.com/api/v1/topics/" + topic.toString() + "/messages/"
                + topicmsg.sequenceNumber;
        System.out.println("url = " + url);
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(url))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // System.out.println(response.body());


         */
        String response;
        try {
            response = getTopicMessage(topic.toString(), topicmsg.sequenceNumber);
            JSONObject jsonResponse = new JSONObject(response);
            //System.out.println("topic sequence= " + topicmsg.sequenceNumber + "\n Json Response: " + jsonResponse);
            String payerAccountId = jsonResponse.getString("payer_account_id");
            this.sender = AccountId.fromString(payerAccountId);
        } catch (Exception e) {
            e.printStackTrace();

        }



    }

    // used when creating message string for sending: does NOT print sender or
    // topicmessage json body.
    public String toString() {
        // message structure: type + nonce + tokenId + serial + data
        if (this.type == Type.LOG_IN || this.type == Type.REFILL) {
            return new String(this.type.toString() + "#" + nonce + "#" + tokenid.toString() + "#" + serial.toString() + "#" + timestamp + "#" + uuid);
        } else  if (this.type == Type.RESPONSE) {
            return new String(this.type.toString());
        } else {
            return new String(type.toString() + "#" + nonce + "#" + tokenid.toString() + "#" + serial.toString() + "#" + timestamp + "#" + uuid + "#" + data);

        }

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

    public String getnonce() {
        return nonce;
    }

    public String getData() {
        return data;
    }
    public String getTimestamp() {
        return timestamp;
    }
    public String getHash() {
        return hash;
    }

    public static String getTopicMessage(String topicId, long sequenceNumber) throws Exception {
        String urlString = String.format(
                "https://testnet.mirrornode.hedera.com/api/v1/topics/%s/messages/%d",
                topicId, sequenceNumber
        );
        URL url = new URL(urlString);
        int tries = 3;
        while (tries >= 1) {
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                System.out.println("Failed : HTTP error code : " + responseCode);
                System.out.println("Tries left: " + tries);
                tries--;

            } else {

                BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
                StringBuilder response = new StringBuilder();
                String output;
                while ((output = br.readLine()) != null) {
                    response.append(output);
                }
                conn.disconnect();
                return response.toString();
            }
        }
        throw new Exception("\"Failed : HTTP error code : \" + responseCode");
    }
}