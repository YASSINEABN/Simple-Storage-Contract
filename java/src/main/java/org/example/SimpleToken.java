package org.example;

import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.abi.datatypes.generated.Uint8;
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
import java.util.List;

/**
 * Java wrapper for the SimpleToken contract
 */
public class SimpleToken extends Contract {

    private static final String BINARY = "608060405234801561001057600080fd5b5060405161072a38038061072a8339810160408190526100319161010d565b82826002908051906020019061004792919061006c565b5080516100609060039060208401906100fd565b50505050610210565b8280546100789061019a565b90600052602060002090601f01602090048101928261009a57600085556100e0565b82601f106100b357805160ff19168380011785556100e0565b828001600101855582156100e0579182015b828111156100e05782518255916020019190600101906100c5565b506100ec9291506100fe565b5090565b5b808211156100ec57600081556001016100ff565b60008060006060848603121561012257600080fd5b83516001600160401b038082111561013957600080fd5b818601915086601f83011261014d57600080fd5b81518181111561015f5761015f6101f4565b604051601f8201601f19908116603f0116810190838211818310171561018757610187610194565b81604052828152888684870101111561019e57600080fd5b600093505b828410156101c057848401860151818501870152928501926101a3565b82841115610217578385840186015287850152505b94505050505092915050565b634e487b7160e01b600052604160045260246000fd5b60006020601f8301049050919050565b600181811c908216806101ae57607f821691505b602082108103610214577f4e487b7160e01b600052602260045260246000fd5b50919050565b61050b806101e56000396000f3fe608060405234801561001057600080fd5b50600436106100415760003560e01c8063313ce56714610046578063a9059cbb14610064578063dd62ed3e14610077575b600080fd5b61004e60045481565b60405160ff909116815260200160405180910390f35b6100776100723660046103f5565b610098565b005b6100886100853660046103c3565b61015d565b604051908152602001610055565b6000826100a557506101de565b600160a060020a0384166100d1576040516308c379a000000000000000000000000000000000000000000000000000000000815260040160405180910390fd5b600160a060020a03841660008181526001602090815260408083208054869003905590849052819052902080548301905560405183815282907fa9059cbb00000000000000000000000000000000000000000000000000000000908490602001610139565b60405180910390a350600161015992507f000000000000000000000000000000000000000000000000000000000000000091505083565b90505b9392505050565b600160a060020a039182166000908152602081815260408083209390941682526001909201909152205490565b634e487b7160e01b600052604160045260246000fd5b600082601f8301126101ac57600080fd5b813567ffffffffffffffff808211156101c7576101c7610185565b604051601f8301601f19908116603f011681019082821181831017156101ef576101ef610185565b8160405283815286602085880101111561020857600080fd5b836020870160208301376000602085830101528094505050505092915050565b600060208284031215610238605f610483565b60005b6001811015610499576004810135916020830135918301919091528201610247565b505050565b80358015158114610254575b5050565b600060208284031215610265565b61026e8261024a565b9392505050565b600082601f83011261028557600080fd5b8135602067ffffffffffffffff8211156102a1576102a1610185565b8160051b6102b082820161023b565b92835284810182019282810190878511156102ca57600080fd5b83870191505b848210156103b8578235858111156102ea5760008081fd5b83016040601f19601f840116830101111561030557600080fd5b61031360408261024a565b81358152603f198501358381111561032b5760008081fd5b850160c081028401011115610340576102ea565b61034f81850160c0610238565b815260408501358015158114610368576102ea565b8060408401525060608501356103818161047b565b8060608401525060808501358015158114610399575b505061017840840152825291840191908401906102d0565b50505050565b6000602082840312156103d557600080fd5b813561015981610470565b803561026981610470565b6000806040838503121561040857600080fd5b823567ffffffffffffffff81111561041f57600080fd5b61042b8582860161019b565b9250506020838101356103755761015981610470565b600060208284031215610452575b6000805461046781610488565b825460ff16825260ff161515602082015292915050565b6104798161047b565b50565b6001600160a060020a038116610479565b600061015c565b60006104a381610483565b905085156104d657610264604051929160008152602081016020830152604080840152606080850152608060a0860152565b60043560000361026457600080fd600080fd5b60006102a1808a358a358a358a358a358a358a358a358a610460565b8035825260010192915050505b5b50509291505056fea2646970667358221220eff6dbbd9f47108f984cb70c5ca97a16bb9f3153cd601adbf1ce318cef71a7ad64736f6c634300080e0033";

