package org.example;

import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthCall;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.core.methods.response.Web3ClientVersion;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.ContractGasProvider;
import org.web3j.tx.gas.StaticGasProvider;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;

public class SimpleDeployer {

    private static final String GANACHE_URL = "http://localhost:8545";
    private static final String PRIVATE_KEY = "9691695e2d2c7c2e31b292f2c59216c06d9edecc550c6e46fd69a724484c5078"; // First account from new Ganache instance
    
    // BasicStorage contract bytecode (compiled from the Solidity code)
    private static final String CONTRACT_BINARY = "608060405234801561001057600080fd5b5060df8061001f6000396000f3fe6080604052348015600f57600080fd5b506004361060325760003560e01c806360fe47b11460375780636d4ce63c146053575b600080fd5b605160048036036020811015604b57600080fd5b5035606b565b005b60596070565b60408051918252519081900360200190f35b600055565b6000549056fea2646970667358221220c27d0887072427bb803d5372586d59cac8d989c9c18270fab8757f596a5863a164736f6c63430006000033";
    
    public static void main(String[] args) {
        try {
            // Connect to Ganache
            Web3j web3j = Web3j.build(new HttpService(GANACHE_URL));
            Web3ClientVersion clientVersion = web3j.web3ClientVersion().send();
            System.out.println("Connected to Ethereum client: " + clientVersion.getWeb3ClientVersion());
            
            // Set up credentials and transaction manager
            Credentials credentials = Credentials.create(PRIVATE_KEY);
            System.out.println("Using address: " + credentials.getAddress());
            
            TransactionManager transactionManager = new RawTransactionManager(
                web3j, credentials, 1337 // chainId (Ganache default)
            );
            
            // Set up gas provider
            ContractGasProvider gasProvider = new StaticGasProvider(
                BigInteger.valueOf(20_000_000_000L), // 20 Gwei
                BigInteger.valueOf(2_000_000L)      // 2 million gas
            );
            
            // Get the current nonce for the account
            BigInteger nonce = web3j.ethGetTransactionCount(
                credentials.getAddress(), DefaultBlockParameterName.LATEST).send().getTransactionCount();
            System.out.println("Current nonce: " + nonce);
            
            // Deploy contract
            System.out.println("Deploying BasicStorage contract...");
            EthSendTransaction ethSendTransaction = web3j.ethSendTransaction(
                Transaction.createContractTransaction(
                    credentials.getAddress(),
                    nonce, // use the correct nonce
                    gasProvider.getGasPrice(),
                    gasProvider.getGasLimit(),
                    BigInteger.ZERO, // value
                    CONTRACT_BINARY  // contract binary
                )
            ).send();
            
            if (ethSendTransaction.hasError()) {
                throw new RuntimeException("Error deploying contract: " + ethSendTransaction.getError().getMessage());
            }
            
            String txHash = ethSendTransaction.getTransactionHash();
            System.out.println("Contract deployment transaction hash: " + txHash);
            
            // Wait for transaction receipt
            TransactionReceipt receipt = null;
            while (receipt == null) {
                System.out.println("Waiting for transaction to be mined...");
                Thread.sleep(1000);
                receipt = web3j.ethGetTransactionReceipt(txHash).send().getTransactionReceipt().orElse(null);
            }
            
            String contractAddress = receipt.getContractAddress();
            System.out.println("Contract deployed to address: " + contractAddress);
            
            // Save the contract address to a file
            Files.write(Paths.get("contract-address.txt"), contractAddress.getBytes());
            System.out.println("Contract address saved to contract-address.txt");
            
            // Increment the nonce for the next transaction
            nonce = nonce.add(BigInteger.ONE);
            System.out.println("New nonce for set transaction: " + nonce);
            
            // Set a value in the contract
            System.out.println("Setting value to 42...");
            Function setFunction = new Function(
                "set", 
                Arrays.<Type>asList(new Uint256(BigInteger.valueOf(42))),
                Collections.emptyList());
                
            String encodedFunction = FunctionEncoder.encode(setFunction);
            EthSendTransaction setTx = web3j.ethSendTransaction(
                Transaction.createFunctionCallTransaction(
                    credentials.getAddress(),
                    nonce, // use incremented nonce
                    gasProvider.getGasPrice(),
                    gasProvider.getGasLimit(),
                    contractAddress,
                    encodedFunction
                )
            ).send();
            
            if (setTx.hasError()) {
                throw new RuntimeException("Error calling set function: " + setTx.getError().getMessage());
            }
            
            // Wait for transaction receipt
            TransactionReceipt setReceipt = null;
            while (setReceipt == null) {
                System.out.println("Waiting for set transaction to be mined...");
                Thread.sleep(1000);
                setReceipt = web3j.ethGetTransactionReceipt(setTx.getTransactionHash()).send().getTransactionReceipt().orElse(null);
            }
            
            // Get the value from the contract
            Function getFunction = new Function(
                "get", 
                Collections.<Type>emptyList(),
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}));
                
            String encodedGetFunction = FunctionEncoder.encode(getFunction);
            EthCall ethCall = web3j.ethCall(
                Transaction.createEthCallTransaction(
                    credentials.getAddress(),
                    contractAddress,
                    encodedGetFunction
                ),
                DefaultBlockParameterName.LATEST
            ).send();
            
            if (ethCall.hasError()) {
                throw new RuntimeException("Error calling get function: " + ethCall.getError().getMessage());
            }
            
            BigInteger value = new BigInteger(Numeric.cleanHexPrefix(ethCall.getValue()), 16);
            System.out.println("Stored value: " + value);
            
            // Print the ABI for the frontend
            System.out.println("\nUse this ABI in your frontend's SimpleStorageABI.json:");
            System.out.println("[");
            System.out.println("  {");
            System.out.println("    \"constant\": true,");
            System.out.println("    \"inputs\": [],");
            System.out.println("    \"name\": \"get\",");
            System.out.println("    \"outputs\": [{\"name\": \"\", \"type\": \"uint256\"}],");
            System.out.println("    \"payable\": false,");
            System.out.println("    \"stateMutability\": \"view\",");
            System.out.println("    \"type\": \"function\"");
            System.out.println("  },");
            System.out.println("  {");
            System.out.println("    \"constant\": false,");
            System.out.println("    \"inputs\": [{\"name\": \"x\", \"type\": \"uint256\"}],");
            System.out.println("    \"name\": \"set\",");
            System.out.println("    \"outputs\": [],");
            System.out.println("    \"payable\": false,");
            System.out.println("    \"stateMutability\": \"nonpayable\",");
            System.out.println("    \"type\": \"function\"");
            System.out.println("  },");
            System.out.println("  {");
            System.out.println("    \"constant\": true,");
            System.out.println("    \"inputs\": [],");
            System.out.println("    \"name\": \"storedData\",");
            System.out.println("    \"outputs\": [{\"name\": \"\", \"type\": \"uint256\"}],");
            System.out.println("    \"payable\": false,");
            System.out.println("    \"stateMutability\": \"view\",");
            System.out.println("    \"type\": \"function\"");
            System.out.println("  }");
            System.out.println("]");
            
            web3j.shutdown();
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
