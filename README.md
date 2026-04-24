# Smart Campus Sensor API

## API Design Overview
The Smart Campus Sensor API is a RESTful web service designed to manage campus infrastructure and environmental data. It is built using the **JAX-RS (Jersey)** framework and runs on the **Grizzly** HTTP server.

### Key Components:
- **Discovery**: A root endpoint provides metadata and links to major resource collections.
- **Room Management**: Allows creation and decommissioning of campus rooms, with safety checks to prevent deleting rooms with active sensors.
- **Sensor Management**: Handles registration and tracking of environmental sensors, ensuring they are linked to valid rooms.
- **Historical Data**: Uses a Sub-Resource Locator pattern to manage a log of readings for each sensor. Posting a reading automatically updates the sensor's current value.
- **Observability**: Implements a custom logging filter for all incoming requests and outgoing responses.
- **Error Handling**: Uses specific exception mappers to return semantic JSON error bodies (403, 409, 422) and prevents stack trace leakage with a global catch-all mapper.

---

## Build and Launch Instructions

### Prerequisites:
- **Java Development Kit (JDK) 17** or later.
- **Apache Maven**.

### Steps:
1. **Clone/Download** the repository.
2. **Open a terminal** in the project root directory.
3. **Build the project** using Maven:
   ```bash
   mvn clean install
   ```
4. **Run the server**:
   ```bash
   mvn exec:java -Dexec.mainClass="org.example.Main"
   ```
   *(Alternatively, run the `Main.java` class directly from your IDE.)*
5. The API will be available at: `http://localhost:8080/api/v1/`

---

## Sample cURL Commands

### 1. Discovery (Root)
```bash
curl -X GET http://localhost:8080/api/v1/
```

### 2. Create a Room
```bash
curl -X POST http://localhost:8080/api/v1/rooms \
     -H "Content-Type: application/json" \
     -d '{"id": "101", "name": "LivingRoom", "type": "SensorNode"}'
```

### 3. Register a Sensor
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
     -H "Content-Type: application/json" \
     -d '{"id": "001", "type": "Thermometer", "roomId": "101" }'
```

### 4. Post a Sensor Reading
```bash
curl -X POST http://localhost:8080/api/v1/sensors/SNS-001/read \
     -H "Content-Type: application/json" \
     -d '{"value": 20.2, "timestamp": 1715600000000}'
