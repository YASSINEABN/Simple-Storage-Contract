# Simple Blockchain Project

A simple blockchain project with a Solidity smart contract deployed using Java and a React frontend. This project demonstrates how to create, deploy, and interact with a simple contract on the Ethereum blockchain.

## Project Structure
- `/contracts` - Contains the Solidity smart contract
- `/java` - Contains Java code for deploying the smart contract
- `/frontend` - Contains the React frontend application

## Smart Contract Details

The project includes two contracts:

### SimpleToken.sol (Original Contract)
A ERC20-like token with features like:
- Token name, symbol, and decimal configuration
- Minting new tokens
- Transferring tokens between accounts
- Token allowances and delegation

### SimpleStorage.sol (Current Implementation)
A simple storage contract that demonstrates basic blockchain interactions:
- Store and retrieve numeric values
- Track contract owner
- Emit events when values change

## Technologies Used
- **Solidity (v0.8.0+)** - For writing the smart contract
- **Web3j (v4.9.4)** - Java library for interacting with Ethereum
- **Java (v11+)** - For contract deployment
- **Gradle** - Build tool for Java
- **React** - Frontend framework
- **Ethers.js** - JavaScript library for interacting with the Ethereum blockchain
- **MetaMask** - Browser extension for interacting with Ethereum dApps

## Setup and Installation

### Prerequisites
- Node.js and npm installed
- Java 11 or higher installed
- Gradle installed
- MetaMask browser extension installed
- Access to an Ethereum node or test network (Ganache recommended for development)

### Setting Up the Development Environment

#### 1. Clone the Repository
```bash
git clone [repository URL]
cd blockchain_project
```

#### 2. Smart Contract Preparation
The Solidity contract `SimpleToken.sol` is ready to deploy.

#### 3. Java Deployment Setup
```bash
cd java
# If needed, replace YOUR_PRIVATE_KEY in TokenDeployer.java with your actual private key
# Update NODE_URL in TokenDeployer.java if not using localhost:8545

# Build the project
gradle build
```

#### 4. Frontend Setup
```bash
cd ../frontend
npm install
```

## Contract Deployment Process

### 1. Start Your Blockchain Node
For local development, start Ganache with higher gas limits:
```bash
ganache-cli --gasLimit=10000000
```

### 2. Deploy the Contract Using Java
```bash
cd java
gradle run
```

This will:
- Connect to the specified Ethereum node
- Deploy the SimpleStorage contract
- Output the deployed contract address
- Save the contract address to contract-address.txt

**Note**: If you encounter "invalid JUMP" errors, this is likely due to bytecode compatibility issues between Solidity and the EVM version in Ganache. See `DEPLOYMENT.md` for alternative deployment options using Remix IDE or Hardhat.

### 3. Update Frontend with Contract Address
Copy the contract address from the Java output and update it in:
```javascript
// frontend/src/App.js
const contractAddress = '0x5FbDB2315678afecb367f032d93F642f64180aa3'; // Replace with your deployed address
```

### 4. Start the Frontend Application
```bash
cd ../frontend
npm start
```

The application will be available at http://localhost:3000

## Using the DApp

1. **Connect Wallet**
   - Click "Connect Wallet" to connect your MetaMask wallet

2. **View Contract Info**
   - View the current stored value
   - See contract owner address

3. **Set New Value**
   - Enter a new numeric value
   - Click "Set Value"
   - Approve the transaction in MetaMask

4. **View Transaction History**
   - All your value update transactions will be displayed in the Transaction History section

## Security Considerations

- **Private Keys**: Never commit private keys to repositories
- **Access Control**: The contract has minimal access control; in production, add proper role-based controls
- **Test Networks**: Always test on testnets before deploying to mainnet

## Extending the Project

1. **Add More Token Features**
   - Token burning
   - Time-locked transfers
   - Governance features

2. **Improve Frontend**
   - Add token minting interface (for authorized accounts)
   - Implement transaction filtering
   - Add detailed token analytics

3. **Enhanced Security**
   - Add multi-signature functionality
   - Implement OpenZeppelin security standards
