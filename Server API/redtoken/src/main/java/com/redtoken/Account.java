
package com.redtoken;

import com.hedera.hashgraph.sdk.*;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.Collections;
import java.util.concurrent.TimeoutException;

// class containing Hedera account, with variables and methods for transactions.

public class Account {

    public enum NetworkType {
        TESTNET,
        MAINNET
    }

    private NetworkType network;

    private PublicKey pubKey;

    private AccountId accId;

    private PrivateKey privKey;

    private Client client;

    private final Hbar minimalAmount = new Hbar(10);

    // additional variables
    private AccountBalance balance;

    /**
     * Initializes an account configuration using specified parameters from an
     * environment (.env) file.
     * This method allows for the dynamic selection of account properties based on
     * predefined environmental variables.
     *
     * @param id  The identifier for the account as specified in the .env file. This
     *            should match the exact key name used for the account ID.
     * @param key The private key associated with the account, referenced by its
     *            exact key name in the .env file.
     * @param net The network type on which the account operates. Valid values are
     *            defined by the NetworkType enum, which includes MAINNET and
     *            TESTNET.
     */
    public Account(String id, String key, NetworkType net) {
        accId = AccountId.fromString(Dotenv.load().get(id));
        privKey = PrivateKey.fromString(Dotenv.load().get(key));
        if (net == NetworkType.MAINNET) {
            client = Client.forMainnet();
        }
        if (net == NetworkType.TESTNET) {
            client = Client.forTestnet();
        }
        client = Client.forTestnet();
        network = net;
        client.setOperator(accId, privKey);
        client.setDefaultMaxTransactionFee(new Hbar(100));
        client.setDefaultMaxQueryPayment(new Hbar(50));

    }

    /**
     * Initializes an account directly using runtime-provided keys, without relying
     * on an environment (.env) file.
     * This method configures an account with explicit in-code parameters tailored
     * for immediate deployment on the Hedera network.
     *
     * @param id  The Hedera network account ID, expected to be of the AccountId
     *            type.
     * @param key The private key associated with the Hedera account, expected to be
     *            of the PrivateKey type.
     * @param net The type of network on which the account will operate. Use the
     *            appropriate NetworkType enum value (e.g., MAINNET or TESTNET).
     */
    public Account(AccountId id, PrivateKey key, NetworkType net) {
        if (net == NetworkType.MAINNET) {
            client = Client.forMainnet();
        }
        if (net == NetworkType.TESTNET) {
            client = Client.forTestnet();
        }
        network = net;
        accId = id;
        privKey = key;
        client.setOperator(id, key);
        client.setDefaultMaxTransactionFee(new Hbar(100));
        client.setDefaultMaxQueryPayment(new Hbar(50));
    }

    /**
     * Returns account balance as a query result. This includes NFTs and hbar
     * 
     * @param account
     * @return AccountBalance object which can be use to see the account balance
     * @throws TimeoutException
     * @throws PrecheckStatusException
     */