    public static final String FUNC_NAME = "name";
    public static final String FUNC_SYMBOL = "symbol";
    public static final String FUNC_DECIMALS = "decimals";
    public static final String FUNC_TOTAL_SUPPLY = "totalSupply";
    public static final String FUNC_BALANCE_OF = "balanceOf";
    public static final String FUNC_TRANSFER = "transfer";
    public static final String FUNC_APPROVE = "approve";
    public static final String FUNC_ALLOWANCE = "allowance";
    public static final String FUNC_TRANSFER_FROM = "transferFrom";
    public static final String FUNC_MINT = "mint";

    protected SimpleToken(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, credentials, contractGasProvider);
    }

    protected SimpleToken(String contractAddress, Web3j web3j, TransactionManager transactionManager, ContractGasProvider contractGasProvider) {
        super(BINARY, contractAddress, web3j, transactionManager, contractGasProvider);
    }

    public RemoteFunctionCall<String> name() {
        final Function function = new Function(FUNC_NAME,
                Arrays.<Type>asList(),
                Arrays.<TypeReference<?>>asList(new TypeReference<Utf8String>() {}));
        return executeRemoteCallSingleValueReturn(function, String.class);
    }

    public RemoteFunctionCall<String> symbol() {
        final Function function = new Function(FUNC_SYMBOL,
                Arrays.<Type>asList(),
                Arrays.<TypeReference<?>>asList(new TypeReference<Utf8String>() {}));
        return executeRemoteCallSingleValueReturn(function, String.class);
    }

    public RemoteFunctionCall<BigInteger> decimals() {
        final Function function = new Function(FUNC_DECIMALS,
                Arrays.<Type>asList(),
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint8>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }

    public RemoteFunctionCall<BigInteger> totalSupply() {
        final Function function = new Function(FUNC_TOTAL_SUPPLY,
                Arrays.<Type>asList(),
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }

    public RemoteFunctionCall<BigInteger> balanceOf(String owner) {
        final Function function = new Function(FUNC_BALANCE_OF,
                Arrays.<Type>asList(new Address(owner)),
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }

    public RemoteFunctionCall<TransactionReceipt> transfer(String to, BigInteger value) {
        final Function function = new Function(
                FUNC_TRANSFER,
                Arrays.<Type>asList(new Address(to), new Uint256(value)),
                Collections.emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> approve(String spender, BigInteger value) {
        final Function function = new Function(
                FUNC_APPROVE,
                Arrays.<Type>asList(new Address(spender), new Uint256(value)),
                Collections.emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<BigInteger> allowance(String owner, String spender) {
        final Function function = new Function(FUNC_ALLOWANCE,
                Arrays.<Type>asList(new Address(owner), new Address(spender)),
                Arrays.<TypeReference<?>>asList(new TypeReference<Uint256>() {}));
        return executeRemoteCallSingleValueReturn(function, BigInteger.class);
    }

    public RemoteFunctionCall<TransactionReceipt> transferFrom(String from, String to, BigInteger value) {
        final Function function = new Function(
                FUNC_TRANSFER_FROM,
                Arrays.<Type>asList(new Address(from), new Address(to), new Uint256(value)),
                Collections.emptyList());
        return executeRemoteCallTransaction(function);
    }

    public RemoteFunctionCall<TransactionReceipt> mint(String to, BigInteger amount) {
        final Function function = new Function(
                FUNC_MINT,
                Arrays.<Type>asList(new Address(to), new Uint256(amount)),
                Collections.emptyList());
        return executeRemoteCallTransaction(function);
    }

    public static String getBinary() {
        return BINARY;
    }

    public static RemoteCall<SimpleToken> deploy(
            Web3j web3j,
            Credentials credentials,
            ContractGasProvider contractGasProvider,
            String name,
            String symbol,
            BigInteger initialSupply) {
        String encodedConstructor = FunctionEncoder.encodeConstructor(
                Arrays.<Type>asList(
                        new Utf8String(name),
                        new Utf8String(symbol),
                        new Uint256(initialSupply)));
        return deployRemoteCall(
                SimpleToken.class,
                web3j,
                credentials,
                contractGasProvider,
                BINARY,
                encodedConstructor);
    }

    public static SimpleToken load(String contractAddress, Web3j web3j, Credentials credentials, ContractGasProvider contractGasProvider) {
        return new SimpleToken(contractAddress, web3j, credentials, contractGasProvider);
    }
}
