// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

/**
 * @title SimpleStorage
 * @dev A very basic contract to verify deployment works
 */
contract SimpleStorage {
    uint256 private value;
    address public owner;
    event ValueChanged(uint256 newValue);
    
    constructor() {
        owner = msg.sender;
    }
    
    function set(uint256 newValue) public {
        value = newValue;
        emit ValueChanged(newValue);
    }
    
    function get() public view returns (uint256) {
        return value;
    }
}
