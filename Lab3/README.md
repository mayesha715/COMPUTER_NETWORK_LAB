# CSE 3111 Lab 3 - ATM <-> Bank, exactly-once withdrawal

## Run
    javac *.java
    java BankServer [port]            # server device  (type "shutdown" to stop)
    java ATMClient <server-ip>[:port] # ATM device
Test cards: 1234567890 / PIN 1111 (balance 5000),  9876543210 / PIN 2222 (balance 300)
Delete bank_data.txt to reset the bank.

## What the user sees
Menu: 1) Check balance  2) Withdraw  0) Exit.
Lost messages, retries, duplicates and server crashes are handled silently inside
ATMConnection (client) and ClientHandler/BankStore (server).

## Modules
Protocol (messages) | Account | TransactionLog (txnId -> saved response)
BankStore (accounts + log, atomic withdraw, saved to bank_data.txt)
FaultInjector (optional dev switch) | ClientHandler (thread per ATM)
BankServer (accept loop) | ATMConnection (txnId, timeout, retry, reconnect, ACK) | ATMClient (menu)

## Protocol
AUTH:<card>:<pin> -> AUTH_OK | AUTH_FAIL
BALANCE_REQ -> BALANCE_RES:<amount>
WITHDRAW:<txnId>:<amount> -> WITHDRAW_OK:<txnId>:<newBal> | INSUFFICIENT_FUNDS:<txnId>:<bal>
ACK:<txnId>   (ATM -> Bank)        Exit -> BYE

## Optional: showing the instructor that failures are handled (not visible to users)
    java -Dbank.fault=DROP_RESPONSE BankServer     # bank "loses" its first reply
    java -Dbank.fault=CRASH_BEFORE  BankServer     # handler dies before executing
    java -Dbank.fault=CRASH_AFTER   BankServer     # handler dies after executing, before replying
    java -Datm.fault=DROP_REQUEST   ATMClient <ip> # ATM's first withdraw request is lost
    java -Datm.fault=DROP_ACK       ATMClient <ip> # ATM's first ACK is lost
    java -Dtrace=true               ATMClient <ip> # show protocol messages / retries
Each fires once. The balance still changes exactly once.

## Termination conditions
Client: choose 0 -> sends "Exit" -> Bank replies BYE -> socket closes.
Handler thread: ends on Exit, disconnect, or crash. Server: type "shutdown".
