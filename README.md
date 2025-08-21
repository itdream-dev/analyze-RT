# RedToken- Server API Hub
Hello and welcome to RedToken-APIs.

To utilize the following code and classes, you must have Maven installed on your computer. Please check the dependencies in the `.xml` file to ensure they are up to date.

Each class will be explained in the following README file. However, for a detailed explanation of how the functions and the code operates, please refer to the code itself.

the repository also contains multiple tests, which can be used as reference for using the classes provided. NOTE: 2025, Test-cases have not been maintained and may fail, as underlying classes have changed. 

Before continuing, we recommend that you modify the contents of the `.env` file. Please kindly create a new account on *Hedera Testnet (or the mainnet)*, as the one provided in this code will not be available for use. Additionally, the `FILE_ID, CONTRACT_ID, TOKEN_ID, and TOPIC_ID` should be updated according to your specific needs, as these IDs are essentially placeholders for testing purposes only. A guide on how to create an account on *Hedera* and then connect it to *MetaMask* is provided in the [links](#links) section. After you have created your *Hedera* account(s), copy the private key and the account ID to the `.env` file. We use *MetaMask* solely to check the balance of **HBAR**; however, it is not necessary as the amount can also be checked [here](https://portal.hedera.com/dashboard).

**WARNING** none of the classes below has been tested on the *Hedera mainnet* so proceed with extra cautioun. However they shouldn't cause any problem. 

## Additions 2025

In 2025, the Server API has been utilized to serve as backend for a REACT NATIVE EXPO application, found in https://github.com/greenbaypayment/greenbay-wallet-app. To run this backend, please run the class APP_BackendTest, found in SERVER API/redtoken/src/test. In order to run the backend, you require the dependencies to be installed using maven, and a hedera account with accountID and private key specified in the `.env` to serve as the backend-account. Please consult [links](#links) for further details on how to acquire a testnet account. 

For testing in its current form, one must also initialize a super account for the react native client, this is done by acquiring the public keys from the app, and currently, pasting them into the APP_BackendTest, and running with the option --createSuper 1. Assuming you do not have a topic or a contract deployed, please use the options to create these as well. 

The Server API also contains a Node.js Dilitium signature verification service, which runs on localhost and requires @noble/post-quantum, express and body-parser, which can be installed through npm. 


## Classes

- [Account](#account)
- [Admin](#admin)
- [App_BackendTest](#BackendTest)
- [FileHandler](#Filehandler)
- [MainFrameSimultor](#MainFrameSimulator)
- [Message](#Message)
- [MessageHandler](#Messagehandler)
- [NFThandler](#Nfthandler)
- [Server](#Server)
- [SmartContractHandler](#Smartcontracthandler)
- [Topic](#Topic)


## Account
Account can be used to create an account object, which is utilized throughout the API. Creating an account requires a private key, an account ID, and the type of network—either testnet or mainnet. Once an account object is created, it can be used to create new accounts, with the initial account serving as the payer. 

This class is responsible for storing private keys, and its functions should be updated based on future security specifications that arise.


## Admin
Admin Class creates an object with the ability to perform administrative tasks, such as creating clients, uploading contracts, and minting nfts.
Admin is a user class object, with extended abilities compared to UserClient. 

## BackendTest
This is the main class for running the react native expo application backend, it can be found in the "test" folder in src. This class relies on many of the classes below, though many of the functions are not used. The class has launch options, for account creation, topic creation and  contract deployment. The Backend also relies on a #Node service for post quantum signature verification

## FileHandler
FileHandler is a class equipped with numerous static functions. It enables the creation and upload of metadata to the **Hedera file system**. Most of its functions are designed to be utilized by both server and client applications.

## MainFrameSimulator
this class handles login, registration and backend logging, as well as controlling the total NFT allowance, currently it only supports one customer. This class also spawns and contacts the Node for signature verification, as part of the login procedure. 

## Message
This class is used for the hedera topic message protocol, and both creates and processes messages into proper formatting. To get sender for topic messages, a http call is performed to access a mirror node, this can fail, and may require updates with new, or more nodes for failsafing. 


## MessageHandler
This is the main receiver thread class of the **Server**, it handles messages from the topic, and performs various checks on the incoming message, such as message type, sender identity and sender authorization through nft possession. The class then passes data to the resource ultimately responsible for user authentication and authorization, through the contents of the nft metadata. 

## NFThandler
The NFThandler class is designed to manage and interact with NFTs on the **Hedera Hashgraph** network. This class facilitates the retrieval of specific NFT information using a combination of a **TokenId** and a **serial number**. The constructor initializes an instance by fetching and storing metadata associated with the NFT. It provides methods to retrieve the NFT's metadata in a readable format, the unique identifier of the NFT, and the owner's account ID. 

## Server
The main thread for the server application, listens to the hedera topic and creates **MessageHandler** threads for message processing and transaction flow.

## SmartContractHandler
The Smart contract handler performs methods on the **Hedera Hashgraph** network related to smart contracts, such as uploading, creating nft collections and minting nfts.

## Topic
The Topic class is specifically crafted to handle operations related to topics on the **Hedera Hashgraph** network. It supports creating new topics, subscribing to existing topics, and posting messages to them. This class manages a private key for secure transactions and maintains a buffer for incoming messages using a **LinkedBlockingQueue**.

## Links
Follow the instructions on the [Hedera Developer Portal](https://docs.hedera.com/hedera/getting-started/introduction#hedera-faucet) to create an account on Hedera TestNet. Additionally, use the following [link](https://metaschool.so/rpc/hederaTestnet) to help you add the created account to a *MetaMask* wallet.

