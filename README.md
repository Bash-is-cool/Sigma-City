# Sigma City
A city builder made by Alex Silverman.
Still a work in progress

## Features
* **Inventory System:** Manage how many buildings you have with a HashMap
* **Undo System:** Revert placements using a custom ArrayStack.
* **Camera Controls:** FlyByCamera with boundary limits and FOV clamping.
## Controls
* `W/A/S/D`: Move camera
* `Q/E`: Rotate building (during placement)
  * `Tab`: Stop placing current building
* `B`: Toggle Build Menu
* `Z`: Undo last placement

## Setup
1. Download the project zip
2. Open in intellij
3. run the `project[run]` from the gradle menu

## 📈 Data Structure Analysis

| Feature | Data Structure | Complexity (Big O) | Reasoning |
| :--- | :--- | :--- | :--- |
| **Inventory Tracking** | `HashMap<String, Integer>` | $O(1)$ | Hash-based lookups allow for near-instant access to building counts, regardless of how many building types are added to the game. |
| **Undo History** | `ArrayStack<PlacementRecord>` | $O(1)$* | Stacks are ideal for "Undo" logic (LIFO). Pushing and Popping are constant time operations. (*Amortized $O(1)$ during array resizing). |
| **Undo Search** | `ArrayStack.search()` | $O(n)$ | Searching through history requires a linear scan from the top of the stack to the bottom. |
| **Building Selection** | `String[] buildingKeys` | $O(k)$ | The build menu iterates only through the number of unique building types ($k$), not the total number of buildings placed. |

---

## ⚖️ Choice of Data Structures (Justification)

| Feature | Chosen Structure | Alternative | Reasoning |
| :--- | :--- | :--- | :--- |
| **Inventory** | **HashMap** | `ArrayList` | Faster lookups ($O(1)$ vs $O(n)$). Allows for meaningful String keys instead of arbitrary indices. |
| **Undo System** | **ArrayStack** | `LinkedList` | Better memory locality and lower overhead than a node-based linked list. |
| **Undo Logic** | **ArrayStack** | `Queue` | City building requires LIFO (Last-In-First-Out). A Queue (FIFO) would remove the oldest building first, which is counter-intuitive for an undo feature. |
| **UI Mapping** | **HashMap** | `Array` | Prevents "Magic Number" bugs by associating data directly with building IDs rather than array positions. |

## 🏗️ Spatial & Rendering Efficiency

### Collision Detection (Ray Casting)
When placing a building, the game performs a ray-to-geometry intersection test between the camera and the floor.
* **Efficiency:** $O(\log n)$
* **Explanation:** jMonkeyEngine utilizes a **Bounding Volume Hierarchy (BVH)**. The engine does not check every triangle on the map; instead, it uses a tree structure of bounding boxes to quickly discard areas where the ray doesn't hit, ensuring the building follows the mouse smoothly.

### Memory Management
The `ArrayStack` implementation helps prevent memory leaks:
* **Reference Nulling:** The `pop()` and `clear()` methods in the `ArrayStack` explicitly set indices to `null`. This is critical in a Java/JME3 environment to allow the Garbage Collector (GC) to reclaim memory from `Spatial` objects that have been removed from the scene graph.

---

## ⚙️ Scalability
* **CPU Bound:** The game logic (inventory/undo) is extremely light ($O(1)$).
* **GPU Bound:** Performance is primarily limited by the number of vertices rendered on screen (Draw Calls), rather than the underlying data structures.

## AI Log
* I really needed help with the camera and its movement. I asked AI to explain it to me and it really benefited me and taught me more of the functions that I didn't know of before.
* I got stuck on figuring out how to handle the inventory. I started with a `ArrayList<>`, but it was giving me some issues and I turned to a `HashMap<>`. AI helped me refactor my code so the `HashMap<>` would work properly.
* I needed to do my Java docs so I had AI help me write good descriptions for each method.