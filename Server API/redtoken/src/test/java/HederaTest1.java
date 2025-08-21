
import com.hedera.hashgraph.sdk.Hbar;
import com.hedera.hashgraph.sdk.Client;
import com.hedera.hashgraph.sdk.AccountId;
import com.hedera.hashgraph.sdk.PublicKey;
import com.hedera.hashgraph.sdk.PrivateKey;
import com.hedera.hashgraph.sdk.AccountBalance;
import com.hedera.hashgraph.sdk.AccountBalanceQuery;
import com.hedera.hashgraph.sdk.TransferTransaction;
import com.hedera.hashgraph.sdk.TransactionResponse;
import com.hedera.hashgraph.sdk.ReceiptStatusException;
import com.hedera.hashgraph.sdk.PrecheckStatusException;
import com.hedera.hashgraph.sdk.AccountCreateTransaction;
import com.redtoken.*;
import com.redtoken.Account.NetworkType;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.concurrent.TimeoutException;

// test account Creation on testnet, attaching a wallet to the sdk and creating a new account using it

public class HederaTest1 {
    public static void main(String[] args) throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
        System.out.println("\n initiating test 1: account creation using existing .env \n");

        Account newAccount = new Account("C_ACCOUNT_ID", "C_PRIVATE_KEY", NetworkType.TESTNET);
        System.out.println(" account id:" + newAccount.getAccId() + "\n");
        System.out.println(" private key:" + newAccount.getPrivKey() + "\n");
        System.out.println(" new account creation using existing account \n");

        Account secondAccount = newAccount.createAccount();
        System.out.println(" account id:" + secondAccount.getAccId() + "\n");
        System.out.println(" privateKey:" + secondAccount.getPrivKey() + "\n");

    }
}