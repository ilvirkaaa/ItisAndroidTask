package com.example.firstapp

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.firstapp.ui.theme.FirstAppTheme
import kotlinx.coroutines.*
import kotlin.math.roundToInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

// Exceptions
class ToastException(message: String) : Exception(message)
class SnackbarException(message: String) : Exception(message)
class ResetSettingsException(message: String) : Exception(message)

// Dispatcher options
enum class DispatcherOption(val titleResId: Int) {
    DEFAULT(R.string.dispatcher_default),
    IO(R.string.dispatcher_io),
    MAIN(R.string.dispatcher_main)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FirstAppTheme {
                CoroutineDemoScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoroutineDemoScreen() {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var sliderValue by remember { mutableStateOf(50f) }
    var selectedDispatcher by remember { mutableStateOf(DispatcherOption.DEFAULT) }

    var isSequential by remember { mutableStateOf(true) }
    var isParallel by remember { mutableStateOf(false) }
    var isLazyStart by remember { mutableStateOf(false) }

    var isRunning by remember { mutableStateOf(false) }
    var jobs by remember { mutableStateOf<List<Job>>(listOf()) }
    var runInBackground by remember { mutableStateOf(true) }
    var lastStoppedJobsCount by remember { mutableStateOf(0) }

    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    fun resetSettingsToDefault() {
        sliderValue = 50f
        selectedDispatcher = DispatcherOption.DEFAULT
        isSequential = true
        isParallel = false
        isLazyStart = false
    }

    fun dispatcherFromOption(option: DispatcherOption): CoroutineDispatcher =
        when (option) {
            DispatcherOption.DEFAULT -> Dispatchers.Default
            DispatcherOption.IO -> Dispatchers.IO
            DispatcherOption.MAIN -> Dispatchers.Main
        }

    // Работа в бэкграунде
    DisposableEffect(lifecycleOwner, runInBackground, jobs) {
        val observer = LifecycleEventObserver { _: LifecycleOwner, event: Lifecycle.Event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (!runInBackground) {
                        val cancelledCount = jobs.count { it.isActive }
                        if (cancelledCount > 0) {
                            jobs.forEach { it.cancel() }
                            lastStoppedJobsCount = cancelledCount
                            isRunning = false
                        }
                    }
                }

                Lifecycle.Event.ON_START -> {
                    if (!runInBackground && lastStoppedJobsCount > 0 && !isRunning) {
                        val dispatcher = dispatcherFromOption(selectedDispatcher)
                        val countToRestart = lastStoppedJobsCount

                        isRunning = true

                        scope.launch(Dispatchers.Main) {
                            val parentJob = Job()
                            val launchScope = CoroutineScope(dispatcher + parentJob)
                            val start =
                                if (isLazyStart) CoroutineStart.LAZY else CoroutineStart.DEFAULT

                            val newJobs = if (isSequential) {
                                (0 until countToRestart).map {
                                    launchScope.launch(start = start) {
                                        runSingleCoroutineWithRandomDelay(
                                            context,
                                            snackbarHostState,
                                            onResetToDefaults = { resetSettingsToDefault() }
                                        )
                                    }
                                }
                            } else {
                                List(countToRestart) {
                                    launchScope.launch(start = start) {
                                        runSingleCoroutineWithRandomDelay(
                                            context,
                                            snackbarHostState,
                                            onResetToDefaults = { resetSettingsToDefault() }
                                        )
                                    }
                                }
                            }

                            jobs = newJobs

                            if (isLazyStart) {
                                newJobs.forEach { it.start() }
                            }

                            newJobs.joinAll()

                            jobs = listOf()
                            lastStoppedJobsCount = 0
                            isRunning = false
                        }
                    }
                }

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                stringResource(
                    R.string.label_coroutine_count,
                    sliderValue.toInt()
                )
            )

            Slider(
                value = sliderValue,
                onValueChange = { new ->
                    val stepped = (new / 5).roundToInt() * 5
                    sliderValue = stepped.coerceIn(10, 100).toFloat()
                },
                valueRange = 10f..100f,
                steps = ((100 - 10) / 5) - 1
            )

            DispatcherDropdown(
                selected = selectedDispatcher,
                onSelected = { selectedDispatcher = it }
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.label_sequential))
                    Switch(
                        checked = isSequential,
                        onCheckedChange = {
                            if (!isSequential) {
                                isSequential = true
                                isParallel = false
                            }
                        }
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.label_parallel))
                    Switch(
                        checked = isParallel,
                        onCheckedChange = {
                            if (!isParallel) {
                                isParallel = true
                                isSequential = false
                            }
                        }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.label_lazy_start))
                Switch(
                    checked = isLazyStart,
                    onCheckedChange = { isLazyStart = it }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.label_background_mode))
                Switch(
                    checked = runInBackground,
                    onCheckedChange = { runInBackground = it }
                )
            }

            Spacer(Modifier.height(16.dp))

            if (isRunning) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = {
                                val cancelledCount = jobs.count { it.isActive }
                                jobs.forEach { it.cancel() }

                                Toast.makeText(
                                    context,
                                    context.getString(
                                        R.string.toast_cancelled,
                                        cancelledCount
                                    ),
                                    Toast.LENGTH_SHORT
                                ).show()

                                jobs = listOf()
                                isRunning = false
                            }
                        ) {
                            Text(stringResource(R.string.btn_cancel))
                        }
                    }

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Button(
                    onClick = {
                        val count = sliderValue.toInt()
                        val dispatcher = dispatcherFromOption(selectedDispatcher)

                        isRunning = true

                        scope.launch(Dispatchers.Main) {
                            val parentJob = Job()
                            val launchScope = CoroutineScope(dispatcher + parentJob)
                            val start =
                                if (isLazyStart) CoroutineStart.LAZY else CoroutineStart.DEFAULT

                            val newJobs = if (isSequential) {
                                (0 until count).map {
                                    launchScope.launch(start = start) {
                                        runSingleCoroutineWithRandomDelay(
                                            context,
                                            snackbarHostState,
                                            onResetToDefaults = { resetSettingsToDefault() }
                                        )
                                    }
                                }
                            } else {
                                List(count) {
                                    launchScope.launch(start = start) {
                                        runSingleCoroutineWithRandomDelay(
                                            context,
                                            snackbarHostState,
                                            onResetToDefaults = { resetSettingsToDefault() }
                                        )
                                    }
                                }
                            }

                            jobs = newJobs

                            if (isLazyStart) {
                                newJobs.forEach { it.start() }
                            }

                            newJobs.joinAll()

                            jobs = listOf()
                            isRunning = false
                        }
                    }
                ) {
                    Text(stringResource(R.string.btn_start))
                }
            }
        }
    }
}

