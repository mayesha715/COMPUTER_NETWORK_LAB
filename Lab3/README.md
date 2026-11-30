# CSE 3111 Lab 3 - ATM <-> Bank, exactly-once withdrawal

## Run
    javac *.java
    java BankServer          # terminal 1   (type "shutdown" to stop)
    java ATMClient           # terminal 2 (open more terminals for more ATMs)
Test cards: 1234567890 / PIN 1111 (balance 5000),  9876543210 / PIN 2222 (balance 300)
Delete bank_data.txt to reset the bank.

## Modules
| # | File | One-line job |
|---|------|--------------|
| 1 | Protocol.java | message names, port, timeouts |
| 2 | Account.java | card, PIN, balance |
| 3 | TransactionLog.java | txnId -> saved response (duplicate detector) |
| 4 | BankStore.java | accounts + log, atomic withdraw, saves to bank_data.txt |
| 5 | FaultInjector.java | makes the server lose a reply or crash (for demo) |
| 6 | ClientHandler.java | one thread per ATM; runs the protocol; resends until ACK |
| 7 | BankServer.java | accept() loop, starts a ClientHandler per ATM |
| 8 | ATMConnection.java | ATM engine: txnId, timeout, retry, reconnect, ACK |
| 9 | ATMClient.java | menu / user interface |

## Protocol
AUTH:<card>:<pin> -> AUTH_OK | AUTH_FAIL
BALANCE_REQ -> BALANCE_RES:<amount>
WITHDRAW:<txnId>:<amount> -> WITHDRAW_OK:<txnId>:<newBal> | INSUFFICIENT_FUNDS:<txnId>:<bal>
ACK:<txnId>   (ATM -> Bank)
Exit -> BYE

## Termination conditions (for the report)
Client: user chooses 0 -> sends "Exit" -> Bank replies BYE -> both close the socket.
Handler thread: ends on Exit, on disconnect, or on a simulated crash.
Server: type "shutdown" in its console (stops accepting new ATMs).

## Running on two devices
1. Both devices on the same network (same Wi-Fi/LAN).
2. Server device: `javac *.java` then `java BankServer`. It prints its IP address(es).
3. If it can't connect, allow TCP port 6000 through the server's firewall.
4. Client device: `javac *.java` then `java ATMClient <server-ip>` (or run it and type the IP when asked).
Server needs: Protocol, Account, TransactionLog, BankStore, FaultInjector, ClientHandler, BankServer.
Client needs: Protocol, ATMConnection, ATMClient.

## Different networks
Option A (recommended): install Tailscale on both devices, sign in, then
  server: java BankServer        client: java ATMClient <server-tailscale-ip>
Option B: tunnel (e.g. ngrok) on the server device:  ngrok tcp 6000
  it shows tcp://0.tcp.ngrok.io:12345  ->  client: java ATMClient 0.tcp.ngrok.io:12345
Optional server port: java BankServer 7000   (client must use the same port)
