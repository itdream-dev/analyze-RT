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

public class RefillTest {

    public static void main(String[] args)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException, IOException {

        Account adminacc = new Account("A_ACCOUNT_ID", "A_PRIVATE_KEY", NetworkType.TESTNET);
        Account serveracc = new Account("C_ACCOUNT_ID", "C_PRIVATE_KEY", NetworkType.TESTNET);
        Server srv = new Server(serveracc);
        Account client = adminacc.createAccount(5);
        Topic topic = srv.createTopic();
        UserClient user = new UserClient(client, topic, "client");
        Admin admin = new Admin(adminacc, topic, "a");
        admin.initContract(Paths.get("bin/Server API/redtoken/src/test/java/NFTCreator.bin"));
        Long serial = admin.mintNft("Admin", client.getAccId(), "client");

        user.setToken(admin.getTokenId().toString(), serial);
        srv.start();

        user.verifyBalance();

    }

}