```

### 5. Filter Sensors by Type
```bash
curl -X GET "http://localhost:8080/api/v1/sensors?type=CO2"
```

---

**5COSC022W**

**Client-Server Architectures coursework**

**Maria-Tamara Gradinaru 21150746**

 

_Question: In your report, explain the default lifecycle of a JAX-RS Resource class. Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton? Elaborate on how this architectural decision impacts the way you manage and synchronize your in-memory data structures (maps/lists) to prevent data loss or race conditions. (1.1)_

Answer: By default, a JAX-RS Resource class has a request-scoped lifecycle, which means that for every HTTP request a new instance is created, and then destroyed once the response has been sent. Because the instances are not permanent, developers use static fields or external shared storage for any in memory data needed to be stored across requests. In this project I used such static fields, for example "CurrentHashMap" and "CopyOnWriteArrayList", to prevent data loss when multiple requests are sent to modify the data inside (adding and removing rooms for example). Failure to do such things could cause data loss or corruption as the JAX-RS runtime does not provide built-in data protection.

_Question: Why is the provision of "Hypermedia" (links and navigation within responses) considered a hallmark of advanced RESTful design (HATEOAS)? How does this approach benefit client developers compared to static documentation? (1.2)_

Answer: "Hypermedia" is considered a hallmark of advanced RESTful design because it allows the client to go through the system by themselves following the embedded links. This benefits developers as they do not have to manually code each URL or rely on possibly outdated files and documentation. The developers just follow the links provided by the server, significantly lowering the work they have to do. On the client's side, this allows for easy maintenance, updates, and the addition of new actions to the URL structure without the risk of breaking something in the client's side of the code.

_Question: When returning a list of rooms, what are the implications of returning only IDs versus returning the full room objects? Consider network bandwidth and client side processing. (2.1)_

Answer: Returning only the IDs of rooms reduces the network bandwidth required to transmit the information, making it efficient (fast) for large databases of rooms or for clients with limited data. The drawback of this makes it so that the client has to do a lot more requests (N+1) to manually go through every and each room if they need specific information. Returning the full room objects significantly increases the bandwidth usage required, though it allows the client to process whatever information they needed withouth having to manually take each room one by one.

_Question: Is the DELETE operation idempotent in your implementation? Provide a detailed justification by describing what happens if a client mistakenly sends the exact same DELETE request for a room multiple times. (2.2)_

Answer: Yes, the DELETE operation is idempotent. It is because the end state of the system remains the same even as the client sends as many DELETE requests(for the same room) as many times as possible. The room is fully gone. From the first DELETE request the room is deleted and the client receives a "200 OK" while the rest receive a "404 Not Found" because the room resource no longer exists. The two codes the client receives might be different, but what happens in the server is the same, the room is deleted and doesn't come back (unless the client registers it back) to be deleted again. Which is the definition of "idempotence": the property of certain operations in mathematics and computer science whereby they can be applied multiple times without changing the result beyond the initial application (after the first delete, nothing else happens).

_Question: We explicitly use the @Consumes (MediaType.APPLICATION_JSON) annotation on the POST method. Explain the technical consequences if a client attempts to send data in
a different format, such as text/plain or application/xml. How does JAX-RS handle this mismatch? (3.1)_

Answer: If the client sends any data that isn't in the format of application/json, JAX-RS will handle this mismatch by automatically rejecting the data/request with the error code of "HTTP 415 Unsupported Media Type". The "@Consumes (MediaType.APPLICATION_JSON)" annotation on the POST method acts much like a "guard" which will stop any request/data input before the program starts, making it so the program only has to process the data format it expects, in turn avoiding any errors or problems with the runtime later on.

_Question: You implemented this filtering using @QueryParam. Contrast this with an alternative design where the type is part of the URL path (e.g., /api/vl/sensors/type/CO2). Why is the query parameter approach generally considered superior for filtering and searching collections? (3.2)_

Answer: The "@QueryParam" method we used in this project is superior for filtering because it is flexible and optional. Path segments are fixed "categories", they do work well when there are little filters to search through in the URL, but the moment there is more, the URL elongates rapidly, leading to complications. Query Parameters keep the URLs neat and quick, letting the client add and remove filters without needing to spend much time or check filters. It is intuitive and quick. 

_Question: Discuss the architectural benefits of the Sub-Resource Locator pattern. How does delegating logic to separate classes help manage complexity in large APIs compared to defining every nested path (e.g., sensors/{id}/readings/{rid}) in one massive controller class? (4.1)_

Answer: The Sub-Resource Locator pattern improves the maintainability of the project by separating the classes it avoids creating bloat in the controller classes (avoiding difficulty reading, testing and maintenance). This approach allows for better organization of the code, as each class manages its own state and operations, making the API easier to scale for bigger projects and easier to navigate for developers.

_Question: Why is HTTP 422 often considered more semantically accurate than a standard 404 when the issue is a missing reference inside a valid JSON payload? (5.2)_

Answer: The HTTP 422 error code is considered more semantically accurate because it tells the client/developer that the server did successfully found and understood the request, but couldn't process it because of a missing reference. A 404 error code/message usually means the requested endpoint itself was not found. These two codes fundamentally tell the developer two different things, helping them to identify different problems during bug fixing, either a faulty URL(404 error), or an invalid value in their request body.

_Question: From a cybersecurity standpoint, explain the risks associated with exposing internal Java stack traces to external API consumers. What specific information could an attacker gather from such a trace? (5.4)_

Answer: Exposing the internal Java stack traces is a significant cybersecurity risk because it allows the possible attackers to see the full roadmap of the server's architecture and possible vulnerabilities. A stack trace could reveal specific library versions, database names, class hierarchies, and even the source code (or snippets of it), which all can be used by a possible attacker to craft targeted attacks or discover exploits. All of this could lead to a data breach or possibly even a system compromise.

_Question: Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging, rather than manually inserting Logger.info() statements inside every single resource method? (5.5)_

Answer: Using JAX-Rs filters for cross-cutting concerns is advantageous because it makes the developer not have to repeat themselves a bunch of times (and in the process also avoiding bloating up their code). By making sure the logic is all in one place it makes so consistent behavior from the API is guaranteed. All of this makes the codebase easier to maintain and update as time goes on (instead of going through multiple files to find each line, they're all in one spot for easy access).
