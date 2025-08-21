package com.redtoken;

import com.hedera.hashgraph.sdk.*;

import io.github.cdimascio.dotenv.Dotenv;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeoutException;

public class Topic {
    private TopicId topicId;
    private PrivateKey key;
    public final LinkedBlockingQueue<TopicMessage> msgBuffer;

    public Topic(Account account) throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        msgBuffer = new LinkedBlockingQueue<>();
        key = PrivateKey.generateED25519();
        TransactionResponse txResponse = new TopicCreateTransaction()
                .setSubmitKey(key.getPublicKey())
                .execute(account.getClient());

        TransactionReceipt receipt = txResponse.getReceipt(account.getClient());
        // Get the topic ID
        this.topicId = receipt.topicId;

    }

    public Topic(TopicId topicId, PrivateKey key) {
        this.topicId = topicId;
        this.key = key;
        msgBuffer = new LinkedBlockingQueue<>();
    }

    public TopicId getTopicId() {
        return this.topicId;
    }
    public PrivateKey getTopicKey() {return this.key;}
    public void listen(Account account) {
        new TopicMessageQuery()
                .setTopicId(topicId)
                .subscribe(account.getClient(), resp -> {
                    msgBuffer.add(resp);
                    // String messageAsString = new String(resp.contents, StandardCharsets.UTF_8);
                    // System.out.println(resp.consensusTimestamp + " received topic message: " +
                    // messageAsString);

                });
    }

    public TransactionReceipt sendMessage(Account account, String message)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        // System.out.println(" sending topic message: " + message + "\n");
        TopicMessageSubmitTransaction transaction = new TopicMessageSubmitTransaction()
                .setTopicId(topicId)
                .setMessage(message)
                .freezeWith(account.getClient())
                .sign(key);
        TransactionResponse submitMessage = transaction.execute(account.getClient());

        TransactionReceipt receipt = submitMessage.getReceipt(account.getClient());

        return receipt;
    }

    public TransactionReceipt sendMessage(Account account, Message message) {
        // System.out.println(" sending topic message: " + message.toString() + "\n");
        TopicMessageSubmitTransaction transaction = new TopicMessageSubmitTransaction()
                .setTopicId(topicId)
                .setMessage(message.toString())
                .freezeWith(account.getClient())
                .sign(key);
        TransactionResponse submitMessage;
        try {
            submitMessage = transaction.execute(account.getClient());
            TransactionReceipt receipt = submitMessage.getReceipt(account.getClient());

            return receipt;
        } catch (TimeoutException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return null;
        } catch (PrecheckStatusException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return null;
        } catch (ReceiptStatusException e) {
            // TODO Auto-generated catch block

            e.printStackTrace();
            return null;
        }

    }

}