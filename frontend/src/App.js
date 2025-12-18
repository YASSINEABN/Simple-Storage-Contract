import React, { useState, useEffect } from 'react';
import { ethers } from 'ethers';
import SimpleStorageABI from './SimpleStorageABI.json';

function App() {
  const [account, setAccount] = useState('');
  const [provider, setProvider] = useState(null);
  const [signer, setSigner] = useState(null);
  const [contract, setContract] = useState(null);
  const [value, setValue] = useState(0);
  const [newValue, setNewValue] = useState('');
  const [owner, setOwner] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [initLoading, setInitLoading] = useState(true); // Add loading state for initialization
  const [error, setError] = useState('');
  const [txHistory, setTxHistory] = useState([]);

  // Contract address - deployed via Java on Ganache
  const contractAddress = '0xb5102b678175c0f320b526e5af5219c25b529ea2'; // New BasicStorage contract address deployed on fresh Ganache instance

  // Log detailed error information for debugging
  useEffect(() => {
    if (error) {
      console.error('App Error State:', error);
    }
  }, [error]);

  useEffect(() => {
    const init = async () => {
      setInitLoading(true); // Start loading
      
      // Check if MetaMask is installed
      if (window.ethereum) {
        try {
          console.log('MetaMask detected, attempting to connect...');
          // Request account access
          const accounts = await window.ethereum.request({ method: 'eth_requestAccounts' });
          setAccount(accounts[0] || '');
          console.log('Connected to account:', accounts[0]);

          // Create provider and signer
          const provider = new ethers.providers.Web3Provider(window.ethereum);
          setProvider(provider);
          
          // Check if we're on the right network (Ganache)
          const network = await provider.getNetwork();
          console.log('Connected network:', network);
          
          // Ganache has chainId 1337 or undefined
          if (network.chainId !== 1337 && network.chainId !== 0 && network.chainId !== undefined) {
            setError(`Wrong network detected: ${network.name} (ChainID: ${network.chainId}). Please connect to Ganache in MetaMask.`);
            setInitLoading(false);
            return;
          }
          
          const signer = provider.getSigner();
          setSigner(signer);

          // Create contract instance
          try {
            const contract = new ethers.Contract(contractAddress, SimpleStorageABI, signer);
            setContract(contract);

            // Get current value (no owner in simplified ABI)
            try {
              console.log('Attempting to call contract.get()');
              const value = await contract.get();
              console.log('Value received:', value);
              setValue(value ? value.toString() : '0');
            } catch (err) {
              console.error('Error getting contract data:', err);
              setError('Could not read contract data. The contract may not be deployed correctly at this address.');
            }
          } catch (err) {
            console.error('Error creating contract instance:', err);
            setError('Failed to connect to the smart contract. Please check the contract address and ABI.');
          }

          // Setup event listeners for account changes
          window.ethereum.on('accountsChanged', (accounts) => {
            setAccount(accounts[0]);
          });

        } catch (error) {
          console.error('Error initializing dApp:', error);
          setError('Failed to connect to Ethereum network');
        } finally {
          setInitLoading(false); // End loading regardless of success/error
        }
      } else {
        setError('Please install MetaMask to use this dApp');
        setInitLoading(false); // End loading if no MetaMask
      }
    };

    init();

    return () => {
      // Clean up event listeners
      if (window.ethereum) {
        window.ethereum.removeAllListeners();
      }
    };
  }, []);

  const handleSetValue = async (e) => {
    e.preventDefault();
    
    if (!newValue) {
      setError('Please provide a value');
      return;
    }

    if (!contract) {
      setError('Contract not initialized. Please make sure you are connected to the correct network.');
      return;
    }

    try {
      setIsLoading(true);
      setError('');
      
      console.log('Calling contract.set() with value:', newValue);
      
      // Send set transaction - BasicStorage contract has parameter named 'x'
      const tx = await contract.set(newValue);
      console.log('Transaction sent:', tx);
      
      // Add to transactions list
      const txItem = { 
        hash: tx.hash || 'unknown',
        value: newValue,
        timestamp: new Date().toLocaleString(),
        pending: true
      };
      
      setTxHistory(prev => [txItem, ...prev]);
      
      // Wait for transaction to be mined
      console.log('Waiting for transaction to be mined...');
      await tx.wait();
      console.log('Transaction mined!');
      
      // Update transactions list to mark as confirmed
      setTxHistory(prevHistory => prevHistory.map(t => 
        (t.hash === tx.hash) ? { ...t, pending: false } : t
      ));
      
      // Update value
      try {
        console.log('Getting updated value...');
        const updatedValue = await contract.get();
        console.log('New value:', updatedValue);
        setValue(updatedValue ? updatedValue.toString() : '0');
      } catch (valueError) {
        console.error('Error getting updated value:', valueError);
      }
      
      // Clear form
      setNewValue('');
      
    } catch (error) {
      console.error('Set value error:', error);
      
      // Extract a more useful error message if possible
      let errorMessage = 'Transaction failed.';
      if (error.message) {
        errorMessage += ' Error: ' + error.message;
      } else if (error.reason) {
        errorMessage += ' Reason: ' + error.reason;
      }
      
      setError(errorMessage);
    } finally {
      setIsLoading(false);
    }
  };

  const formatAddress = (address) => {
    if (!address) return '';
    return `${address.substring(0, 6)}...${address.substring(address.length - 4)}`;
  };

  // Show loading indicator during initialization
  if (initLoading) {
    return (
      <div className="container">
        <h1>Loading DApp...</h1>
        <p>Connecting to the Ethereum network and smart contract...</p>
      </div>
    );
  }
  
  return (
    <div className="container">
      <div className="header">
        <h1>Simple Storage Contract</h1>
        {window.ethereum ? (
          account ? (
            <div>Connected: {formatAddress(account)}</div>
          ) : (
            <button className="button" onClick={() => window.ethereum.request({ method: 'eth_requestAccounts' }).catch(err => {
              console.error('MetaMask connection error:', err);
              setError('Could not connect to MetaMask. Please check if it is unlocked.');
            })}>
              Connect Wallet
            </button>
          )
        ) : (
          <div style={{ color: 'red' }}>
            MetaMask not detected. Please install MetaMask to use this application.
          </div>
        )}
      </div>

      {error && <div style={{ color: 'red', marginBottom: '20px' }}>{error}</div>}

      <div className="card">
        <h2>Contract Info</h2>
        <p><strong>Contract Address:</strong> {formatAddress(contractAddress)}</p>
        <p><strong>Current Value:</strong> {value !== null && value !== undefined ? value : 'Not available'}</p>
        {error && <p style={{ color: 'red' }}>{error}</p>}
      </div>

      <div className="card">
        <h2>Set New Value</h2>
        <form onSubmit={handleSetValue}>
          <div>
            <label htmlFor="value">New Value:</label>
            <input
              id="value"
              type="number"
              value={newValue}
              onChange={(e) => setNewValue(e.target.value)}
              placeholder="Enter a number"
            />
          </div>
          
          <button 
            type="submit" 
            className="button"
            disabled={isLoading || !account}
          >
            {isLoading ? 'Processing...' : 'Set Value'}
          </button>
        </form>
      </div>

      <div className="transaction-history">
        <h2>Transaction History</h2>
        {txHistory.length === 0 ? (
          <p>No transactions yet</p>
        ) : (
          <ul>
            {txHistory.map((tx, index) => (
              <li key={index} className="card">
                <p><strong>Tx Hash:</strong> {formatAddress(tx.hash)}</p>
                <p><strong>Value Set:</strong> {tx.value}</p>
                <p><strong>Time:</strong> {tx.timestamp}</p>
                <p><strong>Status:</strong> {tx.pending ? 'Pending' : 'Confirmed'}</p>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}

export default App;
