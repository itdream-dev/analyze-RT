import java.io.FileWriter;
import java.io.IOException;

import java.nio.file.Paths;
import java.nio.file.Path;

import java.util.AbstractMap;

import com.hedera.hashgraph.sdk.*;
import com.redtoken.*;
import com.redtoken.Account;

import org.json.JSONObject;

public class App_BackendTest {


    /*
    2025:
    This class acts as the main for the REACT NATIVE backend.

    Options
        createContract - TRUE/FALSE deploys a new smart contract onto the network
        createTopic - True/FALSE deploys a new topic onto the network
        createSuper - int creates new users with the specified key : NOTE this is used for testing, it recommended to find another way of deploying initial users.
     */
    private boolean createContract = false;
    private boolean createTopic = false;
    private int createSuper = 0;

    public static void main(String[] args) throws Exception {
        new App_BackendTest().run(args);
    }

    private void run(String[] args) throws Exception {
        System.out.println("Starting cloud backend service\n");

        // Load env and predefined topics anc contracts - please add your own Account and Private Keys, as well as change the predefined values of contract and tokenserial
        Account operatorAc = new Account("C_ACCOUNT_ID", "C_PRIVATE_KEY", Account.NetworkType.TESTNET);
        Topic topic = new Topic(TopicId.fromString("0.0.6432302"), PrivateKey.fromString("302e020100300506032b657004220420f942ccf9724475a09d7453a5271d3ce8d9dc3780a89871cb613968b096f223d6"));
        ContractId contract = ContractId.fromString("0.0.6432300");
        TokenId tokenserial = TokenId.fromString("0.0.6432301");
        // Manual argument parsing
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--createContract":
                    createContract = true;
                    break;
                case "--createTopic":
                    createTopic = true;
                    break;
                case "--createSuper":
                    if (i + 1 < args.length) {
                        try {
                            createSuper = Integer.parseInt(args[++i]);
                        } catch (NumberFormatException e) {
                            System.err.println("Invalid number for --createsuper: " + args[i]);
                            System.exit(1);
                        }
                    } else {
                        System.err.println("Missing value for --createsuper");
                        System.exit(1);
                    }
                    break;
                default:
                    System.err.println("Unknown argument: " + args[i]);
                    System.exit(1);
            }
        }

        System.out.println("Checking args:\n");

        if (createContract) {
            Path contractPath = Paths.get("redtoken/bin/NFTCreator.bin");
            AbstractMap.Entry entry = SmartContractHandler.initContract(operatorAc,contractPath);
            System.out.println("contract id: " + entry.getKey() + " new NFT token id: " + entry.getValue());
            writeToFile("contract.txt", "contract id: " + entry.getKey() + " new NFT token id: " + entry.getValue());
            // debug this, might work, might not
            contract = ContractId.fromString(entry.getKey().toString());
            tokenserial = TokenId.fromString(entry.getValue().toString());

        }

        if (createSuper > 0) {
            System.out.println("creating accounts: " +  createSuper + "accounts");
            for (int i = 0; i < createSuper; i++) {
                // create account
                AccountId newAcc = operatorAc.createAccount(10, PublicKey.fromString("302a300506032b65700321001b261bb90eb657644895a154e58e833010032673c37ff83cd993ba2048539e83"));
                System.out.println("\n\n --Account id = " + newAcc);
                writeToFile("SuperUser" + i + ".txt","\n\n --Account id = " + newAcc);
                // Create NFT and add to account
                Admin admin = new Admin(operatorAc, topic, contract, tokenserial, "supermaker");
                JSONObject metadata = new JSONObject();
                metadata.put("dilithiumPublicKey", "25cfc4a81f670f85d60f3249a7f20c6dc2abfe7c4fd29f10cb10e1ac0aacc554cc31ff7f3b3044d9a2218dba80ea6c0eefa7670e45d2869850a09421528e297def18d52ab91a6e3aeaf7f3ffdc8ff15bd28d89684a02ac55003e5426646342532bcdba9654adf075233d4c4c21b6ce8f5b4ae76b1851201bf0794c5ef9a0c63d833e4ddf5d9f73bb2f195b99d7130a4aecb27f019ac26637f8d1cc67c94152033d906542c03a6273e5900e24341bd16039b164b754c04bf986b0d88b9cf51e726ae2041af35c3c8fdd99d72a11a17d235bcd9edac9bc89e76c2357a4ceaa765b055065653c641bf9649abdf18b13826be8a0b8dffa20edde917d9e6ff36a456d1f5ab176c9189e5e2a47513ae29a338222c4b48d6d75a52eeb367d7531a2b17fe2a5c7b14bfdde1a2cf203815343c4f2b44d3693fd76bfe66eda838a1763fc48559591cfea12e07226b37fa3517f9c42c6f755b8705a3792883d62fc352542d51e6faa08cdfe4b8d7b1f3d751c0c68a000d42f87bf122a2c4b2512428b76c2b5c27bfc2f82baeeac14edb3382aca50bfc8a4568efcd1e9b92c3d42b582768316a278ce75bfe2717e99a2df4c2d1a2ca01f76390c95dbe104bb30ebc916a96f646c7a64b8cb06bbf19d72c7cf72b6a9ae722f2bb12c14a802eedf424962247a6e17b1f2f01ad0d06b2d212e187fde8a16297f695d02dc16df410a2116c958a2840469df489dc43e97092b3c1539f9cbea1e034ef82c70673acb0d37f1c936aaa2d9450bf0b2815853d7f213c2311d02bf34c6b280d76bb3b08e80da48524217cfc4049723358933820ce32c0e5a3a59e6352744fe644cedca192c973d4d301d87e0af87359fa09ac8a22e2a1c2c9ced995c6dd2823b9c3a95f8d900ad44ea26eeb11a0ef7df480a8f0fee5458b65f3234c42388c025d39edbf3735bc2e68fbd8e7b545b7b92ff85669c6816cd1628931d90b8b5a3ccefe6123807f1692885cc667c8b2d414c3dfc3f8e782b24c5ecf314dbcc0b378e7f93d92646692ae780c9632346ef0c3a9563d4b4caa83f390db309cf6b5b222e45f3acb8ecf13b98261032d1195dce101372fff00c20005c22c194a71421b6dd4e7149c20d2bd6d293797a64032710a0d1f4fa398ebaaab0d583f32bec9719448b891b28ceec1e917346088017c5904a6084418496225b7e1ba0e9234d68dffa5f263024675e71ec013a3632be8a017dc333665dab386f67e7ac0f2e423306c47bb5fc2ab10ad9d07b43566aace769e786df16c360c03eea536dc9ba862d6fb0c42864c2073992a44ff807836024f7dc6ea81f89113d6d2f535f251d388f575e2fb2bd6772627514a37284f960076222b3ac9548888f8f5d1c5557db9166f31dcf43a4700decccb4b87d8ce135ace0aeb986d7b5220cc70eacadbe62c52d9d1ef9d8d6767e25ae9e40fe96dfb0aed095ab27c344efd86a752f9e44f42aa1aa308e4f4e14f9e2f917cf663169b2974969691e22dd05b323d0679874db23b629f6345d8d3bea462346d6a10a3257306defcb3f744891e7887c1877d0718dc99c387f7243223d670877784581a05a0c6ce45aacb8ea5b45cd3812c55e6aa977c9de090e884923a8d15bbc778270abc782adc5dbacd574b1abbc9f273290876d459a9483cb7ae9db7d7d873867d5314af6b23d86617553ad8c52b362f51f922e04bdb823cd88949861b5f49fe227c30ecb3b5615c4e0d1e637a46541aef912743194d3985fee111f7b397d01e1be803e16cbb91ac75dff69f92d18883f4c0dd5dd4321a5de514fd420263f89e5969fad7316411911e4f80f9741bbbb78e9fa02fcd95d25adbeb8f059a62f3b270a22a9e9c6c4d271ecb0bde792e7a26c45f6d8f4aaae447ca6e9b5eaec0f46ced190924895e4fa34f9917eb7bc4fc139eb267b43ea09b72ed650d0bd751a10cb0468514ad9182ec42bd8bcefd18e4b3effee58d4d8910ad19827c2ba55147a14302716d093ec1d1bb0c3ca44b184f2000dab8c365147469d892d8ff984a466c410a75a9519bdfec5c0400c7520c6ea739763a561c40141d2e3f96ea186112d23391aaf1d7640a0582e4e33c01740d7557ec3fb50aa556ef4afcb7a255d342169cf1dc214af77aba4abb9a8bca4f1bec8b739426fe90c5c897d6c7564a193c4a800f6037f0782cbb2cb5d09ce3048993e1634a3b9378451217d82965f3c64683f6fed9a15c4581bde42eac9a934bca529084928fd2bd7de5da7cee41bb79641cbc72a60e82279783526561c1bb67d8d5d12b07ddd0320c9f6182ebb115e2f1e7f0e6d39b678be7a0cde91693adf82633d2740cbe8cb9325dffd240d0eab66de5ec6d46b17a525c3f68099ca4fd056a1e24c14af079ea87248de2501b6ad0e310dbd392787be9cb03a99642f4b7bac7a89a46a91ba1e142eacab2217c628af8c188b12c67582d9ba1043e1def2d63a2bb127ef961029a45014951586e197d06483bb0ec1847e55013ac4c4706de52c9504acf3ca92058aa6bf0801065c9e56a76d34043f2c3e053037ee25263a59158d9280289dee939055edbc94e5fe086ce1b9f02c7b582f4c42ab94c2e4d758b7dcae5ec55a65c59db489d2d955c01669c8988533e0fd11dc6a05248cd00fd1ef6eb879c7c243322ae54856267037a523bad77eea4e228d5e2d3a2a454d4b186cda72c780a0bf4634f1c32ff1d2672fc0d8b708f68716e9361c0e74ad4b060fe103ce7d97830f376a82e2fee62799185df6fb6934e29085a49ffe6c7c616c9c3d5e31557d92782c89920b7f892a799aafe4d55b09e8641426565a056ca4a5777448261feb1cfd38d5872fc88a0c21424371ea8ee971c4570a50169f11c31a5a17a76881b1cc0a973007eae5ae431da977ac6f5810c1ccad2c98d502ffcda781fcff327a87b12efed091f91471b01a8f07ce35eb8972a2e9705378e23f034eb260905cb1b1c669d91150392497a67b68e936f195d9b951beb2b2796a0a96cb7075855b08e4c32b556cb0f65e269b1d011fbe232a1041935839516c9e11709a4d516944fead85f3c02c570d9c9441c3ed26fe347ede74a71a8087b73d1f185ab0b292d191128feb93933cb681cb7df2e73625e7596623a5128c74f0774d4449d1116c1a993f6c1c5ba79032661580df55bc50b7b271ea2a8cfd174c1c590c93585571214ba85aae2d75ef6c37c00b6f3351fd945996cc4e885eff914381114597b63c703887b4e606c82946dab64b1e284b7ff710eb7f21881a9095cf91d6865e44f8021c1f85e58f8ceae52b2af62175dc2ffe23bfa7e26872c50209b74aa7eef928ff7b98e3c3acd827eac03ba17beec6dfbfcda64fbd3256abd88cad4b790904dc8e0235c718fe8d04dbf15dabc8153248f03ac5973a3923d52ce63ce9f599fec5e2eb78346cfe3c08ba9e429452dc24686857aa1aa3bacc3d0bb4c3e021c8870300fe6b6a81283ea9ea0e70eccab08aa5064ca0a15176b9954565ef391baba68889be8db5e8c57807a27713d86b26edcb9634a5ac8ef7319112a1e56dae51158535e9664461dfe734daf13cdc0e031d46034a3254cbab2cc71d79f41d36c95ab89ac367222e6d0e34e78b89eae05dcee5e1aeafea289ec45b26ef78b77c826bdbd61cba2c90b5373c2c0088951225c23de2");
                metadata.put("kyberPublicKey", "");
                Long nftname = SmartContractHandler.mintToken(operatorAc, contract, tokenserial,FileHandler.receiveMetadata("super",operatorAc, newAcc,metadata), newAcc);
                System.out.println("account created and NFT added to account, tokenid: " + nftname);
                MainframeSimulator.updateFile(newAcc);
            }
        }

        if (createTopic) {
            Topic newTopic = new Topic(operatorAc);
            System.out.println("topic id: " + newTopic.getTopicId() + "\n\n --topic key= " + newTopic.getTopicKey());
            writeToFile("topic.txt", "topic id: " + newTopic.getTopicId() + "\n\n --topic key= " + newTopic.getTopicKey());
            topic = newTopic;
        }


        //Server topicHandler = new Server(operatorAc, topic);
        //topicHandler.run();

        //topic.listen(operatorAc);
        System.out.println("Entering loop:\n");
        //creates instance of server class, and runs it.
        Server backend = new Server(operatorAc,topic);
        backend.addContract(contract);
        backend.run();

        while (true) {
            try{Thread.sleep(1000);} catch (InterruptedException e){break;}
        }


        //simple send and receive loop:
/*
        int i = 1;

        while (true) {
            if (topic.msgBuffer.peek() != null) {

                //System.out.println("new message: " + new String(topic.msgBuffer.poll().contents, StandardCharsets.UTF_8) + "\n");
            } else {
                //System.out.println("message number " + i + "\n");
                topic.sendMessage(operatorAc, "message number " + i);
                i++;
            }

            Thread.sleep(100); // prevent CPU spin
        }

*/
    }

    private void writeToFile(String name, String data) {
        try (FileWriter writer = new FileWriter(name)) {
            writer.write(data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
