# Traffic Junction Simulator (Java 17, Swing / AWT 3D)

A pure Java 17 traffic simulation and visualization engine featuring multi-lane junction geometries, roundabouts, autonomous vehicle dynamics (IDM car-following physics, collision avoidance, and anti-gridlock rules), roadside community life, dynamic emergency vehicle routing, incident clearance, and an interactive 3D isometric/perspective rendering engine built without external game engines.

Open the folder in IntelliJ IDEA / Eclipse as a Maven project and run `traffic.Main`.

---

## Key Features

- **Vehicle Variety & Physics**:
  - **Sedan Car**: Passenger vehicle in diverse color finishes.
  - **Taxi Cab**: Yellow cab with illuminated roof sign and checkerboard trim.
  - **Motorbike**: Agile two-wheeler with helmeted rider.
  - **Bicycle**: Slender frame with pedaling cyclist.
  - **City Bus**: Long transit vehicle with tinted passenger windows and LED route display.
  - **Cargo Truck**: Heavy semi-truck with elevated cab and container trailer.
  - **Police Cruiser**: Black/white interceptor with high-intensity siren lightbar.
  - **Ambulance**: Medical emergency van with red cross emblem and strobes.
  - **Fire Engine**: Crimson red fire truck with roof extension ladder and sirens.

- **Accident Simulation & Emergency Clearance**:
  - Accidents can occur autonomously or be triggered on-demand (`X` key or sidebar button).
  - Wrecked vehicles block lanes with hazard flashers, smoke plumes, and traffic warning cones.
  - Following traffic in that lane jams up until the scene is cleared; adjacent lanes can be merged into if clear.
  - The system automatically dispatches an **Ambulance** or **Police** responder.
  - **Fastest Lane Identification**: Emergency vehicles scan lane congestion and dynamically switch to the fastest/clear lane to navigate around traffic jams.
  - Responders arrive at the scene, attend to the accident, tow the wreck, clear the blockage, and resume traffic flow.

- **Pedestrian Safety & Stop Line Positioning**:
  - The stop bar is placed **before** the zebra crossing.
  - Vehicles come to a complete halt behind the stop line and never stop on top of the zebra crossing.
  - Pedestrians cross the zebra crossing with safe clearance.

- **Roadside Footpath Community Life**:
  - Paved sidewalks flanking all road arms and connecting at junction corners.
  - **Walkers**: Pedestrians walking along the sidewalk with animated strides.
  - **Dog Walkers**: People walking their pet dogs on a leash (animated dog with wagging tail and 4 legs).
  - **Conversing Groups**: Pairs of people standing and talking with animated conversational gestures.

