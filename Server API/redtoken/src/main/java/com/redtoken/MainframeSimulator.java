package com.redtoken;

import com.hedera.hashgraph.sdk.AccountId;
import org.bouncycastle.pqc.crypto.crystals.dilithium.DilithiumSigner;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.chrono.ChronoZonedDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.HexFormat;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.bouncycastle.pqc.crypto.crystals.dilithium.*;
import org.json.JSONObject;

public class MainframeSimulator {

    private List<AccountId> users;
    private int allowed_NFTS;
    public MainframeSimulator()  {
        loadUserIds();
        loadAllowance();
        try {
            ProcessBuilder builder = new ProcessBuilder("node", "signServer.js");
            builder.directory(new File("Z:\\Program Files (x86)\\RedToken\\Project\\redtoken-APIs\\Server API\\redtoken\\node"));
            builder.inheritIO(); // optional, to see server logs in Java output
            Process process = builder.start();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutting down Node.js process...");
                process.destroy(); // sends SIGTERM
            }));
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
    public MainframeSimulator(int allocation) {
        this.users = new ArrayList<>();
        this.allowed_NFTS = allocation;
    }

    public boolean login(Message message, AccountId client, String key) {
        try {
            byte[] keydecoded = HexFormat.of().parseHex(key);


            byte[] msg = message.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            System.out.println("\n\n public key hex:" + key);
            System.out.println("\n\n message in hex:" + HexFormat.of().formatHex(msg));
            System.out.println("\n\n Signed message hash:" + message.getHash());


            JSONObject signBody = new JSONObject();
            signBody.put("messageHex",HexFormat.of().formatHex(msg) );
            signBody.put("publicKeyHex", key);
            signBody.put("signatureHex", message.getHash());
            boolean datacheck = callJSdilcheck(signBody.toString());

            System.out.println("datacheck = "+ datacheck);
            boolean timecheck = checktimestamp(message.getTimestamp());
            System.out.println("timecheck= " + timecheck);

            if ( timecheck && datacheck) {
                System.out.println("user time and signature verified");
                return true;

            } else {
                System.out.println(" login failed");
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    private static boolean callJSdilcheck(String jsonPayload){
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:3000/verify"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JSONObject responseJS = new JSONObject(response.body());
            System.out.println(responseJS);
            Boolean valid = responseJS.getBoolean("valid");
            return valid;
        } catch (Exception e) {
            return false;
        }
    }
    //compare timestamp with current time and defined tolerance
    private boolean checktimestamp(String timestamp) {
        ZonedDateTime timeNow = ZonedDateTime.now(ZoneId.of("CET"));
        ZonedDateTime timeReceived = ZonedDateTime.parse(timestamp);
        Duration deltaT = Duration.between(timeNow, timeReceived);
        if (deltaT.compareTo(Duration.ofMinutes(1)) <= 0) {
            return true;
        }
        System.out.println("time lag >1 min, rejecting login ");
        return false;
    }
    public void register(AccountId client) {
        users.add(client);
        updateFile(client);
        System.out.println("Now you are registered on mainframe");
    }
    public static void updateFile(AccountId client) {
        try (FileWriter writer = new FileWriter("Userlist.txt", true)) {
            writer.append(client.toString()).append(System.lineSeparator()); // Adds newline after each user
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadUserIds() {
        List<AccountId> result = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(Paths.get("Userlist.txt"));
            for (String line : lines) {
                if (!line.isBlank()) {
                    try {
                        result.add(AccountId.fromString(line.trim()));
                    } catch (Exception e) {
                        System.err.println("Skipping invalid entry: " + line);
                        e.printStackTrace();
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.users = result;
    }
    private void loadAllowance() {
        try {
            String content = Files.readString(Paths.get("Allowance_NFTs.txt")).trim();
            this.allowed_NFTS = Integer.parseInt(content);
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();

        }
    }

    private void updateamount() {

        try (FileWriter writer = new FileWriter("Allowance_NFTs.txt")) {
            writer.write(String.valueOf(allowed_NFTS));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public boolean allowmint() {
        if (allowed_NFTS > 0) {
            allowed_NFTS--;
            updateamount();
            return true;
        }
        else {
            System.out.println(" No more Allowance");
            return false;
        }
    }
}
