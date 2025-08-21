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

// this test creates a new topic, and sends 3 messages in a 15 second interval, for receiving in test 8.
public class HederaTest7 {
    public static void main(String[] args)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException, IOException,
            InterruptedException {
        Account first = new Account("A_ACCOUNT_ID", "A_PRIVATE_KEY", NetworkType.TESTNET);
        Account second = new Account("C_ACCOUNT_ID", "C_PRIVATE_KEY", NetworkType.TESTNET);

        Topic theTopic = new Topic(first);

        // theTopic.listen(second);
        while (true) {
            theTopic.sendMessage(first, "1:I'm Ace. Where are you luffy ?!!");
            theTopic.sendMessage(first, "2:Ace!!! Aren't you dead ?");
            theTopic.sendMessage(first, "3:No idiot hahah");
            java.util.concurrent.TimeUnit.SECONDS.sleep(15);
        }
        /*
         * while (true) {
         * if (theTopic.msgBuffer.size() != 0) {
         * System.out.println("new message: "
         * + new String(theTopic.msgBuffer.element().contents, StandardCharsets.UTF_8) +
         * "\n");
         * }
         * }
         */

    }
}
