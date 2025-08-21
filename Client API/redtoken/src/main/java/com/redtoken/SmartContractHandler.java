package com.redtoken;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.AbstractMap;
import java.util.Map;
import java.util.concurrent.TimeoutException;

import com.hedera.hashgraph.sdk.*;

public class SmartContractHandler {

    static public ContractId uploadContract(Account account, Path contractFile)
            throws IOException, PrecheckStatusException, TimeoutException, ReceiptStatusException {
        String bytecode = Files.readString(contractFile);
        ContractCreateFlow createContract = new ContractCreateFlow()
                .setBytecode(bytecode) // Contract bytecode
                .setGas(4_000_000); // Increase if revert

        TransactionResponse createContractTx = createContract.execute(account.getClient());
        TransactionReceipt createContractRx = createContractTx.getReceipt(account.getClient());
        // Get the new contract ID
        ContractId newContractId = createContractRx.contractId;

        return newContractId;

    }

    static public TokenId createToken(ContractId contract, Account account)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        // Create NFT using contract
        ContractExecuteTransaction createToken = new ContractExecuteTransaction()
                .setContractId(contract) // Contract id
                .setGas(4_000_000) // Increase if revert
                .setPayableAmount(new Hbar(25)) // Increase if revert
                .setFunction("createNft", new ContractFunctionParameters()
                        .addString("RedToken") // NFT Name
                        .addString("RED") // NFT Symbol
                        .addString("Certificate") // NFT Memo
                        .addInt64(250) // NFT max supply
                        .addInt64(7_000_000)); // Expiration: Needs to be between 6999999 and
                                               // 8000001

        TransactionResponse createTokenTx = createToken.execute(account.getClient());
        TransactionRecord createTokenRx = createTokenTx.getRecord(account.getClient());
        TransactionReceipt idTokenRx = createTokenTx.getReceipt(account.getClient());

        String tokenIdSolidityAddr = createTokenRx.contractFunctionResult.getAddress(0);
        //
        AccountId tokenId = AccountId.fromSolidityAddress(tokenIdSolidityAddr);
        //
        return TokenId.fromSolidityAddress(tokenIdSolidityAddr);

    }

    static public Map.Entry<ContractId, TokenId> initContract(Account account, Path contractFile)
            throws IOException, PrecheckStatusException, TimeoutException, ReceiptStatusException {
        ContractId contract = uploadContract(account, contractFile);
        TokenId token = createToken(contract, account);

        return new AbstractMap.SimpleEntry<>(contract, token);

    }

    static public Long mintToken(Account acc, ContractId contract, TokenId tokenid, FileId file, AccountId receiver) {
        String tokenIdSolidityAddr = tokenid.toSolidityAddress();
        String clientid = receiver.toSolidityAddress();
        byte[] byteArray = file.toBytes();
        byte[][] byteMatrix = new byte[1][];
        byteMatrix[0] = byteArray;
        // Mint NFT

        ContractExecuteTransaction mintToken = new ContractExecuteTransaction()
                .setContractId(contract)
                .setGas(4_000_000)
                .setMaxTransactionFee(new Hbar(20)) // Use when HBAR is <10 cents
                .setFunction("mintNft", new ContractFunctionParameters()
                        .addAddress(tokenIdSolidityAddr) // Token address
                        .addBytesArray(byteMatrix) // Metadata
                        .addAddress(clientid));

        TransactionResponse mintTokenTx;

        try {
            mintTokenTx = mintToken.execute(acc.getClient());
            TransactionRecord mintTokenRx = mintTokenTx.getRecord(acc.getClient());
            long serial = mintTokenRx.contractFunctionResult.getInt64(0);
            return serial;

        } catch (ReceiptStatusException e) {
            System.err.println("Transaction failed" + "e.receipt.status" + "\n");
            System.err.println("Error message: " + e.getMessage());

        } catch (TimeoutException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();

        } catch (PrecheckStatusException e) {
            e.printStackTrace();
        }
        return null;

        // NFT serial number

    }

}
