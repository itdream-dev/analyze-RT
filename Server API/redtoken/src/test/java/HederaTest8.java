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

// test 8: takes in a topicId and Key, and listens to it, and prints the result.

public class HederaTest8 {
    public static void main(String[] args)
            throws TimeoutException, PrecheckStatusException, ReceiptStatusException, IOException,
            InterruptedException {

        Account second = new Account("C_ACCOUNT_ID", "C_PRIVATE_KEY", NetworkType.TESTNET);
        String str = "0.0.4630321"; // put value here
        PrivateKey key = PrivateKey.fromString("abcde"); // put value here
        TopicId topicid = TopicId.fromString(str);
        Topic thetopic = new Topic(topicid, key);

        System.out.println("now listening to  " + str + "\n");
        thetopic.listen(second);

        while (true) {
            java.util.concurrent.TimeUnit.SECONDS.sleep(1);
            if (thetopic.msgBuffer.peek() != null) {
                System.out.println("new message: "
                        + new String(thetopic.msgBuffer.poll().contents, StandardCharsets.UTF_8) + "\n");
            }

        }

    }
}
