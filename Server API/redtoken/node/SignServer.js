import express from "express";
import bodyParser from "body-parser";
import { ml_dsa87 } from "@noble/post-quantum/ml-dsa";
import { utf8ToBytes } from '@noble/post-quantum/utils';



const app = express();
app.use(bodyParser.json({ limit: "1mb" }));

// Verifying endpoint - used to verify Dilitium signatures of topic messages, created and accessed by MainFrameSimulator class 
app.post("/verify", async (req, res) => {
  const { messageHex, signatureHex, publicKeyHex } = req.body;
  try {
    const msg = Buffer.from(messageHex,"hex").toString()
    console.log(msg)
    const message = utf8ToBytes(Buffer.from(messageHex,"hex").toString())
    const signature = new Uint8Array(Buffer.from(signatureHex, "hex"));
    const publicKey = new Uint8Array(Buffer.from(publicKeyHex, "hex"));

    const result = ml_dsa87.verify(publicKey,message,signature);
    if (result) {
      console.log("Everything looks great :)")
    } 
    res.json({ valid: result });
  } catch (err) {
    res.status(400).json({ error: "Verification failed", details: err.message });
  }
});

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log(`Noble Dilithium signer server running on port ${PORT}`);
});

process.on('SIGTERM', () => {
  console.log("Node.js: graceful shutdown...");
  process.exit(0);
});
