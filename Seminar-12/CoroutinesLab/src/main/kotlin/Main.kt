import kotlinx.coroutines.*
import kotlin.system.measureTimeMillis

fun main() {
    println("--- Task 1"); task1()
    println("--- Task 2"); task2()
    println("--- Task 3"); task3()
    println("--- Task 4"); task4()
    println("--- Task 5"); task5()
}

// Task 1. First coroutine
fun task1() {
    runBlocking {
        launch { delay(200); println("A done") }
        launch { delay(100); println("B done") }
        println("Start")
    }
    println("with Thread.sleep():")
    runBlocking {
        launch { Thread.sleep(200); println("A done") }
        launch { Thread.sleep(100); println("B done") }
        println("Start")
    }
}

// Task 2. suspend function with n tries
var calls = 0

suspend fun fetchName(): String? {
    delay(100)
    calls++
    return if (calls <= 2) null else "Ada"
}

suspend fun showUser(n: Int) {
    calls = 0
    for (k in 1..n) {
        val name = fetchName()
        if (name != null) {
            println("User: $name")
            return
        }
        println("try $k failed")
    }
    println("Server is down, show cached user")
}

fun task2() = runBlocking {
    println("n = 3"); showUser(3)
    println("n = 2"); showUser(2)
}

// Task 3. Control coroutine with Job
fun CoroutineScope.startTicks() = launch {
    try {
        repeat(5) {
            println("tick $it")
            delay(100)
        }
    } finally {
        println("cleanup")
    }
}

fun task3() = runBlocking {
    val job = startTicks()
    delay(250)
    job.cancelAndJoin()
    println("isCancelled=${job.isCancelled}")

    println("with join():")
    val second = startTicks()
    second.join()
    println("isCompleted=${second.isCompleted}, isCancelled=${second.isCancelled}")
}

// Task 4. Load name and age with async
suspend fun loadName(): String { delay(100); return "Ada" }
suspend fun loadAge(): Int { delay(100); return 36 }

fun task4() = runBlocking {
    val oneByOne = measureTimeMillis {
        val name = loadName()
        val age = loadAge()
        println("$name, $age")
    }
    println("one by one: $oneByOne ms")

    val together = measureTimeMillis {
        val name = async { loadName() }
        val age = async { loadAge() }
        println("${name.await()}, ${age.await()}")
    }
    println("async, await later: $together ms")

    val awaitAtOnce = measureTimeMillis {
        val name = async { loadName() }.await()
        val age = async { loadAge() }.await()
        println("$name, $age")
    }
    println("async + await right away: $awaitAtOnce ms")
}

// Task 5. Find thread of each dispatcher
fun threadName(): String = Thread.currentThread().name

@OptIn(ExperimentalCoroutinesApi::class, DelicateCoroutinesApi::class)
fun task5() = runBlocking {
    launch(Dispatchers.Default) { println("Default: ${threadName()}") }.join()
    launch(Dispatchers.IO) { println("IO: ${threadName()}") }.join()
    launch(Dispatchers.Unconfined) {
        println("Unconfined before delay: ${threadName()}")
        delay(50)
        println("Unconfined after delay: ${threadName()}")
    }.join()
    val myThread = newSingleThreadContext("MyThread")
    launch(myThread) {
        println("MyThread before delay: ${threadName()}")
        delay(50)
        println("MyThread after delay: ${threadName()}")
    }.join()
    myThread.close()
    launch { println("No dispatcher: ${threadName()}") }.join()
}
