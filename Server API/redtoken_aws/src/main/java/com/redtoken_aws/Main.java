package com.redtoken_aws;

import com.redtoken.*;
import com.redtoken.Account.NetworkType;
import com.hedera.hashgraph.sdk.*;

import java.util.concurrent.TimeoutException;
import com.hedera.hashgraph.sdk.*;
import com.redtoken.Account.NetworkType;

public class Main {
        public static void main(String[] args) {
                System.out.println("Hello world!");
                AccountId accId = AccountId.fromString("0.0.4494491");
                PrivateKey privateKey = PrivateKey.fromString(
                                "3030020100300706052b8104000a04220420e4f69e35f98012aeb42a0569ded22b920de55de68d17f822358801c42bee48db");
                Account accountServer = new Account(accId, privateKey, NetworkType.TESTNET);
                Topic topic = new Topic(TopicId.fromString("0.0.4634739"), PrivateKey.fromString(
                                "302e020100300506032b65700422042031a59ea0bf73b316c41d6379d82183d827c8535e98d2dba1e1584764438bd504"));
                Server server = new Server(accountServer, topic);
                server.start();
                System.out.println("server started" + "\n");
                while (true)
                        ;

        }
}