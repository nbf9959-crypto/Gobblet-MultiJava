## A README for Gobblet-MultiJava

### Introduction 

![alt text](./assets/Gobblet-MultiJava-Web-Application-Screenshot.png)

The Gobble-MultiJava program is a web application game resembling the look and logic of the classic Gobble Board Game. While its main purpose is entertainment, the program implementation is learning material, enabling the authors an opportunity to learn and interact with the programming language while exploring/implementing critical concepts such as multithreading, OOP, and networking.



Authors:

* Ahmed Sharif: as2641@rit.edu
* Nathaniel Facey: nbf9959@rit.edu

### Architecture 

![alt text](./assets/diagrams-and-illustrations/System-Modules-Breakdown.webp)


 The program is implemented using several stacks across several portions. The project is split into three portions: client, server, and engine. 

The client is a frontend UI page in the browser, implemented using a base stack: HTML, CSS, and JS (JavaScript). The page handles the visual and interactive aspects of the program, allowing players/users to input actions, send inputs to the engine via the server for logic computation, and receive feedback on their actions. In addition, the page would serve as a shared interface between two players in real time, allowing both players to interact and see each other’s actions while simultaneously informing each other of the results of the interactions. 

The server is implemented in Java and uses HTTP and Gson to communicate with the client. It handles player registration, assigns unique player IDs, and places players in a waiting queue. Once two players are available, the server matches them and creates a separate game session for them. The server uses multithreading to handle requests from multiple clients and ReentrantLock to prevent multiple threads from modifying shared data at the same time during registration and matchmaking.

The game engine is implemented in Java and handles the game rules, piece placements, player turns, and winning conditions. Each game session has its own instance of Gobblet, allowing multiple games to run concurrently. The engine assigns each player a color and randomly determines who goes first.

### Data Structures

The server uses a HashMap to store player IDs and their names, making it easier to look up registered players. A HashSet is used to prevent duplicate player names, even if the capitalization is different.

A queue is used to match players in the order they join. Once two players are matched, another HashMap associates both player IDs with the same game session, allowing the server to retrieve their session using either player’s ID.

The game engine uses a 2D array to represent the 4 x 4 board. A LinkedHashMap stores each player’s available pieces using their player ID while maintaining the insertion order.

### OOP and SOLID

The Single Responsibility Principle is applied by giving each class its own responsibility. PlayerManager handles player registration, GameManager handles matchmaking, and GameSession keeps track of the game ID, both player IDs, and their game.

Encapsulation is used by keeping fields private and providing methods to access or update them. For example, GameManager keeps the waiting queue private and uses the joinGame() method to add registered players.

Abstraction and polymorphism are demonstrated through the RequestHandler interface. GobbletRequestHandler implements the handleRequest() method to process game requests, while HttpWebServer handles network communication.

### Client/Server Communication

Each client uses a session ID through the x-session-id header. The server uses this ID to identify requests from the same client. JSON is used to exchange information such as player registration, matchmaking, and game updates. 

#### Player Registration

The client sends a POST request to `/register` containing the player’s name.

```json
{“registration”:”Alex”}
```
The server assigns a unique player ID upon successful registration.

```json
{“registered”:true,”assignment”:”player1#”}
```

#### Matchmaking

The client sends a GET request to `/join`. If no opponent is available, the server responds with:

```json
{“pair”:false,”status”:”WAITING”}
```

The client sends a GET request to `/pair` to check whether an opponent has been found.

```json
{“pair”:true}
```

#### Move Submission

The server expects the player ID, selected piece, coordinates, and type of move in the following format.

```json
{“id”:”player1#”,”piece”:”W-B-3”,”coordinate”:”0,2”,”option”:”external”}
```

#### Game Updates

The GobbletState class represents the current board, available pieces, and the player’s turn using the following JSON structure.

```json
{
	“board”:  [
	[null, null, null, null],
	[null, null, null, null],
	[null, null, null, null],
	[null, null, null, null]
	],
	“sides”: {
		“player1#”: [“W-B-1”, “W-B-2”, “W-B-3”],
		“player2#”: [“B-B-1”, “B-B-2”, “B-B-3”]
	},
	“turn”: “player1#”
}
```

#### Error Handling

If a player attempts to register with an existing name, the server responds with:

```json
{“registered”:false,”error”:”That name is already in use.”}
```



### Interaction / How to Use  

Run ConsoleInterface.java  to start both the server and the clients. The server runs on localhost:9914, while two clients are tabs opened in the system’s default browser.

 Once the server is running, and with two tabs open, click on the retry buttons on both tabs to restart attempts at connecting to the server.

After attempting the connection, both tabs will receive confirmation from the server and proceed to the registration screen. On the registration page, enter unique names for both tabs and click the registration button to register. 

Usually, in the case of a single client, the client would be brought to the waiting queue, waiting for another client/player to be registered prior to being taken to a session interface where a game can be carried out. Two clients joining simultaneously, on the other hand, would be taken to the session interface instantly, avoiding a waiting period. 

On the session interface, in accordance with the current player indicator under the board, the appropriate client/player would make a piece placement by clicking on a desired piece and clicking on the target grid of the board; executing this action would submit the movement to the server, which would then reply with a determination of whether the movement/placement is valid or not. 

The movements can be carried out multiple times until one of both players’ pieces has satisfied a crossing in accordance with the algorithm’s rule on the server. Once the crossing is detected, the players won’t be able to make any further movement, as the game is ended with the player’s crossed pieces presented as the winner. 

The session can be repeated, either by using the termination button to clear off registration and the session or by finishing the session, in which the client interface would automatically return to the start page before proceeding to the registration page. 

### Known Limitations 

While the clients can access details from the server regarding game state and session information, they cannot access a real-time state at the same time due to the nature of stateless HTTP communication. This can be bypassed by using long polling, where, between submitted movements, the client would poll the server to get the real-time state before making the next movement. 

In addition, the server keeps registered clients in memory, regardless of whether clients were disconnected or abandoned. This leads to an accumulation of players registered in subsequent sessions, despite there being a small pool of actual clients. 

---


#### Commit Naming Standard (optional but preferred)

To keep each commit simple and easy to digest/track individually, it is recommended to name a commit using this format: commit #.# (ex: `commit 0.8`). Each commit/push would increment the decimal in the format to help view the progress in a linear context. In addition, to infer what each commit means from its implementation, a `commit-log` file is used as a descriptor. 

However, if the process of naming a commit and writing down the description in another file is too much hassle of doing so, an alternative can be used: just name the commit with something useful...such as `README.md grammar fix`. 

#### Sever Port Configuration

Initially, the instruction asked for the server to listen on port `8081`. However, the port, running on the network, was often scanned during certain hours, leading to the server's request logs being cluttered with unrelated requests.

To avoid this, the port has been changed to `9914`, with the server running on this port and clients configured to make requests to the port.

To change the port, locate the GobbletServer.java and edit the constant attribute of `PORT` to any appropriate, unoccupied four-digit or five-digit number such as `1995` or `20268`.