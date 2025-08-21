package com.redtoken;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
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

    private static final int initPartitionSize = 5000;
    private static final int partitionSize = 2000;
    static public byte[] getData(String fileS, Account operator) throws TimeoutException, PrecheckStatusException {
        FileContentsQuery filequery = new FileContentsQuery()
                .setFileId(FileId.fromString(fileS));

        ByteString content = filequery.execute(operator.getClient());
        return content.toByteArray();
    }

    static public FileId uploadData(JSONObject file, Account operator)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException {

        byte[] fileData = file.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        int fileSize = fileData.length;
        System.out.println("file length in bytes: " + fileSize);
        if (fileSize < 6144) {
            System.out.println(" no partitions needed");
            FileCreateTransaction transaction = new FileCreateTransaction()
                    .setKeys(operator.getClient().getOperatorPublicKey())
                    .setContents(fileData);

            TransactionResponse txResponse = transaction.execute(operator.getClient());
            TransactionReceipt receipt = txResponse.getReceipt(operator.getClient());
            FileId newFileId = receipt.fileId;

            return newFileId;
        } else {
            System.out.println("partitioning files");
            byte[][] partitions = partitionData(fileData,fileSize);
            System.out.println("partitioned files");
            return uploadPartition(partitions, operator);


        }

    }
    private static byte[][] partitionData (byte[] fileData,int fileSize) {
        int chunks = getChunks(fileSize - initPartitionSize);
        System.out.println("chunks: " + chunks);
        byte[][] result = new byte[1 + chunks][];
        result[0] = Arrays.copyOf(fileData, initPartitionSize);
        for (int i = 1;i <= chunks; i++ ) {
            result[i] = Arrays.copyOfRange(fileData,initPartitionSize + ((i-1) * partitionSize) , initPartitionSize + (i*partitionSize));
        }
        return result;

    }
    private static int getChunks(int size) {
        int split = 1;
        while (size - partitionSize >= 0) {
            split++;
            size = size-partitionSize;
        }
        return split;
    }

    private static FileId uploadPartition(byte[][] partitions, Account operator) throws PrecheckStatusException, TimeoutException, ReceiptStatusException {
        System.out.println("initial partition A");
        FileCreateTransaction transaction = new FileCreateTransaction()
                .setKeys(operator.getClient().getOperatorPublicKey())
                .setContents(partitions[0]);
        TransactionResponse txResponse = transaction.execute(operator.getClient());
        TransactionReceipt receipt = txResponse.getReceipt(operator.getClient());
        FileId newFileId = receipt.fileId;
        System.out.println("initial partition B " + receipt.status + " contents: " + new String(partitions[0], java.nio.charset.StandardCharsets.UTF_8));
        for (int i = 1; i < partitions.length; i++) {
            FileAppendTransaction trans = new FileAppendTransaction()
                    .setFileId(newFileId)
                    .setContents(partitions[i]);
            TransactionResponse resp = trans.execute(operator.getClient());
            TransactionReceipt recpt = resp.getReceipt(operator.getClient());
            System.out.println("partition " + i + " Status: " + recpt.status +  " contents " + new String(partitions[i], java.nio.charset.StandardCharsets.UTF_8));
        }

        return newFileId;
    }
    public static FileId receiveMetadata(String name, Account operator, AccountId clientId, JSONObject metadata)throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        metadata.put("Name:", name);
        metadata.put("Description:", "The Certificate");
        metadata.put("Owner id:", clientId.toString());
        metadata.put("Created by:", operator.getAccId().toString());
        metadata.put("Time:", java.time.Instant.now());
        System.out.println("metadata created: \n" + metadata);
        return uploadData(metadata, operator);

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
