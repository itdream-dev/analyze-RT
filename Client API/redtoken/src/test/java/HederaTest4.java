import com.hedera.hashgraph.sdk.*;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import io.github.cdimascio.dotenv.Dotenv;
import com.redtoken.*;
import com.redtoken.Account.NetworkType;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeoutException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.concurrent.TimeoutException;
import com.redtoken.*;
import com.redtoken.Account.NetworkType;
import com.google.common.graph.Network;
import com.hedera.hashgraph.sdk.*;
import io.github.cdimascio.dotenv.Dotenv;

// OBSOLETE: REMOVE/UPDATE THIS TEST

// Creates a client, hashes a string, then uploads contract, creates nft collection and mints nft with hashed string as metadata. 
// the nft is the queried and metadata is extracted and compared.

public class HederaTest4 {

        private static AccountId accountCreator(PrivateKey pvKey, int iBal, Client client)
                        throws TimeoutException, PrecheckStatusException, ReceiptStatusException {
                AccountCreateTransaction transaction = new AccountCreateTransaction()
                                .setKey(pvKey.getPublicKey())
                                .setMaxAutomaticTokenAssociations(10)
                                .setInitialBalance(new Hbar(iBal));

                TransactionResponse txResponse = transaction.execute(client);
                TransactionReceipt receipt = txResponse.getReceipt(client);

                return receipt.accountId;

        }

        public static void main(String[] args)
                        throws NoSuchAlgorithmException, TimeoutException, PrecheckStatusException,
                        ReceiptStatusException, IOException {
                MessageDigest message = MessageDigest.getInstance("SHA3-256");
                String str = "hello";
                byte[] dig = message.digest(str.getBytes());
                String hashed = dig.toString();
                byte[][] byteArray = new byte[1][dig.length];
                byteArray[0] = dig;

                Account operatorAc = new Account("A_ACCOUNT_ID", "A_PRIVATE_KEY", NetworkType.TESTNET);

                /*
                 * AccountId operatorId =
                 * AccountId.fromString(Objects.requireNonNull(Dotenv.load().get("C_ACCOUNT_ID")
                 * ));
                 * PrivateKey operatorKey = PrivateKey
                 * .fromString(Objects.requireNonNull(Dotenv.load().get("C_PRIVATE_KEY")));
                 * 
                 * Client client = Client.forTestnet();
                 * client.setOperator(operatorId, operatorKey);
                 */
                PrivateKey aliceKey = PrivateKey.generateED25519();
                AccountId aliceId = accountCreator(aliceKey, 5, operatorAc.getClient());
                System.out.print(aliceId);

                String bytecode = Files.readString(Paths.get("bin/Server API/redtoken/src/test/java/NFTCreator.bin"));

                // Create contract
                ContractCreateFlow createContract = new ContractCreateFlow()
                                .setBytecode(bytecode) // Contract bytecode
                                .setGas(4_000_000); // Increase if revert

                TransactionResponse createContractTx = createContract.execute(operatorAc.getClient());
                TransactionReceipt createContractRx = createContractTx.getReceipt(operatorAc.getClient());
                // Get the new contract ID
                ContractId newContractId = createContractRx.contractId;

                System.out.println("Contract created with ID: " + newContractId);

                // Create NFT using contract
                ContractExecuteTransaction createToken = new ContractExecuteTransaction()
                                .setContractId(newContractId) // Contract id
                                .setGas(4_000_000) // Increase if revert
                                .setPayableAmount(new Hbar(15)) // Increase if revert
                                .setFunction("createNft", new ContractFunctionParameters()
                                                .addString("Fall Collection") // NFT Name
                                                .addString("LEAF") // NFT Symbol
                                                .addString("Just a memo") // NFT Memo
                                                .addInt64(250) // NFT max supply
                                                .addInt64(7_000_000)); // Expiration: Needs to be between 6999999 and
                                                                       // 8000001

                TransactionResponse createTokenTx = createToken.execute(operatorAc.getClient());
                TransactionRecord createTokenRx = createTokenTx.getRecord(operatorAc.getClient());
                TransactionReceipt idTokenRx = createTokenTx.getReceipt(operatorAc.getClient());

                String tokenIdSolidityAddr = createTokenRx.contractFunctionResult.getAddress(0);
                AccountId tokenId = AccountId.fromSolidityAddress(tokenIdSolidityAddr);

                System.out.println("Token created with ID: " + tokenId);

                // Mint NFT
                ContractExecuteTransaction mintToken = new ContractExecuteTransaction()
                                .setContractId(newContractId)
                                .setGas(4_000_000)
                                .setMaxTransactionFee(new Hbar(20)) // Use when HBAR is <10 cents
                                .setFunction("mintNft", new ContractFunctionParameters()
                                                .addAddress(tokenIdSolidityAddr) // Token address
                                                .addBytesArray(byteArray)); // Metadata

                TransactionResponse mintTokenTx = mintToken.execute(operatorAc.getClient());
                TransactionRecord mintTokenRx = mintTokenTx.getRecord(operatorAc.getClient());
                // NFT serial number
                long serial = mintTokenRx.contractFunctionResult.getInt64(0);

                System.out.println("Minted NFT with serial: " + serial);

                // Transfer NFT to Alice
                ContractExecuteTransaction transferToken = new ContractExecuteTransaction()
                                .setContractId(newContractId)
                                .setGas(4_000_000)
                                .setFunction("transferNft", new ContractFunctionParameters()
                                                .addAddress(tokenIdSolidityAddr) // Token id
                                                .addAddress(operatorAc.getAccId().toSolidityAddress()) // Token receiver
                                                // (Alice)
                                                .addInt64(serial)) // Serial number
                                .freezeWith(operatorAc.getClient()) // Freeze transaction using client
                                .sign(operatorAc.getPrivKey()); // Sign using Alice Private Key

                TransactionResponse transferTokenTx = transferToken.execute(operatorAc.getClient());
                TransactionReceipt transferTokenRx = transferTokenTx.getReceipt(operatorAc.getClient());

                System.out.println("Transfer status: " + transferTokenRx.status);
                AccountBalance balanceCheck = new AccountBalanceQuery().setAccountId(aliceId)
                                .execute(operatorAc.getClient());
                System.out.println(
                                "alice balance: " + balanceCheck.tokens + "\n");

                // check if we managed to get the receipt
                System.out.println(idTokenRx.status);
                // get the token id from the receipt
                TokenId tkId = TokenId.fromSolidityAddress(tokenIdSolidityAddr);
                System.out.println(tkId);

                List<TokenNftInfo> nftInfos = new TokenNftInfoQuery()
                                .setNftId(new NftId(tkId, serial))
                                .execute(operatorAc.getClient());
                byte[] hash = nftInfos.get(0).metadata;
                boolean yes = message.isEqual(dig, hash);
                System.err.println(" did this work? : " + yes + "\n");
        }

}