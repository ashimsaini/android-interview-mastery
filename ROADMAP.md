# Android Interview Preparation Roadmap

[English guide](docs/en/README.md) · [Hinglish guide](docs/hinglish/README.md)

The roadmap moves from programming-language foundations to Android internals, architecture, system design, and technical leadership.

## Phase 1 — Java, Kotlin, and JVM foundations

### Java fundamentals
- JVM, JDK, JRE, compilation, and bytecode
- Primitive values, reference values, stack frames, and heap objects
- Object lifecycle, reachability, and garbage collection
- Pass-by-value, reference copying, mutation, and reassignment
- String immutability, String Pool, `==`, and `.equals()`
- `equals()` and `hashCode()`
- OOP, inheritance, composition, and polymorphism
- Collections, ArrayList, HashMap internals, and generics
- Reflection and streams
- Threads, synchronization, volatile, locks, executors, and CompletableFuture

### Kotlin
- Null safety and type system
- Classes, properties, data/sealed/value classes
- Functions, lambdas, extension functions, and scope functions
- Inline, noinline, crossinline, and reified
- Generics, variance, star projections, and type erasure
- Delegation, DSLs, collections, and sequences

### Java/Kotlin interoperability and JVM
- Compilation, bytecode, platform types, and JVM annotations
- SAM conversion and default arguments
- Class loading, JVM and Android ART
- DEX, D8, R8, and coroutine state-machine overview

## Phase 2 — Asynchronous and reactive programming

### Coroutines
- Suspend functions, continuations, and state machines
- launch, async, Deferred, CoroutineContext, and Job
- Structured concurrency, scopes, and dispatchers
- Cancellation and exception propagation
- Mutex, Semaphore, Channel, race conditions, and testing

### Flow
- Cold and hot streams
- Flow builders and operators
- combine, zip, merge, and flatMap variants
- flowOn, buffer, conflate, and collectLatest
- StateFlow, SharedFlow, stateIn, and shareIn
- callbackFlow, channelFlow, cancellation, and testing

## Phase 3 — Android platform and performance
- Android architecture: Linux kernel, HAL, native libraries, ART, and framework
- Zygote, system services, processes, and components
- Activity/Fragment lifecycle, process death, tasks, and back stack
- Main thread, Handler, Looper, MessageQueue, Binder, and IPC
- Services, WorkManager, JobScheduler, Doze, and background restrictions
- Memory, GC, leaks, bitmaps, ANRs, startup, rendering, jank, and profiling

## Phase 4 — UI development
- XML Views, ViewGroup, LayoutInflater, and custom views
- Measure/layout/draw, touch dispatch, RecyclerView, and DiffUtil
- ViewBinding, DataBinding, themes, and resources
- Compose runtime, composition, recomposition, state, and effects
- Stability, skipping, LazyColumn, navigation, testing, and performance

## Phase 5 — Application engineering
- ViewModel, Lifecycle, Navigation, Room, DataStore, Paging, and WorkManager
- HTTP, Retrofit, OkHttp, interceptors, authentication, and token refresh
- WebSockets, caching, pagination, retries, and API versioning
- Dagger, Hilt, Koin, scopes, qualifiers, and generated graphs
- MVVM, MVI, Clean Architecture, SOLID, design patterns, and offline-first
- Modularization and architecture decision records

## Phase 6 — Senior/Lead engineering
- Mobile system design and non-functional requirements
- Reliability, scalability, consistency, latency, and security trade-offs
- Unit, integration, UI, instrumentation, and performance testing
- Android security, Keystore, TLS, permissions, and exported components
- Gradle, build variants, R8, signing, CI/CD, releases, and monitoring
- Technical leadership, code review, mentoring, migrations, and production debugging
- Native Android vs Flutter, React Native, and Kotlin Multiplatform trade-offs

## Revision cycle

Revisit a topic after 1, 3, 7, and 14 days. Adjust the intervals based on recall and performance. Do not move on just because you have read the explanation: move on when you can solve a new example independently and explain why it behaves that way.
