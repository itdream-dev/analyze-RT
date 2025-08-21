import com.hedera.hashgraph.sdk.Hbar;
import com.hedera.hashgraph.sdk.Client;
import io.github.cdimascio.dotenv.Dotenv;
import com.hedera.hashgraph.sdk.AccountId;
import com.hedera.hashgraph.sdk.PublicKey;
import com.hedera.hashgraph.sdk.PrivateKey;
import com.hedera.hashgraph.sdk.AccountBalance;
import com.hedera.hashgraph.sdk.AccountBalanceQuery;
import com.hedera.hashgraph.sdk.TransferTransaction;
import com.redtoken.Account.NetworkType;
import com.hedera.hashgraph.sdk.TransactionResponse;
import com.hedera.hashgraph.sdk.ReceiptStatusException;
import com.hedera.hashgraph.sdk.PrecheckStatusException;
import com.hedera.hashgraph.sdk.AccountCreateTransaction;
import com.redtoken.*;

import java.util.concurrent.TimeoutException;

// initialize two test clients, then send 100 hbar from one to other, then back again, and queries balances between each step..
public class HederaTest2 {
        public static void main(String[] args)
                        throws TimeoutException, PrecheckStatusException, ReceiptStatusException {

                Account firstAccount = new Account("C_ACCOUNT_ID", "C_PRIVATE_KEY", NetworkType.TESTNET);

                Account secondAccount = new Account("A_ACCOUNT_ID", "A_PRIVATE_KEY", NetworkType.TESTNET);

                AccountBalance firstaccountBalance = new AccountBalanceQuery()
                                .setAccountId(firstAccount.getAccId())
                                .execute(firstAccount.getClient());
                AccountBalance secondaccountBalance = new AccountBalanceQuery()
                                .setAccountId(secondAccount.getAccId())
                                .execute(secondAccount.getClient());
                System.out.println("first account balance: " + firstaccountBalance.hbars);
                System.out.println("second account balance: " + secondaccountBalance.hbars);

                TransactionResponse sendHbar = new TransferTransaction()
                                .addHbarTransfer(firstAccount.getAccId(), Hbar.from(-100)) // Sending account
                                .addHbarTransfer(AccountId.fromString("0.0.2671881"), Hbar.from(100)) // Receiving
                                                                                                      // account
                                .execute(firstAccount.getClient());

                System.out.println(sendHbar.getReceipt(secondAccount.getClient()).status);

                AccountBalance firstaccountBalance2 = new AccountBalanceQuery()
                                .setAccountId(firstAccount.getAccId())
                                .execute(firstAccount.getClient());
                AccountBalance secondaccountBalance2 = new AccountBalanceQuery()
                                .setAccountId(secondAccount.getAccId())
                                .execute(secondAccount.getClient());
                System.out.println("first account balance: " + firstaccountBalance2.hbars);
                System.out.println("second account balance: " + secondaccountBalance2.hbars);
                /*
                 * TransactionResponse sendHbar2 = new TransferTransaction()
                 * .addHbarTransfer(firstAccount.getAccId(), Hbar.from(100)) // Receiving
                 * account
                 * .addHbarTransfer(secondAccount.getAccId(), Hbar.from(-100)) // Sending
                 * account
                 * .execute(secondAccount.getClient());
                 * 
                 * System.out.println(sendHbar2.getReceipt(secondAccount.getClient()).status);
                 * 
                 * AccountBalance firstaccountBalance3 = new AccountBalanceQuery()
                 * .setAccountId(firstAccount.getAccId())
                 * .execute(firstAccount.getClient());
                 * AccountBalance secondaccountBalance3 = new AccountBalanceQuery()
                 * .setAccountId(secondAccount.getAccId())
                 * .execute(secondAccount.getClient());
                 * System.out.println("first account balance: " + firstaccountBalance3.hbars);
                 * System.out.println("second account balance: " + secondaccountBalance3.hbars);
                 */
        }
}
