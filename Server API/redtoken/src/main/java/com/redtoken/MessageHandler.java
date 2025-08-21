package com.redtoken;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HexFormat;
import java.util.concurrent.TimeoutException;
import java.security.SecureRandom;
import com.hedera.hashgraph.sdk.*;
import com.hedera.hashgraph.sdk.proto.AccountID;
import org.json.JSONObject;

/*
### MessageHandler.java ###
- Messagehandler thread takes message from queue and reviews content, and performs further action
*/
public class MessageHandler extends Thread {
    private Topic topic;
    private TopicMessage msg;
    private Message message;
    private Server server;

    public MessageHandler(Topic topic, TopicMessage msg, Server server) {
        this.topic = topic;
        this.server = server;
        this.msg = msg;
    }

    public void run() {
        try {
            message = new Message(topic.getTopicId(), msg);
            if (message.getType() == Message.Type.RESPONSE || message.getType() == Message.Type.OTHER) {
                return;
            }
            if (!validateMessage()) {
                // error in message structure, do logic here..
            }
            // retrieve nft

            NFThandler nft = new NFThandler(server.getAccount(), message.getTokenId(), message.getSerial());

            String metadata = nft.getMetadata();
            byte[] file = FileHandler.getData(metadata, server.getAccount());
            System.out.println("\n\n metadata: " + new String(file, java.nio.charset.StandardCharsets.UTF_8));
            JSONObject metaJSON = new JSONObject(new String(file, java.nio.charset.StandardCharsets.UTF_8));
            //System.out.println("debug to see if it worked: " + metaJSON.toString());
            // consider switch/case
            String nftkey_dil = metaJSON.getString("dilithiumPublicKey");
            //String nftkey_kyber = metaJSON.getString("Kyber_Key");
            // login process
            if (message.getType().equals(Message.Type.LOG_IN) && controlOwnership(nft.getOwnerId())) {

                if (server.mainframe.login(message, nft.getOwnerId(), nftkey_dil)) {
                    topic.sendMessage(server.getAccount(), "RESPONSE#" + nft.getOwnerId() + "#" + message.getnonce() + "#SUCCESS");
                } else {
                    topic.sendMessage(server.getAccount(), "RESPONSE#" + nft.getOwnerId() + "#" + message.getnonce() + "#FAILURE");
                }
                System.out.println("---login process stack complete ---" + "\n");
                System.out.println("User " + nft.getOwnerId() + " Logged in, whatever that means");
            }

            // register process
            if (message.getType().equals(Message.Type.REGISTER) && controlAuthority(message.getSender())) {
                if (server.mainframe.login(message, nft.getOwnerId(), nftkey_dil) && server.mainframe.allowmint()) {
                    //create account, mint nft to acc, then return accID to client
                    String[] dataSplit = message.getData().split("@");
                    PublicKey newAccKey = PublicKey.fromBytes(HexFormat.of().parseHex(dataSplit[0]));
                    JSONObject newMetadata = new JSONObject(dataSplit[1]);
                    AccountId newAcc = server.getAccount().createAccount(10, newAccKey);
                    FileId newMetadatafile = FileHandler.receiveMetadata("redtoken Nft", server.getAccount(), newAcc, newMetadata);
                    SmartContractHandler.mintToken(server.getAccount(), server.getContracts().get(0), nft.getNftId().tokenId, newMetadatafile, newAcc);
                    topic.sendMessage(server.getAccount(), "RESPONSE#" + nft.getOwnerId() + "#" + message.getnonce() + "#SUCCESS#" + newAcc);
                    registerToMainFrame(newAcc);
                } else {
                    topic.sendMessage(server.getAccount(), "RESPONSE#" + nft.getOwnerId() + "#" + message.getnonce() + "#FAILURE");
                }


            }
            if (message.getType().equals(Message.Type.MINT) && controlAuthority(nft.getOwnerId()) && server.mainframe.allowmint()) {
                if (server.mainframe.login(message, nft.getOwnerId(), nftkey_dil)) {
                    JSONObject metadataJson = new JSONObject(message.getData());
                    FileId metadatafile = FileHandler.receiveMetadata("redtoken Nft", server.getAccount(), nft.getOwnerId(), metadataJson);
                    Long serial = SmartContractHandler.mintToken(server.getAccount(), server.getContracts().get(0), nft.getNftId().tokenId, metadatafile, nft.getOwnerId());
                    System.out.println("metadatafile: " + metadatafile.toString() + " \n token minted: ID = " + nft.getNftId() + "serial = " + serial);
                    topic.sendMessage(server.getAccount(), "RESPONSE#" + nft.getOwnerId() + "#" + message.getnonce() + "#SUCCESS#");
                } else {
                    topic.sendMessage(server.getAccount(), "RESPONSE#" + nft.getOwnerId() + "#" + message.getnonce() + "#FAILURE");
                }
            }
            if (message.getType().equals(Message.Type.REFILL) && controlOwnership(nft.getOwnerId())) {
                if (server.mainframe.login(message, nft.getOwnerId(), nftkey_dil)) {
                    TransactionResponse sendHbar = new TransferTransaction()
                            .addHbarTransfer(server.getAccount().getAccId(), Hbar.from(-1)) // Sending account
                            .addHbarTransfer(nft.getOwnerId(), Hbar.from(1)) // Receiving account
                            .execute(server.getAccount().getClient());
                    topic.sendMessage(server.getAccount(), "RESPONSE#" + nft.getOwnerId() + "#" + message.getnonce() + "#SUCCESS");
                } else {
                    topic.sendMessage(server.getAccount(), "RESPONSE#" + nft.getOwnerId() + "#" + message.getnonce() + "#FAILURE");
                }
            }

        } catch (TimeoutException | PrecheckStatusException e) {
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (URISyntaxException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (Exception e) {
            //
            e.printStackTrace();
        }
    }


    private boolean controlAuthority(AccountId accountId) {
        return true;
    }

    private boolean controlOwnership(AccountId accountId) {
        if (message.getSender().equals(accountId)) {
            return true;
        }

        System.out.println("initial authentication failure, no matching ownership " + "\n");
        System.out.println("nft owner: " + accountId + " | message sender: " + message.getSender());
        return false;
    }

    // Not sure how it works with the mainframe, so we use the simulator for now,
    // for basic tests.

    private void registerToMainFrame(AccountId client) {
        server.mainframe.register(client);
        // System.out.println(new String(metadata) + "\n");
    }

    // check message for correct usable data.
    private boolean validateMessage() {
        if (message.getType().equals(Message.Type.OTHER)) {
            System.out.println("incorrect type in message" + "\n");
            return false;
        }
        return true;
    }

}