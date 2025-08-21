package com.redtoken;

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
import com.google.protobuf.ByteString;
import com.google.protobuf.InvalidProtocolBufferException;
import com.hedera.hashgraph.sdk.*;

import com.hedera.hashgraph.sdk.proto.TokenGetInfoResponse;

import io.github.cdimascio.dotenv.Dotenv;

public class NFThandler {

    private TokenNftInfo nftInfo;

    public NFThandler(Account account, TokenId tokenId, Long serial) throws TimeoutException, PrecheckStatusException {

        List<TokenNftInfo> nftInfos = new TokenNftInfoQuery()
                .setNftId(new NftId(tokenId, serial))
                .execute(account.getClient());
        nftInfo = nftInfos.get(0);

    }

    public String getMetadata() throws InvalidProtocolBufferException {
        byte[] data = nftInfo.metadata;
        FileId file = FileId.fromBytes(data);
        // System.out.println("file " + file.toString() + "\n");
        return file.toString();

    }

    public NftId getNftId() {
        return nftInfo.nftId;
    }

    public AccountId getOwnerId() {
        return nftInfo.accountId;
    }
}
