# Alternative Deployment Method

Since we're encountering some bytecode compatibility issues with Ganache, here's an alternative approach using Remix IDE:

## Option 1: Deploy using Remix IDE (Recommended)

### Step 1: Prepare Remix IDE

1. **Open Remix IDE**: Go to [https://remix.ethereum.org/](https://remix.ethereum.org/)
2. **Create a Workspace**: Click "Create a new Workspace" and name it "SimpleStorage"

### Step 2: Create a SimpleStorage Contract

Create a new file called `SimpleStorage.sol` with this content:

```solidity
// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

contract SimpleStorage {
    uint256 private value;
    
    function set(uint256 newValue) public {
        value = newValue;
    }
    
    function get() public view returns (uint256) {
        return value;
    }
}
```

### Step 3: Compile the Contract

1. Click on the "Solidity Compiler" tab (second icon on the left)
2. Select compiler version 0.8.0
3. Click "Compile SimpleStorage.sol"
4. Make sure you see a green checkmark indicating successful compilation

### Step 4: Deploy the Contract

1. Click on the "Deploy & Run Transactions" tab (third icon on the left)
2. For **Environment**:
   - To use MetaMask with Ganache: Select "Injected Provider - MetaMask"
   - To use Remix's built-in simulator: Select "JavaScript VM"
3. Click "Deploy"
4. You should see the deployed contract appear under "Deployed Contracts"
5. **IMPORTANT**: Copy the contract address shown next to the contract name

### Step 5: Test the Contract in Remix

1. In the "Deployed Contracts" section, expand your SimpleStorage contract
2. You'll see buttons for the functions `set` and `get`
3. Test by entering a number (e.g., 42) next to the `set` button and click it
4. Then click `get` to verify the value was stored

### Step 6: Update Your Frontend

1. Open `/home/yaboulan/blockchain_project/frontend/src/App.js`
2. Update the contract address with the one from Remix:

```javascript
const contractAddress = '0xYourNewContractAddressFromRemix';
```

3. Make sure your ABI in `SimpleStorageABI.json` matches the functions in the deployed contract

7. **Start the frontend**:
   ```bash
   cd frontend
   npm install
   npm start
   ```

## Option 2: Using Hardhat (Alternative to Ganache)

If you want to continue using a programmatic approach:

1. **Install Hardhat**:
   ```bash
   npm install -g hardhat
   ```

2. **Create a Hardhat project**:
   ```bash
   mkdir hardhat-deployment
   cd hardhat-deployment
   npx hardhat init
   ```

3. **Add your contract** to the `contracts/` folder

4. **Create a deployment script** in `scripts/` folder

5. **Run the deployment**:
   ```bash
   npx hardhat run scripts/deploy.js --network localhost
   ```

These alternative methods provide more reliable deployment options than the current Java/Ganache setup we're using.
