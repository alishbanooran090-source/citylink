# CityLink - Smart City Network Planner

**Course:** Data Structures Lab (CS 216L) | **Language:** Java (Eclipse IDE) | **Type:** Individual Lab Mini Project

**Student:** Alishba Noor | **Roll No:** 59

**Institution:** Fazaia Bilquis College of Education for Women, Nur Khan, Rawalpindi

---

## Project Description

CityLink is a console program for the City Development Authority. The city is a **weighted graph**: locations (hospitals, markets, sectors, stations) are **nodes** and two-way roads with their length in km are **edges**.

The program helps the Authority to:

1. look up locations quickly (hash table),
2. see and change the city map (adjacency list and adjacency matrix),
3. check that every part of the city can be reached (BFS and DFS),
4. lay internet cable at the lowest cost (Kruskal and Prim),
5. send an ambulance from the nearest hospital by the shortest route (Dijkstra),
6. choose the best place for a new fire station (Floyd-Warshall).

All main data structures are written by me (hash table, linked lists, queue, stack, min-heap, disjoint set). The program reads the city from `data/city.txt`.

## City Graph

My own city has **16 locations** and **26 roads** (3 hospitals: Nur_Khan_Hospital, Military_Hospital, Satellite_Clinic).

![City graph](screenshots/city_graph.png)

## Modules

| Module | What it does | Main data structure / algorithm |
|---|---|---|
| 1. Location Directory | Search, add, delete a location. Display the hash table with buckets, collisions and load factor. | Hash table with my own hash function and separate chaining |
| 2. City Map | Show adjacency list and adjacency matrix. Add and remove roads. Show number of locations, roads and the busiest junction. | Adjacency list (linked lists) and adjacency matrix |
| 3. Network Check | BFS and DFS order. Tells if the whole city is connected (lists separate areas if not). Fewest roads between two locations. | BFS with my own Queue, DFS with my own Stack |
| 4. Fibre Network Planner | Cheapest cable plan. Kruskal prints every road as accepted or rejected with the reason. Prim starts from the location the user chooses. Both totals are compared. | Kruskal with my own Disjoint Set, Prim with my own Min-Heap |
| 5. Emergency Dispatch | Finds the nearest hospital, prints the full route and distance. The user can close a road and see the new route and how much longer it is. Shows a clear message if no hospital can be reached. | Dijkstra with my own Min-Heap |
| 6. Fire Station Planner | Table of shortest distances between every pair (INF if no route). Shortest path between two locations. Recommends the location whose farthest distance to any other location is the smallest. | Floyd-Warshall |

## Project Structure

```
CityLink/
|-- README.md
|-- data/
|   `-- city.txt                  (the city: 16 locations, 26 roads)
|-- src/citylink/
|   |-- Main.java                 (main menu)
|   |-- City.java                 (holds the graph and the hash table)
|   |-- Location.java             (one location)
|   |-- HashTable.java            (own hash table)
|   |-- Graph.java                (adjacency list + adjacency matrix)
|   |-- IntQueue.java             (own queue, used by BFS)
|   |-- IntStack.java             (own stack, used by DFS and path printing)
|   |-- MinHeap.java              (own min-heap, used by Prim, Kruskal, Dijkstra)
|   |-- DisjointSet.java          (own union-find, used by Kruskal)
|   |-- CityLoader.java           (reads city.txt)
|   |-- Input.java                (safe keyboard input)
|   |-- Module1Directory.java
|   |-- Module2CityMap.java
|   |-- Module3NetworkCheck.java
|   |-- Module4FibrePlanner.java
|   |-- Module5Emergency.java
|   `-- Module6FireStation.java
`-- screenshots/
```

## Input File Format (`data/city.txt`)

* Line 1: number of locations and number of roads (`16 26`)
* Next lines: one location per line: `name type` (`H` = hospital, `N` = normal)
* Last lines: one road per line: `from to distance_in_km`

Roads are written with names. While loading, the hash table turns each name into its graph index.

## How to Run

**In Eclipse**

1. Open Eclipse. Choose **File > Import > General > Existing Projects into Workspace**.
2. Select the `CityLink` folder and click **Finish**.
3. Open `src/citylink/Main.java`, right-click it and choose **Run As > Java Application**.

(The program must run from the project folder so that it can find `data/city.txt`. Eclipse does this by default.)

**From the command line (JDK 8 or newer)**

```
cd CityLink
javac -d bin src/citylink/*.java
java -cp bin citylink.Main
```

## Screenshots of Each Module

The screenshots below show the real console output of the program.

### Module 1: Location Directory (Hashing)
![Module 1](screenshots/module1_hashing.png)

### Module 2: City Map (Graph Representation)
![Module 2](screenshots/module2_graph.png)

### Module 3: Network Check (BFS and DFS)
![Module 3](screenshots/module3_bfs_dfs.png)

### Module 4: Fibre Network Planner
Kruskal's algorithm (accepted and rejected roads):

![Module 4 Kruskal](screenshots/module4a_kruskal.png)

Prim's algorithm and comparison (both totals are 39.4 km):

![Module 4 Prim](screenshots/module4b_prim_compare.png)

### Module 5: Emergency Dispatch (Dijkstra)
Nearest hospital, route, and the new route after closing a road:

![Module 5](screenshots/module5a_dijkstra.png)

A location that no hospital can reach (clear message instead of a wrong answer):

![Module 5 unreachable](screenshots/module5b_unreachable.png)

### Module 6: Fire Station Planner (Floyd-Warshall)
![Module 6](screenshots/module6_floyd.png)

## Time Complexity

Let **V** = number of locations, **E** = number of roads, **n** = number of items in a data structure.

| Algorithm / Operation | Time Complexity | Notes |
|---|---|---|
| Hash table: search, add, delete | O(1) average, O(n) worst case | Worst case when all names fall in one bucket |
| Hash table: display | O(buckets + n) | Visits every bucket and entry |
| Load file | O(V + E) average | One hash lookup per road name |
| Adjacency list: add / remove road | O(degree) | Walk to the end of a linked list |
| Display adjacency list | O(V + E) | |
| Display adjacency matrix | O(V^2) | |
| Busiest junction | O(V) | Count roads at every location |
| Queue: enqueue, dequeue | O(1) | |
| Stack: push, pop | O(1) | |
| Min-Heap: insert, extract-min | O(log n) | |
| Disjoint Set: find, union | almost O(1) | Path compression and union by rank |
| BFS and DFS | O(V + E) | |
| Connectivity check (separate areas) | O(V + E) | Each location is visited once |
| Fewest roads between two locations | O(V + E) | BFS |
| Kruskal's algorithm | O(E log E) | Heap of roads, then union-find |
| Prim's algorithm (min-heap) | O(E log V) | |
| Dijkstra's algorithm (min-heap) | O((V + E) log V) | |
| Floyd-Warshall | O(V^3) | Memory O(V^2) |
| Recommend fire station | O(V^2) after Floyd-Warshall | Look at every pair once |

## Input Checking

* Menu choices must be whole numbers in the correct range.
* Location names are not case sensitive (`city_mall` finds `City_Mall`). Type `?` to see all names. Press Enter to cancel.
* A road cannot join a location to itself, cannot be repeated, and its length must be greater than 0.
* Deleting a location also deletes all its roads.
* If the city is not connected, the program says so (Kruskal gives a spanning forest, Prim says how many locations it reached).

## GitHub

Repository: **CityLink**

Link: [Paste your GitHub repository link here]
