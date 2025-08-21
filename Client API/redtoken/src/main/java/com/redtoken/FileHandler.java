package com.redtoken;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import com.redtoken.*;
import com.redtoken.Account.NetworkType;
import com.google.protobuf.ByteString;
import com.hedera.hashgraph.sdk.*;
import com.hedera.hashgraph.sdk.proto.TokenGetInfoResponse;
import org.json.JSONObject;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

import io.github.cdimascio.dotenv.Dotenv;

/* ### FileHandler.java ###
 Handles local files and hedera IO for said files



 */

public class FileHandler {

    static public byte[] getData(String fileS, Account operator) throws TimeoutException, PrecheckStatusException {
        FileContentsQuery filequery = new FileContentsQuery()
                .setFileId(FileId.fromString(fileS));

        ByteString content = filequery.execute(operator.getClient());
        return content.toByteArray();
    }

    static public FileId uploadData(JSONObject file, Account operator)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException {

        byte[] fileData = file.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        FileCreateTransaction transaction = new FileCreateTransaction()
                .setKeys(operator.getPrivKey())
                .setContents(fileData);

        TransactionResponse txResponse = transaction.execute(operator.getClient());
        TransactionReceipt receipt = txResponse.getReceipt(operator.getClient());
        FileId newFileId = receipt.fileId;

        return newFileId;

    }

    public static FileId createMetadata(String name, Account operator, AccountId clientId)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        // String hash =
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("Name: ", name);
        jsonObject.put("Description: ", "The Certificate");
        jsonObject.put("Owner id: ", clientId.toString());
        jsonObject.put("Created by: ", operator.getAccId().toString());
        jsonObject.put("Time: ", java.time.Instant.now());
        return uploadData(jsonObject, operator);
    }

    static public void deleteData(FileId fileId, Account Operator)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException {

        FileDeleteTransaction transaction = new FileDeleteTransaction();
        transaction.setFileId(fileId);
        TransactionResponse response = transaction.freezeWith(Operator.getClient()).sign(Operator.getPrivKey())
                .execute(Operator.getClient());
        TransactionReceipt receipt = response.getReceipt(Operator.getClient());

        Status transactionStatus = receipt.status;

    }

}