@Composable
fun DispatcherDropdown(
    selected: DispatcherOption,
    onSelected: (DispatcherOption) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(text = stringResource(id = selected.titleResId))
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DispatcherOption.values().forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(id = option.titleResId)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

suspend fun runSingleCoroutineWithRandomDelay(
    context: Context,
    snackbarHostState: SnackbarHostState,
    onResetToDefaults: () -> Unit
) {
    try {
        val delaySeconds = (1..10).random()
        delay(delaySeconds * 1000L)

        if (delaySeconds >= 7) {
            val chance = (1..100).random()
            if (chance <= 30) {
                when ((1..3).random()) {
                    1 -> throw ToastException("Toast")
                    2 -> throw SnackbarException("Snackbar")
                    3 -> throw ResetSettingsException("Reset")
                }
            }
        }
    } catch (e: ToastException) {
        withContext(Dispatchers.Main) {
            Toast.makeText(
                context,
                context.getString(R.string.toast_error),
                Toast.LENGTH_SHORT
            ).show()
        }
    } catch (e: SnackbarException) {
        withContext(Dispatchers.Main) {
            snackbarHostState.showSnackbar(
                context.getString(R.string.snackbar_error)
            )
        }
    } catch (e: ResetSettingsException) {
        withContext(Dispatchers.Main) {
            onResetToDefaults()
            Toast.makeText(
                context,
                context.getString(R.string.toast_reset),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
