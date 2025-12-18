package org.example;

import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.gas.ContractGasProvider;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.utils.Convert;

import java.io.File;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Java application to deploy the SimpleToken smart contract
 */
public class TokenDeployer {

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
            
            // Set up gas provider
            ContractGasProvider gasProvider = new DefaultGasProvider();
            
            // Deploy the contract
            System.out.println("Deploying SimpleToken contract...");
            
            // Deploy using manually created binary and contract wrapper
            String contractBinary = SimpleToken.getBinary();
            SimpleToken token = SimpleToken.deploy(
                    web3j,
                    credentials,
                    gasProvider,
                    "SimpleToken", // Token name
                    "STK",        // Token symbol
                    BigInteger.valueOf(1000000) // Initial supply (1 million tokens)
            ).send();
            
            System.out.println("Contract deployed to address: " + token.getContractAddress());
            
            // Save the contract address to a file for the frontend
            Files.write(Paths.get("contract-address.txt"), token.getContractAddress().getBytes());
            System.out.println("Contract address saved to contract-address.txt");
            
            // Check balance of deployer
            BigInteger balance = token.balanceOf(credentials.getAddress()).send();
            System.out.println("Deployer's token balance: " + Convert.fromWei(balance.toString(), Convert.Unit.ETHER) + " tokens");
            
            web3j.shutdown();
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
