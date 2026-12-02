============================================================
CSE 3111 - COMPUTER NETWORKING LAB
Implementation of Client-Server Communication using Socket Programming
Two-Way TCP Communication (menu-based client)
============================================================

1. OBJECTIVES
-------------
1. Implement a client-server application that communicates using TCP sockets.
2. Understand TCP connection establishment, communication and termination.
3. Implement two-way communication: the client sends a request, the server
   performs the operation and sends the response back.

2. WHAT THE PROGRAMS DO
-----------------------
The code is divided into small modules (all in one folder, so compiling is easy):

  Module               Role
  -------------------  ---------------------------------------------------
  Protocol.java        Shared settings: host, port 5000, operation names
  ServerTwoWay.java    SERVER main program: sockets and streams only
  RequestHandler.java  Server: reads one request, does the work, returns result
  TextConverter.java   Server logic: capital -> small letters
  NumberChecker.java   Server logic: isPrime() and isPalindrome()
  ClientTwoWay.java    CLIENT main program: sockets and streams only
  ClientMenu.java      Client: menus and keyboard input, input validation

The server listens on port 5000; the client connects to localhost:5000.

After you start the client, it shows a menu:

    1. Capital letter to small letter conversion
    2. Prime / Palindrome check
    3. Exit

 - Option 1: you type a line of text. The server converts it to lower case
   (toLowerCase()) and sends it back.
 - Option 2: a second menu appears:
        1. Check prime
        2. Check palindrome
        3. Back to main menu
   Then you type an integer. The server checks it and sends back the result.
 - Option 3: the client tells the server it is finished. Both programs stop.

After every operation the MAIN MENU appears again, so you can do as many
operations as you like in one run. Nothing shuts down until you choose
3 (Exit). (If you only close the client window, the server notices and also
stops, printing a message.)

Two-way means: Client --request--> Server, then Client <--result-- Server.
Both main programs use DataInputStream / DataOutputStream with matching
readUTF/writeUTF (and readInt/writeInt) calls in the same order.
To test again, start the server first, then the client.

3. REQUIRED JAVA VERSION
------------------------
A JDK (not only a JRE) is needed because "javac" must be available.
Java 8 or newer. (Tested with OpenJDK 21.)
Check with:   java -version     and     javac -version

4. HOW TO COMPILE AND RUN (Windows PowerShell / VS Code terminal)
-----------------------------------------------------------------
Open the folder CSE3111_Lab2, then open TWO terminals in that folder.

Compile ALL modules (once, in any terminal):
    cd C:\path\to\CSE3111_Lab2
    javac *.java
(If your terminal does not accept the *, list the files instead:
    javac Protocol.java TextConverter.java NumberChecker.java RequestHandler.java ServerTwoWay.java ClientMenu.java ClientTwoWay.java )

Terminal 1 - run the SERVER FIRST:
    cd C:\path\to\CSE3111_Lab2
    java ServerTwoWay

Terminal 2 - run the CLIENT SECOND:
    cd C:\path\to\CSE3111_Lab2
    java ClientTwoWay

5. SAMPLE INPUT AND EXPECTED OUTPUT
-----------------------------------
One session using all options (what you type is after the colon):

Client shows:
    Connected to server at localhost:5000

    ========== MENU ==========
    1. Capital letter to small letter conversion
    2. Prime / Palindrome check
    3. Exit
    Enter your choice (1, 2 or 3): 1
    Enter a line of text: HELLO WORLD
    Original text: HELLO WORLD
    Server response: hello world

    ========== MENU ==========            <- the menu comes back
    ...
    Enter your choice (1, 2 or 3): 2

    ---- Number check ----
    1. Check prime
    2. Check palindrome
    3. Back to main menu
    Enter your choice (1, 2 or 3): 1
    Enter an integer: 7
    Server response: 7 is a prime number.

    ========== MENU ==========
    ...
    Enter your choice (1, 2 or 3): 2
    ...
    Enter your choice (1, 2 or 3): 2
    Enter an integer: 121
    Server response: 121 is a palindrome.

    ========== MENU ==========
    ...
    Enter your choice (1, 2 or 3): 3
    Goodbye! Client is shutting down.

Server shows (all in the same run):
    Server is running at port no: 5000
    Waiting for the client
    Client request is accepted
    Requested operation: lowercase
    Received text: HELLO WORLD
    Converted text: hello world
    Received number: 7
    Requested operation: prime
    Result: 7 is a prime number.
    Received number: 121
    Requested operation: palindrome
    Result: 121 is a palindrome.
    Client chose to quit.
    Connection closed. Server is shutting down.

More test values:
    Lowercase:  Hello World -> hello world;  Hello123! -> hello123!
    Prime:      2 yes, 7 yes, 9 no, 1 no, 0 no, -5 no
    Palindrome: 121 yes, 1331 yes, 123 no, 0 yes, 10 no, -121 no

If you type an invalid menu choice or something that is not a whole number,
the client explains the problem and asks again.

6. COMMON ERRORS AND SOLUTIONS
------------------------------
"javac is not recognized as the name of a cmdlet..."
    Only the JRE is installed or Java is not on PATH. Install a JDK and
    reopen the terminal.

"Could not connect. Start ServerTwoWay first, then run the client."
    The client was started before the server, or the server already
    stopped (after an Exit). Start the server first, then the client.

"Server error: Address already in use: bind"
    An old server is still running on port 5000, or you started the server
    twice. Close the old terminal (or press Ctrl+C in it) and try again.

"Error: Could not find or load main class ServerTwoWay"
    You are in the wrong folder, or you forgot to compile. cd into
    CSE3111_Lab2, run "javac *.java" again, then java ServerTwoWay.

"cannot find symbol ... class Protocol" (or RequestHandler, ClientMenu...)
    You compiled only one file. Compile all modules together: javac *.java

"Client disconnected without choosing Exit"
    The client window was closed (or Ctrl+C) instead of choosing option 3.
    Just run server and client again.

The server shows "Waiting for the client" and nothing else
    That is normal. It waits until a client connects. Start the client in
    the other terminal. (Ctrl+C stops a server you no longer need.)

Windows Firewall pop-up
    Allow Java on private networks, or just cancel: localhost usually works.
