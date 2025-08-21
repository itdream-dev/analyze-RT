package com.redtoken;

import java.util.*;

import com.hedera.hashgraph.sdk.*;
import io.github.cdimascio.dotenv.Dotenv;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/*
### Server.java ###
 - server class creates top level threads for handling of receiving and submitting of messages, and tracking of active memberships
 - server class does not handle client keys, but controls the RedToken server account. 



*/
public class Server extends Thread {
    private Topic topic;
    private Account account;
    private List<ContractId> contracts;
    private ConcurrentHashMap<AccountId, String> admins;
    // private ConcurrentHashMap<AccountId, String> users;
    public MainframeSimulator mainframe;

    public Server(Account acc, Topic top) {
        topic = top;
        account = acc;
        mainframe = new MainframeSimulator();
        contracts = new ArrayList<>();
    }

    public Server(Account acc) {
        account = acc;
        mainframe = new MainframeSimulator();
        contracts = new ArrayList<>();

    }

    public Topic createTopic() throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        this.topic = new Topic(account);
        return topic;
    }

    public Account getAccount() {
        return this.account;
    }

    public void run() {
        topic.listen(account);

        System.out.println("running");

        while (true) {
            TopicMessage msg;
            try {
                msg = topic.msgBuffer.take();
                System.out.println("Message Received, Spawning Handler" + "\n");
                Thread handler = new MessageHandler(topic, msg, this);
                handler.run();
            } catch (InterruptedException e) {

                e.printStackTrace();
            }

        }

    }

    public Topic getTopic() {
        return topic;
    }

    public List<ContractId> getContracts() {
        return contracts;
    }

    public boolean addContract(ContractId contract) {
        return this.contracts.add(contract);

    }
    public ConcurrentHashMap<AccountId, String> getAdmins() {
        return admins;
    }
    /*
     * public ConcurrentHashMap<AccountId, String> getUsers() {
     * return users;
     * }
     */
    public boolean sendToClient(AccountId client, Message.Type message, String data) {
        try {
            topic.sendMessage(account, message.toString() + " " + client.toString() + " " + data);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}