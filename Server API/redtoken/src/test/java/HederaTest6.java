
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeoutException;
import com.redtoken.*;
import com.redtoken.Account.NetworkType;
import com.google.common.graph.Network;
import com.google.protobuf.ByteString;
import com.hedera.hashgraph.sdk.*;
import com.hedera.hashgraph.sdk.proto.TokenGetInfoResponse;

import io.github.cdimascio.dotenv.Dotenv;

public class HederaTest6 {
        // test creates admin and server, performs enrollment through creation of client
        // account, creation of smart contract, nft and minting, then tries to log in
        // using the newly enrolled nft.

        public static void main(String[] args)
                        throws TimeoutException, PrecheckStatusException, ReceiptStatusException, IOException {
                // inits
                Account adminacc = new Account("A_ACCOUNT_ID", "A_PRIVATE_KEY", NetworkType.TESTNET);
                AccountBalance adminBalance = adminacc.returnBalance(adminacc);
                System.out.println("The Admin has : " + adminBalance.hbars + "\n");
                Account serveracc = new Account("C_ACCOUNT_ID", "C_PRIVATE_KEY", NetworkType.TESTNET);
                Account client = adminacc.createAccount();

                adminBalance = adminacc.returnBalance(adminacc);
                System.out.println("The Admin has : " + adminBalance.hbars + " after creating an account " + "\n");

                System.out.println("client balance: " + client.returnBalance(client).hbars + "\n");

                Server server = new Server(serveracc);

                Topic topic = server.createTopic();
                server.start();

                Admin admin = new Admin(adminacc, topic, "Admin");

                // admin create contract and token
                admin.initContract(Paths.get("bin/Server API/redtoken/src/test/java/NFTCreator.bin"));
                Long nftserial = admin.mintNft("RedToken", client.getAccId(), "Kingston");
                System.out.println("client acc id: " + client.getAccId() + "\n");
                adminBalance = adminacc.returnBalance(adminacc);
                System.out.println("The Admin has : " + adminBalance.hbars
                                + " after uploading the smart contract and minting nft " + "\n");
                System.out.println("\n" + "This is the serial number :" + nftserial);

                AccountBalance balanceCheck = new AccountBalanceQuery().setAccountId(client.getAccId())
                                .execute(adminacc.getClient());
                System.out.println("client balance: " + balanceCheck.tokens + "\n");

                topic.sendMessage(client,
                                new Message(Message.Type.LOG_IN, "1111111", admin.getTokenId(), nftserial,
                                                "not_used"));

                System.out.println(admin.getTokenId() + "\n");
                System.out.println(admin.getContractId() + "\n");

                while (true)
                        ;

        }

}

/*
 * public class HederaTest6 {
 * // this test tests the hedera file service implementation, by creating,
 * // uploading, modifying and reading a file through hfs.
 * public static void main(String[] args)
 * throws TimeoutException, PrecheckStatusException, ReceiptStatusException,
 * IOException {
 * 
 * Account first = new Account("C_ACCOUNT_ID", "C_PRIVATE_KEY",
 * NetworkType.TESTNET);
 * Dotenv dotenv = Dotenv.load();
 * 
 * String fileString = dotenv.get("FILE_ID");
 * FileId fileId = FileId.fromString(fileString);
 * 
 * String contract = dotenv.get("CONTRACT_ID");
 * ContractId contractId = ContractId.fromString(contract);
 * 
 * String token = dotenv.get("TOKEN_ID");
 * TokenId tokenId = TokenId.fromString(token);
 * String tokenAddr = tokenId.toSolidityAddress();
 * byte[][] bytearray = new byte[1][];
 * bytearray[0] = fileId.toBytes();
 * 
 * ContractExecuteTransaction mintToken = new ContractExecuteTransaction()
 * .setContractId(contractId)
 * .setGas(4_000_000)
 * .setMaxTransactionFee(new Hbar(20)) // Use when HBAR is <10 cents
 * .setFunction("mintNft", new ContractFunctionParameters()
 * .addAddress(tokenAddr) // Token address
 * .addBytesArray(bytearray)); // Metadata
 * 
 * TransactionResponse mintTokenTx = mintToken.execute(first.getClient());
 * TransactionRecord mintTokenRx = mintTokenTx.getRecord(first.getClient());
 * // NFT serial number
 * long serial = mintTokenRx.contractFunctionResult.getInt64(0);
 * 
 * System.out.println("Minted NFT with serial: " + serial + "\n");
 * 
 * System.out.println("The file id is : " + fileId + "\n");
 * 
 * NFThandler handler = new NFThandler(first, tokenId, serial);
 * 
 * System.out.println(handler.getMetadata() + "\n");
 * 
 * FileContentsQuery filequery = new FileContentsQuery()
 * .setFileId(fileId);
 * 
 * ByteString content = filequery.execute(first.getClient());
 * byte[] contents = content.toByteArray();
 * 
 * System.out.println(content.toStringUtf8());
 * }
 * 
 * }
 */