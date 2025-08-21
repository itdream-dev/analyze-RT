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
import com.google.common.graph.Network;
import com.google.protobuf.ByteString;
import com.hedera.hashgraph.sdk.*;
import com.hedera.hashgraph.sdk.proto.TokenGetInfoResponse;

import io.github.cdimascio.dotenv.Dotenv;
/*
 * ComTest1 is primarily used to create an object of the admin class, which is then utilized 
 * to access an already compiled and stored smart contract and file(metadata) on Hedera. This process 
 * facilitates the creation of an NFT that will subsequently be sent (the information not the nft)
 * to the server, referred to as ComTest2. Essentially, it serves as a login for the admin.
 */

public class ComTest1 {
    public static void main(String[] args)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException, IOException {

        /*
         * Dotenv dotenv = Dotenv.load();
         * 
         * PrivateKey key = PrivateKey.fromString(
         * "302e020100300506032b65700422042031a59ea0bf73b316c41d6379d82183d827c8535e98d2dba1e1584764438bd504"
         * );
         * 
         * Account owner = new Account("A_ACCOUNT_ID", "A_PRIVATE_KEY",
         * NetworkType.TESTNET);
         */
        AccountId accId = AccountId.fromString("0.0.4494491");
        PrivateKey privateKey = PrivateKey.fromString(
                "3030020100300706052b8104000a04220420e4f69e35f98012aeb42a0569ded22b920de55de68d17f822358801c42bee48db");
        Account owner = new Account(accId, privateKey, NetworkType.TESTNET);

        PrivateKey key = PrivateKey.fromString(
                "302e020100300506032b65700422042031a59ea0bf73b316c41d6379d82183d827c8535e98d2dba1e1584764438bd504");
        Account client = owner.createAccount();
        Topic thetopic = new Topic(TopicId.fromString("0.0.4634739"), key);
        Admin clientA = new Admin(client, thetopic, "client");
        Admin admin = new Admin(owner, thetopic, "Admin");
        admin.initContract(Paths.get("bin/Server API/redtoken/src/test/java/NFTCreator.bin"));
        Long serial = admin.mintNft("RedToken", client.getAccId(), "Alireza");

        clientA.SendLoginRequest(admin.getTokenId(), serial);

    }

}
