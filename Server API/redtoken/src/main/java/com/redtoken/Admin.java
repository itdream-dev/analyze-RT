package com.redtoken;

import com.hedera.hashgraph.sdk.*;
import com.hedera.hashgraph.sdk.proto.ConsensusUpdateTopic;

import io.github.cdimascio.dotenv.Dotenv;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeoutException;

// class responsible for admin, with the privilege of deploying personal contracts/NFTs, creating users, and minting NFTs for users.'

/* admin can:
- create Contracts
- create hedera Files for metadata
- create nfts on contracts
- mint nfts on contracts
- create user account
- log in

 Tobe:
-registration of admin

*/

public class Admin {
    private Account account;
    private HashMap<AccountId, String> clientList;
    private Topic topic;
    private ContractId contractId;
    private String name;
    private TokenId tokenId;
    private TokenId myToken;
    private Long serial;

    public Admin(Account account, Topic topic, String name) {
        this.account = account;
        this.topic = topic;
        this.name = name;
        clientList = new HashMap<AccountId, String>();
    }

    /**
     * Define admin from existing account, topic, contract and token collection.
     * CAREFUL: this constructor is only to be used when user is certain account is
     * responsible for creating contract,
     * that is responsible for creating nft collection
     * 
     * @param account    account to be used by admin.
     * @param topic      Topic created by server for communication between client
     *                   and server.
     * @param contractId preexisting contract, assuming correct type
     * @param tokenId    preexistng nft token id, assuming correct token type
     *                   created by contract.
     * @param name       internal name for object
     * 
     */
    public Admin(Account account, Topic topic, ContractId contractId, TokenId tokenId, String name) {
        this.account = account;
        this.topic = topic;
        this.name = name;
        clientList = new HashMap<AccountId, String>();
        this.contractId = contractId;
        this.tokenId = tokenId;
    }

    /**
     * create a certificate nft metadata json object, perform a nft mint for client,
     * and send message to topic
     * 
     * @param nftName  name of nftspecified in metadata field
     * @param clientId client receiving the nft, who will be registered to the nft.
     * @param username name registered in mainframe c
     * 
     */
    public Long mintNft(String nftName, AccountId clientId, String username, JSONObject metadata)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        FileId file = FileHandler.receiveMetadata("redtoken Nft", account, clientId,metadata);
        System.out.println("The file-id is " + file);
        Long nftserial = SmartContractHandler.mintToken(account, contractId, tokenId, file, clientId);
        // message structure: type + ip + tokenId + serial + data
        Message message = new Message(Message.Type.REGISTER, "111.111.111.111 ", tokenId, nftserial,
                new String(clientId.toString() + "/@/" + username));
        topic.sendMessage(account, message);

        return nftserial;
    }
    public Long mintNft(String nftName, AccountId clientId, String username)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        JSONObject metadataFake = new JSONObject();
        metadataFake.put("name", "super");
        FileId file = FileHandler.receiveMetadata("redtoken Nft", account, clientId,metadataFake);
        System.out.println("The file-id is " + file);
        Long nftserial = SmartContractHandler.mintToken(account, contractId, tokenId, file, clientId);
        // message structure: type + ip + tokenId + serial + data
        Message message = new Message(Message.Type.REGISTER, "111.111.111.111 ", tokenId, nftserial,
                new String(clientId.toString() + "/@/" + username));
        topic.sendMessage(account, message);

        return nftserial;
    }

    /**
     * Checks whether the admin's account has sufficient HBAR to complete
     * operations. If the balance is found to be insufficient, the
     * {@code refilBalance} function is automatically invoked to refill
     * the admin's account with the necessary HBAR.
     *
     * This function is critical for maintaining operational continuity and ensuring
     * that administrative tasks can be completed without interruption due to
     * insufficient funds.
     *
     * @return {@code true}
     *         {@code false}
     * 
     */
    public boolean verifyBalance() {
        if (!account.compareBalance()) {
            refillBalance();
        }
        return account.compareBalance();
    }

    public void setToken(String token, Long serial) {
        this.myToken = TokenId.fromString(token);
        this.serial = serial;
    }

    private void refillBalance() {
        Message message = new Message(Message.Type.REFILL, "111.111.111 ", myToken, serial, "not_used");
        Status receipt = topic.sendMessage(account, message).status;
    }

    // used to update contract variable
    public void newContract(ContractId contractId) {
        this.contractId = contractId;
    }

    /**
     * Sends a login message to the server using NFT credentials on behalf of the
     * admin. The function targets
     * the topic that the admin is currently subscribed to. The cost of sending the
     * message is borne by the admin.
     * This method utilizes the unique properties of the specified NFT (token ID and
     * serial number) to authenticate
     * or validate the admin's identity in the context of the given topic.
     *
     * @param tokenId The token ID of the NFT used for authentication.
     * @param serial  The serial number of the NFT used for authentication.
     * @return A Status
     * @throws TimeoutException
     * @throws PrecheckStatusException
     * @throws ReceiptStatusException
     */
    public Status SendLoginRequest(TokenId tokenId, Long serial)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        // message structure: type + ip + tokenId + serial + data
        Message message = new Message(Message.Type.LOG_IN, "111.111.111 ", tokenId, serial, "not_used");
        Status receipt = topic.sendMessage(account, message).status;
        return receipt;
    }

    public void addClient(AccountId accountId, String clientName) {
        if (clientList.containsKey(accountId)) {
            System.out.println("Client already exists with Account ID: " + accountId);
        } else {
            clientList.put(accountId, clientName);
            System.out.println("Client added successfully: " + clientName);
        }
    }

    public void removeClient(AccountId accountId) {
        if (clientList.containsKey(accountId)) {
            clientList.remove(accountId);
            System.out.println("Client removed successfully with Account ID: " + accountId);
        } else {
            System.out.println("No client found with Account ID: " + accountId);
        }
    }

    public void initContract(Path path)
            throws IOException, PrecheckStatusException, TimeoutException, ReceiptStatusException {
        Map.Entry<ContractId, TokenId> ids = SmartContractHandler.initContract(account, path);
        this.contractId = ids.getKey();
        this.tokenId = ids.getValue();
    }

    public Account getAccount() {
        return account;
    }

    public HashMap<AccountId, String> getClientList() {
        return clientList;
    }

    public Topic getTopic() {
        return topic;
    }

    public ContractId getContractId() {
        return contractId;
    }

    public String getName() {
        return name;
    }

    public TokenId getTokenId() {
        return tokenId;
    }

}
