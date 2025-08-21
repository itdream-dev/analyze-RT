
import java.util.concurrent.TimeoutException;
import com.hedera.hashgraph.sdk.*;
import com.hedera.hashgraph.sdk.PrecheckStatusException;
import com.hedera.hashgraph.sdk.ReceiptStatusException;
import com.hedera.hashgraph.sdk.TopicId;
import com.redtoken.*;
import com.redtoken.Account.NetworkType;

/*
Test starts a server thread, listening to a topic, and performing server actions based on login request from comTest1

    Server -> messageHandler -> NftHandler

*/
public class ComTest2 {
    public static void main(String[] args) throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        Account acc = new Account("C_ACCOUNT_ID", "C_PRIVATE_KEY", NetworkType.TESTNET);
        Topic topic = new Topic(TopicId.fromString("0.0.4634739"), PrivateKey.fromString(
                "302e020100300506032b65700422042031a59ea0bf73b316c41d6379d82183d827c8535e98d2dba1e1584764438bd504"));
        Server server = new Server(acc, topic);
        server.start();
        System.out.println("server started" + "\n");
        while (true)
            ;

    }

}
