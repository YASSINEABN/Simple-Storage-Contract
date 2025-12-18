package org.example;

import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.gas.ContractGasProvider;
import org.web3j.tx.gas.StaticGasProvider;
import org.web3j.utils.Convert;

import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Java application to deploy the SimpleStorage smart contract
 */
public class StorageDeployer {
    
    // Use one of the private keys from Ganache
    private static final String PRIVATE_KEY = "386628371cfb719d0f403aa181cfa66bf862b883c972895c40698b9283cd2399"; // First Ganache account
    private static final String NODE_URL = "http://localhost:8545"; // Local Ganache or change to Infura/other provider URL
    
    public static void main(String[] args) {
        try {
            // Connect to Ethereum node
            Web3j web3j = Web3j.build(new HttpService(NODE_URL));
            String clientVersion = web3j.web3ClientVersion().send().getWeb3ClientVersion();
            System.out.println("Connected to Ethereum client: " + clientVersion);
            
            // Load credentials from private key
            Credentials credentials = Credentials.create(PRIVATE_KEY);
            System.out.println("Using address: " + credentials.getAddress());
            
            // Set up gas provider with lower gas limits
            ContractGasProvider gasProvider = new StaticGasProvider(
                BigInteger.valueOf(20_000_000_000L), // 20 Gwei
                BigInteger.valueOf(2_000_000L)       // Gas Limit
            );
            
            // Deploy the contract
            System.out.println("Deploying SimpleStorage contract...");
            SimpleStorage storage = SimpleStorage.deploy(web3j, credentials, gasProvider).send();
            
            System.out.println("Contract deployed to address: " + storage.getContractAddress());
            
            // Save the contract address to a file for the frontend
            Files.write(Paths.get("contract-address.txt"), storage.getContractAddress().getBytes());
            System.out.println("Contract address saved to contract-address.txt");
            
            // Test the contract
            System.out.println("Setting value to 42...");
            TransactionReceipt receipt = storage.set(BigInteger.valueOf(42)).send();
            System.out.println("Transaction hash: " + receipt.getTransactionHash());
            
            BigInteger value = storage.get().send();
            System.out.println("Stored value: " + value);
            
            web3j.shutdown();
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