    public AccountBalance returnBalance(Account account) {
        AccountBalance accountBalance;
        try {
            accountBalance = new AccountBalanceQuery()
                    .setAccountId(account.accId)
                    .execute(client);
            this.balance = accountBalance;
            return accountBalance;
        } catch (TimeoutException e) {
            return returnBalance(this);
        } catch (PrecheckStatusException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Create account from previous account. The previous account is the one whom
     * pays for the new one. The new account will have 1 Hbar as balance. The newly
     * created account doesn't need to
     * associated to a token to be used.
     * 
     * @return It returns a new Account with traceable accound id and all
     */
    public Account createAccount() {
        PrivateKey pKey = PrivateKey.generateED25519();
        PublicKey pubKey = pKey.getPublicKey();

        TransactionResponse newAccount;
        int timeout = 1000;
        while (true) {
            try {
                newAccount = new AccountCreateTransaction()
                        .setKey(pubKey)
                        .setMaxAutomaticTokenAssociations(10)
                        .setInitialBalance(Hbar.from(1))
                        .execute(this.client);
                AccountId newAccountId = newAccount.getReceipt(client).accountId;

                // Log the account ID
                System.out.println("New account ID is: " + newAccountId);

                return new Account(newAccountId, pKey, network);
            } catch (TimeoutException e) {
                try {
                    e.getMessage();
                    Thread.sleep(timeout);
                    timeout = timeout + timeout;
                } catch (InterruptedException ex) {
                    ex.getMessage();
                }
            } catch (PrecheckStatusException e) {

                e.printStackTrace();
                e.getMessage();
                return null;
            } catch (ReceiptStatusException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                e.getMessage();
                return null;
            }
        }
        // Get the new account ID

    }

    /**
     * Creates a new account with a specified initial balance in HBAR. This function
     * behaves similarly
     * to the {@code createAccount()} method, but additionally allows specifying the
     * amount of HBAR to
     * be transferred to the new account from the account invoking this method. The
     * transfer of HBAR
     * occurs during account creation.
     *
     * @param num The amount of HBAR to set as the initial balance for the new
     *            account.
     * @return An Account object
     */
    public Account createAccount(int balance) {
        PrivateKey pKey = PrivateKey.generateED25519();
        PublicKey pubKey = pKey.getPublicKey();

        TransactionResponse newAccount;
        int timeout = 1000;
        while (true) {
            try {
                newAccount = new AccountCreateTransaction()
                        .setKey(pubKey)
                        .setMaxAutomaticTokenAssociations(10)
                        .setInitialBalance(Hbar.from(balance))
                        .execute(this.client);
                AccountId newAccountId = newAccount.getReceipt(client).accountId;

                // Log the account ID
                System.out.println("New account ID is: " + newAccountId);

                return new Account(newAccountId, pKey, network);
            } catch (TimeoutException e) {
                try {
                    e.getMessage();
                    Thread.sleep(timeout);
                    timeout = timeout + timeout;
                } catch (InterruptedException ex) {
                    ex.getMessage();
                }
            } catch (PrecheckStatusException e) {

                e.printStackTrace();
                e.getMessage();
                return null;
            } catch (ReceiptStatusException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                e.getMessage();
                return null;
            }
        }
        // Get the new account ID

    }

    public AccountId createAccount(int hbar, PublicKey pubKey) {
        TransactionResponse newAccount;
        int timeout = 1000;
        while (true) {
            try {
                newAccount = new AccountCreateTransaction()
                        .setKey(pubKey)
                        .setMaxAutomaticTokenAssociations(10)
                        .setInitialBalance(Hbar.from(hbar))
                        .execute(this.client);
                AccountId newAccountId = newAccount.getReceipt(client).accountId;

                // Log the account ID
                System.out.println("New account ID is: " + newAccountId);

                return newAccountId;
            } catch (TimeoutException e) {
                try {
                    e.getMessage();
                    Thread.sleep(timeout);
                    timeout = timeout + timeout;
                } catch (InterruptedException ex) {
                    ex.getMessage();
                }
            } catch (PrecheckStatusException e) {

                e.printStackTrace();
                e.getMessage();
                return null;
            } catch (ReceiptStatusException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
                e.getMessage();
                return null;
            }
        }
        // Get the new account ID

    }

    /**
     * Checks whether the account has sufficient HBARs to complete the transaction.
     * If the account balance is insufficient, this function delegates the handling
     * to another specified function.
     *
     * @return boolean indicating whether the account has sufficient funds (true) or
     *         not (false). If false,
     */
    public boolean compareBalance() {
        AccountBalance theBalance = this.returnBalance(this);
        if (theBalance.hbars.compareTo(minimalAmount) >= 0) {
            return true;
        }

        return false;

    }

    /**
     * This function associates an account with a token, which is necessary for the
     * account to receive the NFT.
     * 
     * @param token The is should be token id of the token which we want the account
     *              to be associated with
     * @throws TimeoutException
     * @throws PrecheckStatusException
     * @throws ReceiptStatusException
     */

    public void associateNFT(TokenId token) throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        TokenAssociateTransaction associateReceiverTx = new TokenAssociateTransaction()
                .setAccountId(accId)
                .setTokenIds(Collections.singletonList(token))
                .freezeWith(client)
                .sign(privKey);

        TransactionResponse associateNFT = associateReceiverTx.execute(client);

        // Get the transaction receipt
        TransactionReceipt associateReceipt = associateNFT.getReceipt(client);

        // Confirm the transaction was successful
        System.out.println("\nNFT association with receiver account: " + associateReceipt.status);

    }

    /**
     * Transfers an NFT from the caller's account to a specified receiver account.
     * This function
     * requires the NFT to be already associated with the sender's account before
     * the transfer can occur.
     * The association ensures that the sender has rights to transfer the NFT.
     *
     * @param tokenId  The unique identifier of the NFT token to be transferred.
     * @param serial   The serial number of the specific NFT instance to transfer.
     * @param receiver The account ID of the recipient who will receive the NFT.
     * @throws TimeoutException
     * @throws PrecheckStatusException
     * @throws ReceiptStatusException
     */
    public void transferNFT(TokenId tokenId, Long serial, AccountId receiver)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException {

        TransferTransaction tokenTransferTx = new TransferTransaction()
                .addNftTransfer(new NftId(tokenId, serial), accId, receiver)
                .freezeWith(client)
                .sign(privKey);

        TransactionResponse tokenTransferSubmit = tokenTransferTx.execute(client);
        TransactionReceipt tokenTransferRx = tokenTransferSubmit.getReceipt(client);

        System.out.println("\nAttempted transfer of nft " + tokenId + serial + " from: " + accId + " to:  " + receiver
                + " result: " + tokenTransferRx.status);

    }

    /**
     * Retrieves and prints the tokens from a specified collection associated with
     * the caller's account.
     * This function operates similarly to {@code returnbalance}, but instead of
     * returning a balance,
     * it lists tokens that belong to a specific token collection. The output is
     * formatted for display.
     *
     * @param token It should be a TokenId object
     * @return An AccountBalance while printing the
     * @throws PrecheckStatusException
     * @throws TimeoutException
     */
    public AccountBalance getTokenBalance(TokenId token) throws PrecheckStatusException, TimeoutException {
        AccountBalance balanceCheck = new AccountBalanceQuery().setAccountId(accId)
                .execute(client);
        System.out.println("The Balance is : " + balanceCheck.tokens.getOrDefault(token, 0L) + "\n");
        return balanceCheck;
    }

    // The fallowing functions are just get and set functions

    public PublicKey getPubKey() {
        return pubKey;
    }

    public void setPubKey(PublicKey pubKey) {
        this.pubKey = pubKey;
    }

    public AccountId getAccId() {
        return accId;
    }

    public void setAccId(AccountId accId) {
        this.accId = accId;
    }

    public PrivateKey getPrivKey() {
        return privKey;
    }

    public void setPrivKey(PrivateKey privKey) {
        this.privKey = privKey;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

}