- **3D Isometric & Perspective Rendering**:
  - Pure Java AWT/Swing 3D engine with depth sorting (Painter's algorithm), directional sun lighting, and ambient occlusion.
  - Procedurally generated urban scenery (buildings, trees, street lamps with ground illumination).
  - Fully interactive vehicle inspection, telemetry tracking, and manual override context menus.

- **Interactive Camera**:
  - **Left-Click + Drag**: Orbit / rotate yaw and pitch.
  - **Right-Click + Drag**: Pan camera.
  - **Mouse Wheel**: Smooth zoom in/out.
  - **Preset Modes**: 3D Isometric, 3D Cinematic Angle, Top-Down 2D.

---

## Keyboard Shortcuts

| Key | Action |
| :--- | :--- |
| **1 – 6** | Switch junction (4-Way, T-Junction, Y-Junction, Roundabout 4, Roundabout 5, 5-Way) |
| **P** | Pause / Resume simulation flow |
| **N / M / H** | Low (Normal) / Moderate (Medium) / Heavy (Rush Hour) traffic density |
| **F / A / E** | Signal mode (Fixed Timer, Adaptive Sensor, Eco Wave) |
| **L** | Toggle free left turn rule (unsignalised slip turn) |
| **V** | Cycle camera view (`3D Isometric` $\to$ `3D Cinematic` $\to$ `Top-Down 2D`) |
| **C** | Toggle camera auto-orbit |
| **R** | Reset camera to default isometric view |
| **X** | Trigger accident (blocks lane, causes traffic jam, dispatches Police/Ambulance) |
| **SPACE** | Spawn emergency vehicle |
| **DELETE** | Delete currently selected vehicle |

---

# Complete Source Code & Function Reference

This section provides an exhaustive, function-by-function explanation of every class and method across all 9 source files in the codebase.

```
src/main/java/traffic/
├── FootpathPerson.java   # Roadside sidewalk community pedestrians & pets
├── Pedestrian.java       # Zebra crossing pedestrians
├── Route.java            # Polyline road geometry & coordinate interpolation
├── Vehicle.java          # Vehicle models, dimensions, physics & state
├── Junction.java         # Junction types, lane configurations & route generation
├── UiIcon.java           # Java2D resolution-independent vector icons
├── Simulation.java       # Core physics, signal control, collisions & clearance
├── Renderer3D.java       # 3D projection, depth sorting, lighting & scenery
└── Main.java             # Swing GUI, control sidebar, HUD & application entry
```

---

## 1. `FootpathPerson.java`

Represents a pedestrian inhabiting the roadside footpath (sidewalk). Pedestrians can be solitary walkers, dog owners walking a pet on a leash, or conversing groups standing near corner plazas.

### Enums & Types
- **`Activity`**:
  - `WALKING`: Pedestrian walking along the sidewalk.
  - `WALKING_DOG`: Pedestrian walking along the sidewalk while walking a pet dog on a leash.
  - `CONVERSING`: Pedestrian standing and conversing with animated hand gestures.

### Fields
- `activity` (`Activity`): The behavioral state of the sidewalk pedestrian.
- `arm` (`int`): Which junction arm sidewalk this person belongs to.
- `side` (`int`): Side of the arm (`-1` for left sidewalk, `+1` for right sidewalk).
- `distAlongArm` (`double`): Distance along the arm from the junction center.
- `walkSpeed` (`double`): Movement speed in world units per second.
- `x`, `y` (`double`): Current computed 2D world coordinates.
- `facingAngle` (`double`): Orientation angle in radians.
- `talkGestureTimer` (`double`): Elapsed time used to drive conversational gesturing animations.
- `clothesColor` (`Color`): Color of the person's shirt/outfit.
- `dogColor` (`Color`): Color of the pet dog's fur (if walking a dog).

### Functions & Methods
#### `FootpathPerson(Activity activity, int arm, int side, double dist, double speed, Color clothes, Color dog)`
- **Purpose**: Constructor that instantiates a sidewalk pedestrian.
- **What it does**: Initializes the activity type, arm index, lateral side assignment, starting distance along the arm, walking velocity, and custom clothing/pet colors.

#### `void update(double dt, Junction j)`
- **Purpose**: Updates the pedestrian's physical movement, animation timer, facing direction, and world coordinates each simulation frame.
- **What it does**:
  1. Increments `talkGestureTimer` by `dt` to drive subtle conversational arm animations.
  2. Calculates the sidewalk lateral offset from the junction road centerline: `side * (j.laneCount * 22 + 16.0)`.
  3. If the person is `WALKING` or `WALKING_DOG`:
     - Advances `distAlongArm` by `walkSpeed * dt`.
     - Clamps the position between `minDist` (stop line + 40) and `maxDist` (`Junction.ARM + 20`).
     - Reverses direction upon hitting either boundary so people continuously pace up and down the sidewalks.
     - Computes the `facingAngle` aligned with or opposite to the arm direction.
  4. Computes the final world coordinates `(x, y)` by projecting along the arm directional vector and orthogonal sidewalk offset vector.

---

## 2. `Pedestrian.java`

Represents a pedestrian attempting to cross an intersection road arm at a designated zebra crossing.

### Fields
- `arm` (`int`): The junction arm where the zebra crossing is located.
- `direction` (`int`): Crossing direction: `+1` (crosses left-to-right) or `-1` (crosses right-to-left).
- `crossPos` (`double`): Progress across the width of the road, normalized between `0.0` (start) and `1.0` (finish).
- `x`, `y` (`double`): World coordinates where the pedestrian is rendered.
- `waiting` (`boolean`): Flag indicating if the pedestrian is currently waiting at the curb for traffic to stop.
- `waitTime` (`double`): Total seconds the pedestrian has been waiting at the curb.

### Functions & Methods
#### `Pedestrian(int arm, int direction)`
- **Purpose**: Constructor to create a zebra crossing pedestrian.
- **What it does**: Assigns the arm index, sets the crossing direction (`+1` or `-1`), and sets the starting progress `crossPos` (`0.0` if moving left-to-right, or `1.0` if moving right-to-left).

---

## 3. `Route.java`

Represents a continuous polyline trajectory followed by vehicles, starting from an approach arm's spawn gate, passing through the junction, and exiting down a departure arm.

### Fields
- `from` (`int`): Index of the entry arm.
- `to` (`int`): Index of the exit arm.
- `turn` (`char`): Turn intention: `'L'` (Left), `'S'` (Straight), or `'R'` (Right).
- `lane` (`int`): 0-indexed lane number this route belongs to.
- `pts` (`List<double[]>`): Ordered list of 2D waypoints defining the route trajectory.
- `cum` (`double[]`): Cumulative Euclidean distances from the start of the route to each waypoint.
- `gate` (`double`): Distance along the route where vehicles must stop when traffic signals are red.

### Functions & Methods
#### `Route(int f, int t, char turn, int lane)`
- **Purpose**: Constructor initializing basic route metadata.
- **What it does**: Stores entry arm `f`, exit arm `t`, turn character `turn`, and designated lane index `lane`.

#### `void finish()`
- **Purpose**: Finalizes route geometry after all waypoints have been added to `pts`.
- **What it does**: Allocates the `cum` array and computes the cumulative Euclidean distance between adjacent waypoints using `Math.hypot()`. This allows fast $O(\log N)$ or fast linear position queries based on distance traveled.

#### `double length()`
- **Purpose**: Returns the total length of the route path.
- **What it does**: Returns the final value in the `cum` array (`cum[cum.length - 1]`).

#### `double[] at(double s)`
- **Purpose**: Samples world coordinates and heading direction at distance `s` along the route.
- **What it does**:
  1. Finds the waypoint segment `[i - 1, i]` containing cumulative distance `s`.
  2. Linearly interpolates between waypoint `a` and waypoint `b` by fraction $t = (s - cum[i - 1]) / d$.
  3. Returns a 4-element array: `{x, y, headingX, headingY}`, where `(headingX, headingY)` is the normalized unit direction vector along the segment.

---

## 4. `Vehicle.java`

Defines vehicle entities, dimensions, physical capabilities, behavioral states, and rendering properties.

### Enums & Types
- **`Vehicle.Type`**:
  - `CAR`: Standard sedan passenger car ($20 \times 10$, max speed 95).
  - `BIKE`: Agile motorbike with helmeted rider ($13 \times 5$, max speed 105).
  - `CYCLE`: Eco-friendly bicycle with pedaling cyclist ($10 \times 4$, max speed 38).
  - `TAXI`: Urban taxi cab with illuminated roof sign ($20 \times 10$, max speed 95).
  - `BUS`: Public transit bus with passenger windows ($38 \times 12$, max speed 75).
  - `TRUCK`: Cargo semi-truck with trailer ($36 \times 12$, max speed 70).
  - `POLICE`: Emergency police interceptor with lightbar ($21 \times 10$, max speed 125).
  - `AMBULANCE`: Emergency medical van with strobes ($25 \times 11$, max speed 120).
  - `FIRE_TRUCK`: Heavy emergency fire engine with ladder ($38 \times 12$, max speed 110).

### Fields
- `id` (`long`): Globally unique identifier for vehicle tracking and deterministic right-of-way tie-breaking.
- `route` (`Route`): The active polyline route the vehicle is currently following.
- `type` (`Type`): Vehicle classification.
- `emergency` (`boolean`): True if vehicle is Police, Ambulance, or Fire Engine.
- `length`, `width` (`double`): Physical bounding dimensions.
- `s` (`double`): Current traveled distance along the route.
- `v` (`double`): Current forward velocity.
- `x`, `y` (`double`): Current world coordinates.
- `hx`, `hy` (`double`): Current normalized heading vector components.
- `wait` (`double`): Cumulative time spent delayed below $2\text{ px/s}$.
- `still` (`double`): Consecutive time spent completely stationary (used for anti-deadlock creep).
- `breakdown` (`double`): Remaining timer for emergency braking or mechanical breakdown.
- `customColor` (`Color`): Custom finish paint color (for cars).
- `isAccident` (`boolean`): True if the vehicle is disabled in an accident.
- `accidentAngle` (`double`): Yaw deflection angle applied to depict impact rotation.
- `isClearing` (`boolean`): True if an emergency responder is actively attending to this vehicle.
- `targetAccident` (`Simulation.Accident`): Reference to the incident this emergency unit is assigned to clear.
- `boosted` (`boolean`): True if vehicle has received nitro speed boost.

### Functions & Methods
#### `double getSpeedKmH()`
- **Purpose**: Converts internal simulation velocity `v` into real-world km/h.
- **What it does**: Multiplies `v` by 1.5 and rounds to one decimal place (`Math.round(v * 1.5 * 10.0) / 10.0`).

#### `Vehicle(Route r, boolean emergency)`
- **Purpose**: Convenience constructor for spawning generic civilian or emergency vehicles.
- **What it does**: Delegates to `this(r, emergency ? Type.AMBULANCE : Type.CAR)`.

#### `Vehicle(Route r, Type type)`
- **Purpose**: Primary constructor configuring physical parameters for a specific vehicle type.
- **What it does**: Binds the route and type, sets emergency status, dimensions, initial speed (60% of max speed capped at 50), and assigns a random color from `CAR_COLORS` if the type is `CAR`.

#### `static Color randomCarColor()`
- **Purpose**: Selects a realistic car body finish.
- **What it does**: Chooses randomly from an array of 10 curated automotive colors (Royal Blue, Crimson Red, Amber Gold, Sea Green, Violet, Orange, Pure White, Slate Black, Sky Blue, Rose).

---

## 5. `Junction.java`

Calculates road layouts, geometry, arm angles, lane offsets, and builds all possible driving routes for any supported junction type.

### Enums & Types
- **`Junction.Kind`**:
  - `FOUR`: Standard 4-Way crossroads ($0^\circ, 90^\circ, 180^\circ, 270^\circ$).
  - `T`: 3-Way T-junction ($0^\circ, 180^\circ, 270^\circ$).
  - `Y`: 3-Way Y-junction ($90^\circ, 210^\circ, 330^\circ$).
  - `ROUNDABOUT`: 4-exit circular roundabout ($0^\circ, 90^\circ, 180^\circ, 270^\circ$).
  - `ROUNDABOUT5`: 5-exit circular roundabout ($-90^\circ, -18^\circ, 54^\circ, 126^\circ, 198^\circ$).
  - `FIVE`: 5-Way star junction ($0^\circ, 72^\circ, 144^\circ, 216^\circ, 288^\circ$).

### Constants & Fields
- `BASE_L`: Half-width of a single lane ($11\text{ px}$, giving $22\text{ px}$ per lane).
- `R`: Base central roundabout radius ($60\text{ px}$).
- `ARM`: Total radial arm length from center ($650\text{ px}$).
- `CROSSING_OFFSET`: Distance from the junction mouth to the zebra crossing center ($16\text{ px}$).
- `STOP_LINE_OFFSET`: Distance from junction mouth to the stop line ($38\text{ px}$), ensuring vehicles stop well before reaching the zebra crossing.
- `freeLeftEnabled`: Whether left turns are unsignalised (free slip turns).

### Functions & Methods
#### `Junction(Kind k)`
- **Purpose**: Convenience constructor defaulting to 1 lane per arm.
- **What it does**: Calls `this(k, 1)`.

#### `Junction(Kind k, int lanes)`
- **Purpose**: Main constructor generating complete junction geometry, directional vectors, and all permissible routes.
- **What it does**:
  1. Clamps lane counts (roundabouts are strictly single-lane; standard junctions allow 1, 2, or 3 lanes).
  2. Converts arm degree angles to radians and calculates normalized 2D directional unit vectors `dir[i] = {cos, sin}`.
  3. Computes the stop distance `stop`, expanding for wider lane counts so turn curves fit comfortably inside the junction.
  4. Iterates through all origin arms $i$ and destination arms $j$ ($i \neq j$).
  5. Determines turn type using the 2D cross product $dl$:
     - $dl > 0.35 \implies \text{'L'}$ (Left turn)
     - $dl < -0.35 \implies \text{'R'}$ (Right turn)
     - Otherwise $\implies \text{'S'}$ (Straight)
  6. Enforces **Left-Hand Traffic** lane discipline rules:
     - Lane 0 (innermost / driver's right): Right turns and Straight.
     - Lane `laneCount - 1` (outermost / driver's left): Left turns and Straight.
     - Center lane in 3-lane setups: Straight.
  7. Calls `build(i, j, lane)` for each allowed movement to generate the polyline path.

#### `boolean freeLeft(Route r)`
- **Purpose**: Determines if a route qualifies for an unsignalised free left slip turn.
- **What it does**: Returns `true` if `freeLeftEnabled` is active, the junction is not a roundabout, `r.turn == 'L'`, and the target arm is the immediate adjacent clockwise arm `(from + 1) % dir.length`.

#### `private double laneOffset(int lane)`
- **Purpose**: Computes the lateral displacement from the road centerline for a given lane index.
- **What it does**: Returns `BASE_L * (2 * lane + 1)`.

#### `private double[] pt(double[] d, double dist, double[] o, double offset)`
- **Purpose**: Helper calculating a 2D point given distance along arm direction `d` and lateral offset along orthogonal vector `o`.
- **What it does**: Returns `{d[0] * dist + o[0] * offset, d[1] * dist + o[1] * offset}`.

#### `private Route build(int i, int j, int lane)`
- **Purpose**: Generates the complete list of 2D waypoints for a route from arm $i$ to arm $j$ on a specific lane.
- **What it does**:
  1. Computes entry points, stop line coordinates, and departure coordinates.
  2. Sets `r.gate = ARM - (stop + STOP_LINE_OFFSET)` so the stop gate is strictly before the zebra crossing.
  3. **For standard junctions**:
     - Calculates Bézier control points connecting entry mouth `e` to exit mouth `x`.
     - Interpolates 14 smooth quadratic Bézier curve steps across the intersection box.
  4. **For roundabouts**:
     - Computes circular entry tangent angle and exit tangent angle.
     - Inserts approach transition points, generates circular arc waypoints around radius `R` at $0.08\text{ rad}$ increments, and appends departure transition points.
  5. Calls `r.finish()` to precompute distances and returns the constructed `Route`.

---

## 6. `UiIcon.java`

A pure Java2D resolution-independent vector icon rendering system that implements `javax.swing.Icon`. Replaces system emoji fonts, eliminating OS missing glyph boxes ("tofu squares") and rendering sharp icons tailored to the Warm Espresso Brown (`#583714`) and Champagne Gold (`#FFEB97`) theme.

### Enums & Types
- **`Type`**: 35 vector icon types: `FLOW`, `PLAY`, `PAUSE`, `RESUME`, `RESET`, `SPEED`, `OVERRIDE`, `TRASH`, `ARROW_LEFT`, `ARROW_RIGHT`, `STOP`, `BOOST`, `CRASH`, `TARGET`, `CLOSE`, `JUNCTION`, `LANES`, `TRAFFIC`, `PEDESTRIAN`, `SIGNALS`, `CAMERA`, `CAR`, `TAXI`, `BUS`, `TRUCK`, `BIKE`, `CYCLE`, `POLICE`, `AMBULANCE`, `FIRE`, `WARNING`, `METRICS`, `CHECK`, `DOT`, `PLUS`.

### Functions & Methods
#### `UiIcon(Type type, int size, Color color)`
- **Purpose**: Constructor for square icons.
- **What it does**: Invokes `this(type, size, size, color, null)`.

#### `UiIcon(Type type, int width, int height, Color color)`
- **Purpose**: Constructor for rectangular icons with single color.
- **What it does**: Invokes `this(type, width, height, color, null)`.

#### `UiIcon(Type type, int width, int height, Color color, Color secondaryColor)`
- **Purpose**: Full constructor supporting primary and secondary accent colors.
- **What it does**: Stores dimensions, icon type, and color palettes.

#### `static UiIcon of(...)` / `static UiIcon get(...)`
- **Purpose**: Convenient static factory methods for icon creation.
- **What it does**: Returns new `UiIcon` instances with the specified parameters.

#### `int getIconWidth()` / `int getIconHeight()`
- **Purpose**: Implements Swing `Icon` interface methods.
- **What it does**: Returns the stored width and height.

#### `void paintIcon(Component c, Graphics g, int x, int y)`
- **Purpose**: Renders the vector icon onto a Swing component at `(x, y)`.
- **What it does**:
  1. Creates an isolated `Graphics2D` context.
  2. Enables `KEY_ANTIALIASING` and pure subpixel stroke control (`KEY_STROKE_CONTROL`).
  3. Executes a `switch (type)` block containing bespoke vector drawing code:
     - `PLAY`: Rightward equilateral triangle.
     - `PAUSE`: Dual rounded vertical bars.
     - `RESUME`: Play triangle with adjacent vertical bar.
     - `RESET`: Circular arc with directional arrowhead.
     - `SPEED`: Speedometer gauge arc with dial needle.
     - `FLOW`: Triple horizontal flow waves.
     - `OVERRIDE`: D-pad gamepad controller silhouette.
     - `TRASH`: Waste receptacle with lid and vertical ribs.
     - `ARROW_LEFT` / `ARROW_RIGHT`: Directional arrowheads.
     - `STOP`: Octagonal stop sign with inner white core.
     - `BOOST`: Dual stacked chevron arrows.
     - `CRASH`: 8-point collision starburst.
     - `TARGET`: Camera reticle with crosshairs.
     - `JUNCTION`: Intersecting road arms cross.
     - `LANES`: Road lane boundaries with dashed center line.
     - `PEDESTRIAN`: Human figure with head, torso, and walking legs.
     - `SIGNALS`: Traffic light housing with Red, Amber, and Green lens circles.
     - `CAMERA`: Camera body with lens and top flash viewfinder.
     - `CAR`, `POLICE`, `AMBULANCE`, `FIRE`: Vehicle silhouettes, badges, and crosses.
     - `WARNING`, `METRICS`, `CHECK`, `PLUS`, `DOT`: Alert triangles, bar charts, checks, and markers.
  4. Safely disposes the graphics context.

---

## 7. `Simulation.java`

The core traffic simulation engine managing vehicle dynamics, Intelligent Driver Model (IDM) car-following, anti-collision physics, right-of-way adjudication, traffic signal state machines, incident generation, and emergency clearance.

### Enums & Inner Classes
- **`Mode`**: Traffic signal modes (`FIXED`, `ADAPTIVE`, `ECO`).
- **`FlowState`**: Simulation state (`RUNNING`, `PAUSED`, `STOPPED`).
- **`PedestrianDensity`**: Crowd levels (`NONE`, `LOW`, `NORMAL`, `HIGH`).
- **`IncidentAlert`**: Holds metadata for active on-screen alert banners (title, description, coordinates, color, duration timer).
- **`Accident`**: Holds state for active crashes (victims, arm, lane, assigned responder vehicle, clearance timer, resolved flag).

### Functions & Methods
#### `Simulation(Junction j)`
- **Purpose**: Constructor initializing simulation queues, metrics, and population.
- **What it does**: Binds the junction geometry, allocates per-arm queue arrays, and calls `initSidewalkPeople()`.

#### `void setPedestrianDensity(PedestrianDensity pd)`
- **Purpose**: Updates pedestrian density and regenerates footpath population.
- **What it does**: Updates `pedDensity` and calls `initSidewalkPeople()`.

#### `void initSidewalkPeople()`
- **Purpose**: Populates sidewalks flanking all road arms with citizens.
- **What it does**:
  1. Clears existing sidewalk citizens.
  2. Spawns walkers on left and right sidewalks with randomized walking speeds and direction.
  3. Spawns dog walkers with leashes and pet dogs.
  4. Spawns conversing pairs standing near corner pavements facing each other.

#### `char signal(int arm)`
- **Purpose**: Returns the current signal light state for a given arm.
- **What it does**: Roundabouts always return `'G'`. For standard junctions, returns phase (`'G'`, `'Y'`, or `'R'`) if the arm matches active arm `cur`, otherwise `'R'`.

#### `double avgWait()`
- **Purpose**: Computes average delay across all vehicles that have exited the junction.
- **What it does**: Returns `sumWait / out` (or `0` if no vehicles have exited yet).

#### `boolean spawn(boolean emergency)`
- **Purpose**: Spawns either a civilian or emergency vehicle.
- **What it does**: Picks randomly between Police, Ambulance, and Fire Truck if `emergency` is true; otherwise samples civilian vehicle probabilities (Car, Taxi, Bike, Cycle, Bus, Truck).

#### `boolean spawn(Vehicle.Type type)`
- **Purpose**: Attempts to spawn a vehicle of the specified type.
- **What it does**: Randomly chooses an arm and cycles through arms attempting `trySpawn()`.

#### `boolean trySpawn(int arm, Vehicle.Type type)`
- **Purpose**: Validates entry clearance before inserting a new vehicle into the simulation.
- **What it does**:
  1. Gathers all routes originating at `arm`.
  2. For emergency vehicles, calls `getFastestLane()` to pick the least congested lane.
  3. Checks bumper-to-bumper distance against existing vehicles on that lane to ensure no overlapping spawn occurs.
  4. If clear, instantiates the `Vehicle`, positions it at route distance `0`, and adds it to `vehicles`.

#### `private void go(int n)`
- **Purpose**: Initiates a signal phase transition to the next arm `n`.
- **What it does**: Sets `next = n`, switches `phase = 'Y'`, and resets timer `pt = 0`.

#### `private int pick()`
- **Purpose**: Selects the next arm to receive green signal based on active control mode.
- **What it does**: In `FIXED` mode, proceeds round-robin `(cur + 1) % n`. In `ADAPTIVE` and `ECO` modes, inspects queue counts across all arms and picks the arm with highest backlog.

#### `private void signals(double dt)`
- **Purpose**: Advances the traffic signal state machine each frame.
- **What it does**:
  1. Checks for oncoming emergency vehicles approaching within the gate detection zone; if detected, overrides normal timing to grant immediate green priority.
  2. During **Green** (`'G'`): monitors duration against queue demand; if timer expires or queue clears in adaptive mode, transitions to Yellow via `go(pick())`.
  3. During **Yellow** (`'Y'`): holds for $2.8\text{ seconds}$ before switching to All-Red (`'R'`).
  4. During **All-Red** (`'R'`): checks if vehicles are still clearing the intersection box; holds red until the junction is evacuated (or minimum clearing red expires), then promotes `cur = next` and switches to Green.

#### `private boolean ringBusy(Vehicle v)`
- **Purpose**: Checks if the roundabout circulatory carriageway is occupied before entering.
- **What it does**: Computes angular displacement `dAngle` between vehicle `v`'s entry arm and existing vehicles circling the roundabout; returns `true` if an oncoming circulating vehicle is within $1.3\text{ radians}$.

#### `void addAlert(String title, String desc, double wx, double wy, Color color, String type)`
- **Purpose**: Posts an incident notification banner and records it in history.
- **What it does**: Creates an `IncidentAlert`, adds it to `activeAlerts` (capped at 4 visible), formats a timestamped log entry, and prepends it to `alertHistory` (capped at 30 entries).

#### `boolean triggerCollision(Vehicle v1, Vehicle v2, String reason)`
- **Purpose**: Simulates a two-vehicle physical collision.
- **What it does**: Disables both vehicles, applies crash rotation angles, halts velocity, creates an `Accident` record, calls `dispatchResponder()`, and posts a `CRITICAL COLLISION DETECTED` alert banner.

#### `boolean triggerAccident(Vehicle v, String reason)`
- **Purpose**: Simulates a single-vehicle accident or mechanical breakdown.
- **What it does**: Halts vehicle `v`, sets crash deflection angle, registers an `Accident`, dispatches a responder, and posts an `ACCIDENT OCCURRED` alert banner.

#### `boolean triggerAccident()`
- **Purpose**: Automatically finds an eligible moving vehicle on the road and triggers an accident.
- **What it does**: Scans `vehicles` for non-emergency, active vehicles positioned along approach arms and invokes `triggerAccident(cand, "Hazardous Vehicle Crash")`.

#### `void generateAutoAccident()`
- **Purpose**: Autonomous incident generator creating realistic emergent collisions.
- **What it does**:
  - Scenario 1 (65% probability): Detects tailgating situations where follower and leader are in the same lane with a close gap, simulating a rear-end collision via `triggerCollision()`.
  - Scenario 2: Triggers engine fire, tire blowout, or brake lockup on a cruising vehicle.

#### `void deleteVehicle(Vehicle v)`
- **Purpose**: Removes vehicle `v` from the simulation via manual operator override.
- **What it does**: Removes `v` from `vehicles`, resolves any active accident records involving `v`, releases assigned responders, and logs a `VEHICLE REMOVED` alert.

#### `boolean changeVehicleLane(Vehicle v, int targetLane)`
- **Purpose**: Forces vehicle `v` to switch lanes on an approach or departure road.
- **What it does**: Verifies `targetLane` validity; finds corresponding route matching `targetLane` and turn intention; swaps `v.route`, recalculates world position, and posts a `LANE OVERRIDE` alert.

#### `void brakeVehicle(Vehicle v)`
- **Purpose**: Applies emergency brakes on vehicle `v`.
- **What it does**: Sets velocity to `0` and engages `breakdown = 7.0` ($7\text{ seconds}$ complete halt).

#### `void boostVehicle(Vehicle v)`
- **Purpose**: Applies nitro acceleration boost to vehicle `v`.
- **What it does**: Clears breakdowns, sets `boosted = true`, and accelerates vehicle to $1.5\times$ max speed (up to $130\text{ px/s}$).

#### `void clearAllVehicles()`
- **Purpose**: Flushes all entities and resets metrics.
- **What it does**: Clears `vehicles`, `accidents`, `activeAlerts`, zeroes queues and counters, and posts a `SIMULATION RESET` alert.

#### `void dispatchResponder(Accident acc)`
- **Purpose**: Dispatches Police or Ambulance to clear an accident.
- **What it does**: Picks Police or Ambulance, calls `getFastestLane()` to find the clearest approach route on the incident arm, verifies spawn clearance, links the responder to the accident, and spawns the vehicle.

#### `int getFastestLane(int arm, double currentS)`
- **Purpose**: Evaluates all lanes on an arm and returns the lane with the fastest, clearest travel.
- **What it does**: Loops through all lanes $0 \dots \text{laneCount}-1$, computes each lane's score via `evaluateLaneScore()`, and returns the lane with the highest score.

#### `private double evaluateLaneScore(int arm, int lane, double currentS)`
- **Purpose**: Heuristic scoring function evaluating lane congestion.
- **What it does**: Measures clearance distance to the nearest vehicle ahead, penalizes 40 points per queuing vehicle, and heavily penalizes lanes blocked by active accidents ($-1500$ points).

#### `private boolean isSafeToChangeLane(Vehicle v, int targetLane)`
- **Purpose**: Verifies that a lane change maneuver will not cause a collision.
- **What it does**: Checks all vehicles in `targetLane`; verifies that gaps to leaders ahead and followers behind satisfy safe braking distances based on relative velocities.

#### `public boolean hasRightOfWay(Vehicle v, Vehicle o)`
- **Purpose**: Anti-symmetric, deadlock-free conflict resolver for intersecting trajectories.
- **What it does**: Guaranteed strictly anti-symmetric (`hasRightOfWay(v, o) == !hasRightOfWay(o, v)`):
  1. Non-accident vehicles have priority over disabled vehicles.
  2. Responders clearing scenes have priority.
  3. Emergency vehicles have absolute priority over civilian vehicles.
  4. Vehicles already inside the intersection box have priority over vehicles outside.
  5. If both are inside, the vehicle further along its route exits first.
  6. Straight movements have priority over turning movements.
  7. Arms with active Green signals have priority over red/yellow/free-left arms.
  8. Deterministic tie-breaker: the vehicle with smaller `id` (spawned earlier) yields or moves first.

#### `void step(double dt)`
- **Purpose**: Primary physics simulation loop executed 60 times per second.
- **What it does**:
  1. Updates signal timing, queue counters, and sidewalk community pedestrians (`FootpathPerson.update`).
  2. Spawns and advances zebra crossing pedestrians; despawns them upon crossing completion.
  3. Decrements active alert banner display timers.
  4. Runs autonomous accident generation timer.
  5. Checks physical 2D collision overlaps between moving vehicles.
  6. Advances emergency clearance: when responder arrives within $32\text{ px}$ of the wreck, holds for $4.5\text{ seconds}$ to attend to the scene, tows away victim vehicles, reopens the lane, and increments `accidentsCleared`.
  7. Spawns new vehicles according to traffic density rate.
  8. Evaluates dynamic lane switching for emergency vehicles bypassing jams and vehicles avoiding accidents ahead.
  9. Executes the **Intelligent Driver Model (IDM)** car-following physics:
     - Longitudinal same-lane leader following.
     - Spatial 2D crossing conflict detection with asymmetric `hasRightOfWay` yielding.
     - **"Don't Block the Box" (Yellow Box) Rule**: Prevents vehicles from entering the intersection if the interior is jammed or the exit lane is blocked.
     - Zebra crossing pedestrian yielding.
     - Anti-deadlock creep: Forces forward creep if a vehicle is stranded inside the junction for $> 1.5\text{ seconds}$.
     - Clamps acceleration and deceleration limits.
  10. Enforces **hard non-penetration guards** to guarantee vehicles never clip into the vehicle ahead.
  11. Updates cumulative wait time, emissions ($\text{CO}_2$), and removes vehicles exiting the map.

---

## 8. `Renderer3D.java`

A 3D isometric and perspective projection rendering engine built purely on Java AWT and Swing `Graphics2D`. Features depth sorting (Painter's algorithm), directional sun lighting, soft vehicle shadows, procedural urban diorama scenery, vehicle variety rendering, emergency lighting, and an on-screen HUD.

### Enums & Inner Classes
- **`CameraPreset`**: Preset views: `ISOMETRIC` ($-45^\circ$ yaw, $36^\circ$ pitch), `ANGLED` ($-30^\circ$ yaw, $46^\circ$ pitch), `TOP_DOWN` ($0^\circ$ yaw, $90^\circ$ pitch).
- **`ScreenPt`**: Projected screen coordinates `(sx, sy)` and view `depth`.
- **`Renderable3D`**: Holder for depth and a `RenderAction` lambda for back-to-front sorting.
- **`HudButton`**: Interactive top navigation bar button.
- **`AlertClickArea`**: Bounding box for clickable alert banner buttons.
- **`RoadCorner`**: Geometric corner coordinates between junction arms.
- **`SceneryBuilding`**: Procedural 3D building with roof equipment and shaded facades.
- **`SceneryTree`**: Procedural 3D tree with trunk and dual foliage blocks.
- **`StreetLamp`**: Procedural 3D street light post with light bloom on the sidewalk.

### Functions & Methods
#### `Renderer3D()`
- **Purpose**: Constructor initializing camera and HUD elements.
- **What it does**: Calls `initHudButtons()` to set up the top navigation toolbar.

#### `private void initHudButtons()`
- **Purpose**: Initializes interactive HUD buttons.
- **What it does**: Instantiates buttons for 3D Isometric, 3D Cinematic, Top-Down 2D, Orbit toggle, and Reset View.

#### `void setPreset(CameraPreset preset)`
- **Purpose**: Applies a predefined camera configuration.
- **What it does**: Updates `yaw`, `pitch`, `zoom`, resets panning offset, and disables auto-orbit.

#### `void toggleOrbit()` / `private void updateOrbitButtonText()`
- **Purpose**: Toggles continuous 360-degree turntable camera rotation.
- **What it does**: Inverts `autoOrbit` boolean and updates the button label ("Orbit: ON" / "Orbit: OFF").

#### `void resetCamera()`
- **Purpose**: Restores default camera state.
- **What it does**: Invokes `setPreset(CameraPreset.ISOMETRIC)`.

#### `void focusOn(double wx, double wy, int width, int height)`
- **Purpose**: Smoothly centers the camera view onto world coordinates `(wx, wy)`.
- **What it does**: Rotates world coordinates into camera space and sets `panX` and `panY` so the target appears at the canvas center.

#### `Vehicle pickVehicle(int mouseX, int mouseY, int width, int height, Simulation sim)`
- **Purpose**: Selects a vehicle clicked by the user on the 3D canvas.
- **What it does**: Projects all active vehicles to screen coordinates, checks screen distance against a $32\text{ px}$ threshold, and selects the closest vehicle with the nearest depth.

#### `void attachControls(JComponent canvas)`
- **Purpose**: Binds interactive mouse and wheel listeners to the canvas.
- **What it does**:
  - `mousePressed`: Detects clicks on HUD toolbar buttons, alert banner "View Site" buttons, or prepares for canvas dragging.
  - `mouseDragged`: Rotates yaw/pitch on left-drag; pans on right-drag.
  - `mouseReleased`: If click did not involve significant dragging, picks and selects vehicles on the map, notifying `vehicleSelectListener`.
  - `mouseMoved`: Updates hover states for HUD buttons and sets hand cursor over interactive elements.
  - `mouseWheelMoved`: Applies smooth zoom scaling clamped between $0.4\times$ and $3.2\times$.

#### `ScreenPt project(double x, double y, double z, double cx, double cy, double scale)`
- **Purpose**: Core 3D-to-2D perspective and isometric coordinate transformation.
- **What it does**:
  1. Rotates `(x, y)` by `yaw` into camera space: `rx = x*cosY - y*sinY`, `ry = x*sinY + y*cosY`.
  2. Tilts `ry` and `z` by `pitch`.
  3. Applies zoom scale and center pan offsets to produce screen coordinates `(sx, sy)`.
  4. Calculates depth along the camera optical axis (`ry*cosP - z*sinP`) for depth sorting.

#### `Color shadeColor(Color c, double factor)`
- **Purpose**: Applies lighting brightness multipliers to RGB colors.
- **What it does**: Scales RGB channels by `factor` and clamps values to $[0, 255]$.

#### `double computeShading(double nx, double ny, double nz)`
- **Purpose**: Computes Lambertian directional sun lighting for a 3D surface normal.
- **What it does**: Computes dot product between normal vector and directional sun vector `SUN = {-0.48, -0.56, 0.67}` and clamps the resulting illumination factor between $0.42$ and $1.28$.

#### `void render(Graphics2D g, int width, int height, Simulation sim)`
- **Purpose**: Master render entry point executing the graphics pipeline each frame.
- **What it does**:
  1. Increments `yaw` if `autoOrbit` is active.
  2. Sets rendering hints for antialiasing and bilinear interpolation.
  3. Rebuilds scenery cache if junction layout changed.
  4. Draws background dark gradient and 3D diorama floating base slab.
  5. Draws asphalt roads, curbs, paved footpaths, zebra crossings, and stop lines.
  6. Collects all elevated 3D objects into `depthList`:
     - Buildings, trees, and street lamps.
     - 3D traffic light posts and visors.
     - Zebra crossing pedestrians.
     - Sidewalk community people, dog walkers, and dogs.
     - Vehicles with custom 3D bodies and details.
  7. Sorts `depthList` descending by depth (Painter's algorithm: farthest rendered first).
  8. Renders all elevated objects.
  9. Overlays top glassmorphic HUD toolbar, telemetry badges, navigation compass, and alert banners.

#### `private void drawBackground(Graphics2D g, int w, int h)`
- **Purpose**: Renders the dark ambient gradient backdrop.
- **What it does**: Fills canvas with a gradient from `#2A1C0E` to `#160E07`.

#### `private void drawDioramaBase(Graphics2D g, double cx, double cy, double scale)`
- **Purpose**: Renders the 3D floating diorama slab supporting the road network.
- **What it does**: Generates a 24-sided polygonal cylinder with extruded cliff faces shaded according to sun angle, topped with a grass surface.

#### `private RoadCorner computeRoadCorner(Junction j, int i, int next, double hw)`
- **Purpose**: Computes intersection corner vertices where adjacent road arms meet.
- **What it does**: Calculates the 2D ray intersection of arm edge vectors to form seamless junction corner plazas.

#### `private void drawRoadsAndFootpaths(Graphics2D g, Simulation sim, double cx, double cy, double scale)`
- **Purpose**: Renders the asphalt road surfaces, stone curbs, footpaths, and lane markings.
- **What it does**:
  - For roundabouts: renders central raised island, circular asphalt ring, entry arms, and outer curved curbs.
  - For standard intersections: renders center intersection asphalt polygon, approach arm slabs, curbs, and footpaths.
  - Renders yellow double centerlines, dashed white lane dividers, zebra crossings, and stop lines.

#### `private void drawPavedFootpath(...)` / `private void drawRoadCurb3D(...)`
- **Purpose**: Renders raised sidewalk pavements and roadside stone curbs.
- **What it does**: Renders top horizontal paved walkway surfaces and vertical curb faces with proper face winding.

#### `private void drawAsphaltRing(...)` / `private void drawCurvedCurbAndFootpath(...)`
- **Purpose**: Renders smooth circular geometry for roundabouts.
- **What it does**: Subdivides circles into angular segments, rendering asphalt quads and curved curb segments.

#### `private void drawRaisedIsland(...)`
- **Purpose**: Renders central roundabout island.
- **What it does**: Extrudes a raised circular stone curb topped with manicured grass and ornamental flowerbed ring.

#### `private void drawCenterDoubleLine(...)` / `private void drawDashedLaneLine(...)`
- **Purpose**: Renders road lane divider markings.
- **What it does**: Renders dual yellow stripes along road centerlines and dashed white lines between adjacent travel lanes.

#### `private void drawZebraCrossing3D(...)`
- **Purpose**: Renders zebra pedestrian crossings across road arms.
- **What it does**: Renders white zebra crossing stripes across lanes at `CROSSING_OFFSET`.

#### `private void drawVehicle3D(Graphics2D g, Vehicle v, double cx, double cy, double scale)`
- **Purpose**: Dispatcher rendering custom 3D models for all 9 vehicle types.
- **What it does**:
  1. Renders ground shadow, vehicle headlights, and accident smoke/cones if wrecked.
  2. Invokes vehicle-specific rendering methods (`drawCar3D`, `drawTaxi3D`, `drawBike3D`, `drawCycle3D`, `drawBus3D`, `drawTruck3D`, `drawPolice3D`, `drawAmbulance3D`, `drawFireTruck3D`).
  3. Renders selection highlight bracket and telemetry badge if vehicle is selected.

#### `private void drawSelectionHighlight(...)`
- **Purpose**: Renders visual indicator around user-selected vehicle.
- **What it does**: Draws pulsating bounding ring, corner reticle brackets, and an overhead name/speed badge.

#### Specific Vehicle 3D Model Renderers:
- **`drawCar3D`**: Renders sedan car body, passenger cabin, windows, and 4 wheels.
- **`drawTaxi3D`**: Renders yellow cab with illuminated roof sign and black/white checkerboard trim.
- **`drawBike3D`**: Renders motorcycle frame, wheels, handlebars, and rider with helmet.
- **`drawCycle3D`**: Renders slender bicycle frame, spinning wheels, and cyclist figure.
- **`drawBus3D`**: Renders transit bus body, destination display LED sign, and passenger windows.
- **`drawTruck3D`**: Renders heavy semi-truck cab, cargo container trailer, and rear loading doors.
- **`drawPolice3D`**: Renders black/white police cruiser, door emblem star, and strobe lightbar.
- **`drawAmbulance3D`**: Renders medical emergency van with Red Cross emblems and flashing strobes.
- **`drawFireTruck3D`**: Renders crimson red fire truck, chrome trim, roof extension ladder, and siren bar.

#### Vehicle Component & Effect Helpers:
- **`drawAccidentScene3D`**: Renders yellow hazard flashers, rising smoke particle plumes, and orange/white traffic warning cones around disabled vehicles.
- **`draw4Wheels`**: Renders 4 dark rubber tires.
- **`drawVehicleShadow`**: Renders soft translucent elliptical ground contact shadow beneath vehicles.
- **`drawHeadlightBeams`**: Renders projected translucent yellow/white light beams illuminating road ahead.
- **`drawCabinWindows`**: Renders tinted glass window panes on vehicle cabins.
- **`drawVehicleLamps`**: Renders glowing front headlights and rear red brake lamps.
- **`drawEmergencyLightbar`**: Renders alternating blue/red emergency roof strobes.

#### `private void drawTrafficSignal3D(...)`
- **Purpose**: Renders 3D traffic light posts.
- **What it does**: Draws vertical signal post, signal head housing, protective light visors, and illuminated Red, Amber, and Green lens bulbs based on current arm signal state.

#### `private void drawPedestrian3D(...)`
- **Purpose**: Renders pedestrians crossing at zebra crossings.
- **What it does**: Draws body, head, and animated swinging legs matching crossing progress.

#### `private void drawFootpathPerson3D(...)`
- **Purpose**: Renders sidewalk community citizens.
- **What it does**: Renders walkers with animated strides, conversing pairs with animated gesturing hands, and dog owners with leashes connected to walking pet dogs.

#### `private void drawDog3D(...)`
- **Purpose**: Renders animated 3D pet dog.
- **What it does**: Renders dog body, 4 walking legs, snout head, and animated wagging tail.

#### `public void fillQuad3D(...)`
- **Purpose**: Core 3D quad polygon rasterizer with backface culling and directional shading.
- **What it does**: Projects 4 world vertices to screen space, calculates signed area for backface culling, applies Lambertian sun shading, and fills the polygon.

#### `public void drawBox3D(...)`
- **Purpose**: Core 3D rectangular prism (box) renderer.
- **What it does**: Computes rotated corner coordinates based on heading, and renders 4 vertical side quads and 1 top quad with shading.

#### `private void drawLineQuad3D(...)`
- **Purpose**: Renders an extruded 3D road line segment.
- **What it does**: Calculates orthogonal thickness offsets and renders a horizontal quad at height `z`.

#### `public static boolean isRoadCollision(double x, double y, double clearance, Junction j)`
- **Purpose**: Collision test preventing procedural scenery from clipping roads or sidewalks.
- **What it does**: Checks point `(x, y)` against junction center plaza, roundabout rings, and all arm road corridors with safety clearance.

#### `private void rebuildScenery(Junction j)`
- **Purpose**: Procedurally generates urban scenery tailored to the junction layout.
- **What it does**: Scans open sector angles between road arms and places varied buildings, trees, and street lamps without overlapping roads or walkways.

#### `private void drawHUD(Graphics2D g, int width, int height, Simulation sim)`
- **Purpose**: Renders top glassmorphic control and telemetry header bar.
- **What it does**: Renders full-width translucent bar, branding emblem, camera mode pill badge, HUD buttons (Isometric, Cinematic, 2D, Orbit, Reset), telemetry pills (Cars count, Active Incidents), and navigation compass.

#### `public void drawAlertBanners(Graphics2D g, int width, int height, Simulation sim)`
- **Purpose**: Renders interactive incident alert notification banners on screen.
- **What it does**: Renders top floating alert cards with glowing borders, incident vector icons, title, description, timeout progress bar, and clickable "View Site" camera focus buttons.

#### `private void drawCompass(Graphics2D g, int cx, int cy)`
- **Purpose**: Renders 3D orientation compass.
- **What it does**: Renders compass dial and rotating red/white North indicator needle aligned with camera `yaw`.

---

## 9. `Main.java`

The desktop application entry point and user interface shell. Implements a responsive layout featuring a card-based control sidebar, interactive telemetry dashboard, and simulation loop.

### Inner Classes
- **`ScrollableSidebar`**: Specialized `JPanel` implementing `Scrollable` that tracks viewport width to eliminate horizontal scroll bar jitter.
- **`ModernScrollBarUI`**: Sleek custom scrollbar UI matching the Espresso & Champagne Gold theme.
- **`SimCanvas`**: Custom Swing panel that delegates painting to `Renderer3D.render` and hosts mouse controls.

### Fields
- Color tokens (`COLOR_PRIMARY_BROWN`, `COLOR_PRIMARY_GOLD`, `BG_SIDEBAR`, `CARD_BG`, `CARD_BORDER`, `ACCENT_CYAN`, `ACCENT_EMERALD`, `ACCENT_ROSE`, etc.).
- Widgets for flow controls, vehicle override actions, layout selectors, incident monitors, and KPI metrics.

### Functions & Methods
#### `Main()`
- **Purpose**: Main application constructor constructing the entire desktop GUI.
- **What it does**:
  1. Configures window properties, title, minimum size ($1100 \times 720$), and default close operation.
  2. Initializes `Simulation` with a 4-Way single-lane junction and creates `SimCanvas`.
  3. Constructs the card-based sidebar:
     - **Branding Header**: Title banner and online status indicator.
     - **Card 0 (Simulation Flow Control)**: Engine status, Start/Pause/Resume buttons, Reset button, Sim Speed dropdown ($0.5\times \dots 3.0\times$).
     - **Card 1 (Junction & Traffic Flow)**: Junction layout dropdown, Lane count dropdown, Traffic density dropdown, Pedestrian crowd dropdown, Signal mode dropdown, and Free Left turn checkbox.
     - **Card 2 (Vehicle Dispatcher)**: Vehicle type selector, manual Spawn button, and quick emergency dispatch buttons (Police, Medic, Fire).
     - **Card 3 (Selected Vehicle Manual Override)**: Live telemetry card for clicked vehicle, Delete button, Left/Right Lane switch buttons, Emergency Halt button, Nitro Boost button, Force Crash button, and Track Camera button.
     - **Card 4 (Incidents & Collision Monitor)**: Auto-accident interval dropdown ($12\text{s}, 25\text{s}, 45\text{s}$, or Off), manual Trigger Accident button, incident status badge, and real-time scrollable Alert Feed log.
     - **Card 5 (Live Simulation Metrics)**: KPI grid (Active Cars, Exited Cars, Avg Wait Time, $\text{CO}_2$ Emissions) and visual per-arm incoming queue progress bars.
  4. Wraps sidebar in a custom `JScrollPane` and combines with canvas via a resizable `JSplitPane`.
  5. Connects `renderer3D.vehicleSelectListener` to update override UI and trigger right-click context menus.
  6. Attaches global keyboard shortcuts (`1-6`, `P`, `N`, `M`, `H`, `F`, `A`, `E`, `L`, `C`, `R`, `X`, `SPACE`, `DELETE`).
  7. Starts 60 FPS Swing animation timer (`new Timer(16, ...)`), advancing simulation physics via `sim.step(dt * simSpeed)` and updating statistics.

#### `private void updateFlowStatus()`
- **Purpose**: Refreshes sidebar flow status indicator label and icon.
- **What it does**: Sets label text and color to RUNNING (Green), PAUSED (Amber), or STOPPED (Slate).

#### `private void updateSelectedVehicleUI()`
- **Purpose**: Refreshes telemetry displayed in the Selected Vehicle Override sidebar card.
- **What it does**: Displays vehicle name, ID, speed in km/h, wait time, arm and lane location, and operational status; enables or disables lane change buttons based on available adjacent lanes.

#### `private void showVehicleContextMenu(Vehicle v, int screenX, int screenY)`
- **Purpose**: Displays an interactive popup context menu when a vehicle is selected.
- **What it does**: Builds a popup menu offering Delete Vehicle, Switch to Left/Right Lane, Emergency Brake, Nitro Speed Boost, Force Collision, and Track Camera; shows menu at screen coordinates `(screenX, screenY)`.

#### `private JMenuItem createStyledMenuItem(String text, UiIcon.Type iconType, Color fg)`
- **Purpose**: Factory method for styled popup context menu items.
- **What it does**: Creates a `JMenuItem` styled with vector icon, custom background, and foreground color.

#### `private JPanel createCard(UiIcon.Type iconType, String title, Color accent)`
- **Purpose**: Factory creating styled card containers for sidebar sections.
- **What it does**: Builds a rounded, bordered card panel with header icon, title, and divider line.

#### `private JPanel createInputRow(UiIcon.Type iconType, String labelText, JComponent input)`
- **Purpose**: Factory structuring labeled form rows in sidebar cards.
- **What it does**: Pairs an icon and label with an interactive control (combo box, text field).

#### `private JComboBox<String> createStyledCombo(String[] items)`
- **Purpose**: Factory creating themed dropdown menus.
- **What it does**: Creates a `JComboBox` with custom dark styling and cell renderer.

#### `private JCheckBox createStyledCheckBox(String text, boolean sel)`
- **Purpose**: Factory creating styled checkboxes.
- **What it does**: Returns a themed `JCheckBox` with custom font and colors.

#### `private JButton createStyledButton(String text, UiIcon.Type iconType, Color bg, Color fg)`
- **Purpose**: Factory creating primary action buttons with hover animations.
- **What it does**: Returns a button with vector icon, rounded border, and mouse hover brightness transitions.

#### `private JButton createCompactButton(String text, UiIcon.Type iconType, Color bg, Color fg)`
- **Purpose**: Factory creating compact grid buttons with hover animations.
- **What it does**: Creates space-efficient buttons for multi-column button grids.

#### `private JLabel createKpiBox(JPanel parent, UiIcon.Type iconType, String title, String initialVal, Color accent)`
- **Purpose**: Factory creating metric KPI stat display boxes.
- **What it does**: Creates a telemetry card with top accent bar, vector icon, title label, and prominent value label; adds it to `parent` and returns the value label.

#### `private void spawnSelectedVehicle()`
- **Purpose**: Spawns a vehicle matching the sidebar dispatcher dropdown selection.
- **What it does**: Maps dropdown index to the appropriate `Vehicle.Type` and calls `sim.spawn()`.

#### `private void switchJunction()`
- **Purpose**: Rebuilds the simulation when junction layout or lane count is changed.
- **What it does**: Preserves current user settings (traffic rate, signal mode, free-left setting, pedestrian density, flow state, auto-accident intervals), instantiates a new `Simulation` with the new junction geometry, and resets vehicle selection.

#### `private void updateStats()`
- **Purpose**: Refreshes telemetry KPI labels, incident counters, alert feed, and arm queue bars.
- **What it does**: Updates active cars, exit count, average wait, $\text{CO}_2$ emissions, incident counts, syncs `alertListModel` with `sim.alertHistory`, updates live telemetry for any selected vehicle, and renders ASCII queue bars (`■■■□□□□□`) for each arm.

#### `public static void main(String[] a)`
- **Purpose**: Application entry point.
- **What it does**: Calls `SwingUtilities.invokeLater(Main::new)` to safely instantiate the GUI on the Swing Event Dispatch Thread (EDT).

---

## Authors & Credits
- **PAARI DK** (24PD26)
- **S SUWETHA** (24PD34)
