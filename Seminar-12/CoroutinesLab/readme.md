# CoroutinesLab

Seminar 12, part B. Kotlin/JVM, kotlinx-coroutines-core 1.10.2. All five tasks run from `main()` in `Main.kt`.

## Task 1. runBlocking, launch, delay

```
Start
B done
A done
```

With `Thread.sleep()` the order becomes Start, A, B. Sleep holds the only thread, so B cannot start until A is finished.

## Task 2. n tries

```
n = 3
try 1 failed
try 2 failed
User: Ada
n = 2
try 1 failed
try 2 failed
Server is down, show cached user
```

Calling `fetchName()` from a normal function does not compile:

```
Suspend function 'suspend fun fetchName(): String?' can only be called from a coroutine or another suspend function.
```

## Task 3. Job

```
tick 0
tick 1
tick 2
cleanup
isCancelled=true
```

Three ticks get printed because they come at 0, 100 and 200 ms and the cancel comes at 250 ms. With `join()` all five print and the job ends with `isCompleted=true, isCancelled=false`.

## Task 4. async

| How | Time |
|---|---|
| one by one | 232 ms |
| async, await later | 122 ms |
| async + await right away | 224 ms |

In the last case `await()` waits for the name before the second `async` is even created. So it is the same as calling them one by one.

## Task 5. Threads

```
Default: DefaultDispatcher-worker-1
IO: DefaultDispatcher-worker-1
Unconfined before delay: main
Unconfined after delay: kotlinx.coroutines.DefaultExecutor
MyThread before delay: MyThread
MyThread after delay: MyThread
No dispatcher: main
```

Default and IO show the same worker name because they share threads. Unconfined starts on main, but after `delay()` it continues on whatever thread woke it up.
