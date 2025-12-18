package org.example;

import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.RemoteCall;
import org.web3j.protocol.core.RemoteFunctionCall;
import org.web3j.protocol.core.methods.response.TransactionReceipt;
import org.web3j.tx.Contract;
import org.web3j.tx.TransactionManager;
import org.web3j.tx.gas.ContractGasProvider;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Collections;

/**
 * Java wrapper for the SimpleStorage contract
 */
public class SimpleStorage extends Contract {
    
    // This is the binary code of the contract
    private static final String BINARY = "608060405234801561001057600080fd5b50600080546001600160a01b03191633179055610132806100326000396000f3fe6080604052348015600f57600080fd5b506004361060325760003560e01c806360fe47b11460375780636d4ce63c146049575b600080fd5b60476042366004609f565b6053565b005b60005460405190815260200160405180910390f35b600081905560405181815233907f68b320164db288c21042a5573e2c528bc85e02b690f872d129a30d998ed98c2990602001604080518083038152919092905050a250565b60006020828403121560af57600080fd5b503591905056fea26469706673582212202b5394d4887c4cd1f5fed0ad254516e34ddbc99e756ec731b8583aa1a193473264736f6c634300080e0033";
    
    public static final String FUNC_GET = "get";
    public static final String FUNC_SET = "set";
    
    protected SimpleStorage(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, credentials, contractGasProvider);
    }
    
    protected SimpleStorage(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, transactionManager, contractGasProvider);
    }
    
    public RemoteFunctionCall<BigInteger> get() {
        final Function function = new Function(
                FUNC_GET,
                Collections.emptyList(),
                Arrays.asList(new TypeReference<Uint256>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }
    
    public RemoteFunctionCall<TransactionReceipt> set(BigInteger value) {
        final Function function = new Function(
                FUNC_SET,
                Arrays.asList(new Uint256(value)),
                Collections.emptyList());
        return executeRemoteCallTransaction(function);
    }
    
    public static RemoteCall<SimpleStorage> deploy(Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        return deployRemoteCall(
                SimpleStorage.class,
                web3j,
                credentials,
                contractGasProvider,
                BINARY,
                "");
    }
    
    public static SimpleStorage load(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        return new SimpleStorage(contractAddress, web3j, credentials, contractGasProvider);
    }
}
