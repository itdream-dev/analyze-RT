import com.hedera.hashgraph.sdk.*;

import io.github.cdimascio.dotenv.Dotenv;
import com.redtoken.*;
import com.redtoken.Account.NetworkType;

import java.util.Collections;
import java.util.concurrent.TimeoutException;

// OBSOLETE, REMOVE OR UPDATE

//Creating a nft without using the smart contract, and transfer to account

public class HederaTest3 {

        public static void main(String[] args)
                        throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
                Account first = new Account("C_ACCOUNT_ID", "C_PRIVATE_KEY", NetworkType.TESTNET);
                Account second = new Account("A_ACCOUNT_ID", "A_PRIVATE_KEY", NetworkType.TESTNET);

                NFTmaker maker = new NFTmaker(first.getAccId(), "Redtoken", "RED",
                                "Qmc5SRQEaPY2rynYF1gszb1Jzz1vnSnLvecqSwZehUKNS4", 20);

                maker.makeNFT(first.getClient(), first.getPrivKey());

                NFTobject nft = maker.mint(first.getClient(), first.getPrivKey());
                second.associateNFT(nft.getId());

                AccountBalance balanceCheckfirst = new AccountBalanceQuery().setAccountId(first.getAccId())
                                .execute(first.getClient());
                System.out.println("firsts balance: " + balanceCheckfirst.tokens.getOrDefault(nft.getId(), 0L) + "\n");
                AccountBalance balanceChecksecond = new AccountBalanceQuery().setAccountId(second.getAccId())
                                .execute(second.getClient());
                System.out.println("second balance: " + balanceChecksecond.tokens.getOrDefault(nft.getId(), 0L) + "\n");
                // first.transferNFT(nft.getId(), nft.getSerial(), second.getAccId());

                AccountBalance balanceCheckfirst2 = new AccountBalanceQuery().setAccountId(first.getAccId())
                                .execute(first.getClient());
                System.out.println("firsts balance: " + balanceCheckfirst2.tokens.getOrDefault(nft.getId(), 0L) + "\n");
                AccountBalance balanceChecksecond2 = new AccountBalanceQuery().setAccountId(second.getAccId())
                                .execute(second.getClient());
                System.out.println(
                                "second balance: " + balanceChecksecond2.tokens.getOrDefault(nft.getId(), 0L) + "\n");

        }

}
