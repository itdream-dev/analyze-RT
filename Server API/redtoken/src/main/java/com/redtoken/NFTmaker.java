package com.redtoken;

import com.hedera.hashgraph.sdk.*;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.Collections;
import java.util.concurrent.TimeoutException;

public class NFTmaker {
    private TokenCreateTransaction tokenmaker;
    private TokenId token;
    private String name;
    private String symbol;
    private final PrivateKey supplykey;
    private final PrivateKey adminkey;
    private final AccountId ownerid;
    private String metadata;
    private int MAX_TRANSACTION_FEE;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public NFTmaker(AccountId owner, String name, String symbol, String data,
            int MAX_TRANSACTION_FEE) {
        this.name = name;
        this.symbol = symbol;
        this.supplykey = PrivateKey.generateED25519();
        this.adminkey = PrivateKey.generateED25519();
        this.metadata = data;
        this.ownerid = owner;
        this.MAX_TRANSACTION_FEE = MAX_TRANSACTION_FEE;
    }

    public void makeNFT(Client user, PrivateKey userKey)
            throws ReceiptStatusException, TimeoutException, PrecheckStatusException {
        if (user.getOperatorAccountId() != ownerid) {
            System.out.println("ERROR: incorrect account id");
            return;
        }

        tokenmaker = new TokenCreateTransaction()
                .setTokenName(name)
                .setTokenSymbol(symbol)
                .setTokenType(TokenType.NON_FUNGIBLE_UNIQUE)
                .setDecimals(0)
                .setInitialSupply(0)
                .setTreasuryAccountId(user.getOperatorAccountId())
                .setSupplyType(TokenSupplyType.FINITE)
                .setMaxSupply(Long.MAX_VALUE)
                .setSupplyKey(supplykey)
                .freezeWith(user);

        TokenCreateTransaction tokenSigned = tokenmaker.sign(userKey);

        // Submit the transaction to a Hedera network
        TransactionResponse tokenSubmit = tokenSigned.execute(user);

        // Get the transaction receipt
        TransactionReceipt tokenReceipt = tokenSubmit.getReceipt(user);

        token = tokenReceipt.tokenId;
        System.out.println("Make Result: " + tokenReceipt.status);
        System.out.println("Id of Token: " + token);
    };

    public NFTobject mint(Client user, PrivateKey userKey)
            throws ReceiptStatusException, TimeoutException, PrecheckStatusException {
        if (user.getOperatorAccountId() != ownerid) {
            System.out.println("ERROR: incorrect account id");
            throw new TimeoutException();
        }
        TokenMintTransaction mintTx = new TokenMintTransaction().setTokenId(token)
                .setMaxTransactionFee(new Hbar(MAX_TRANSACTION_FEE));

        mintTx.addMetadata(metadata.getBytes());
        mintTx.freezeWith(user);
        TokenMintTransaction mintTxSign = mintTx.sign(supplykey);
        TransactionResponse mintTxSubmit = mintTxSign.execute(user);
        TransactionReceipt mintRx = mintTxSubmit.getReceipt(user);

        System.out.println("Created NFT " + token + " with serial: " + mintRx.serials);

        return new NFTobject(token, mintRx);
    }

}