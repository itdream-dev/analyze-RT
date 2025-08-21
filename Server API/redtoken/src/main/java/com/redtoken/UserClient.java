package com.redtoken;

import com.hedera.hashgraph.sdk.*;
import com.hedera.hashgraph.sdk.proto.ConsensusUpdateTopic;

import io.github.cdimascio.dotenv.Dotenv;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeoutException;

public class UserClient {
    private Account account;
    private Topic topic;
    private Long serial;
    private String name;
    private TokenId tokenId;

    public UserClient(Account account, Topic topic, String name) {
        this.account = account;
        this.topic = topic;
        this.name = name;
    }

    // check if we are running out of HBAR
    public boolean verifyBalance() {
        if (!account.compareBalance()) {
            refillBalance();

        }
        return account.compareBalance();
    }

    // send refill request to topic.
    private void refillBalance() {
        Message message = new Message(Message.Type.REFILL, "111.111.111 ", tokenId, serial, "not_used");
        Status receipt = topic.sendMessage(account, message).status;
    }

    public Status SendLoginRequest(TokenId tokenId, Long serial)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        // message structure: type + ip + tokenId + serial + data
        Message message = new Message(Message.Type.LOG_IN, "111.111.111 ", tokenId, serial, "not_used");
        Status receipt = topic.sendMessage(account, message).status;
        return receipt;
    }

    public void setToken(String token, Long serial) {
        this.tokenId = TokenId.fromString(token);
        this.serial = serial;
    }

}
