# RedToken- Server API Hub
Hello and welcome to RedToken-APIs.

To utilize the following code and classes, you must have Maven installed on your computer. Please check the dependencies in the `.xml` file to ensure they are up to date.

Each class will be explained in the following README file. However, for a detailed explanation of how the functions and the code operate, please refer to the code itself.

Before proceeding, we recommend that you modify the contents of the `.env` file. Please kindly create two new accounts on *Hedera Testnet (or the mainnet)*, as the one provided in this code will not be available for use. Additionally, the `FILE_ID, CONTRACT_ID, TOKEN_ID, and TOPIC_ID` should be updated according to your specific needs, as these IDs are essentially placeholders for testing purposes only. A guide on how to create an account on *Hedera* and then connect it to *MetaMask* is provided in the [links](#links) section. After you have created your *Hedera* account(s), copy the private key and the account ID to the `.env` file. We use *MetaMask* solely to check the balance of **HBAR**; however, it is not necessary as the amount can also be checked [here](https://portal.hedera.com/dashboard).

**WARNING** non of the classes below has been tested on the *Hedera mainnet* so procced with extra cautious. However they shouldn't case any problem. 

 

## Class:es
- [Account](#account)
- [Admin](#admin)
- [FileHandler](#file_handler)
- [Message](#message)
- [MessageHandler](#Message_handler)
- [NFThandler](#nft_handler)
- [Server](#server)
- [SmartContractHandler](#smartcontract_handler)
- [Topic](#topic)
## Account
Account can be used to create an account object, which is utilized throughout the API. Creating an account requires a private key, an account ID, and the type of network—either testnet or mainnet. Once an account object is created, it can be used to create new accounts, with the initial account serving as the payer. 

This class is responsible for storing private keys, and its functions should be updated based on future security specifications that arise.


## Admin
Admin Class creates an object with the ability to perform administrative tasks, such as creating clients, uploading contracts, and 


## FileHandler

## Message

## MessageHandler

## NFThandler

## Server

## SmartContractHandler

## Topic

## Links
Follow the instructions on the [Hedera Developer Portal](https://docs.hedera.com/hedera/getting-started/introduction#hedera-faucet) to create an account on Hedera TestNet. Additionally, use the following [link](https://metaschool.so/rpc/hederaTestnet) to help you add the created account to a *MetaMask* wallet.

