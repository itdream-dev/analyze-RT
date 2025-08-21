package com.redtoken;

import com.hedera.hashgraph.sdk.*;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeoutException;

public class NFTobject {
    private Status status;
    private TokenId id;
    private TransactionReceipt receipt;

    public NFTobject(TokenId id, TransactionReceipt receipt) {
        this.status = Status.USED;
        this.id = id;
        this.receipt = receipt;
    }

    public enum Status {
        USED,
        UNUSED;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public TokenId getId() {
        return id;
    }

    public void setId(TokenId id) {
        this.id = id;
    }

    public TransactionReceipt getReceipt() {
        return receipt;
    }

    public void setReceipt(TransactionReceipt receipt) {
        this.receipt = receipt;
    }

}
