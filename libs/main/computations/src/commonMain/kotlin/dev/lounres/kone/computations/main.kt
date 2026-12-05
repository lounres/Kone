/*
 * Copyright © 2026 Gleb Minaev
 * All rights reserved. Licensed under the Apache License, Version 2.0. See the license in file LICENSE
 */

package dev.lounres.kone.computations

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.intrinsics.*
import kotlin.coroutines.resume


public fun interface DisposableHandle {
    public fun dispose()
}

public interface Computation<out State> /*: CoroutineContext.Element*/ {
//    @Suppliable
//    public class Key<@Supply State : ComputationState> : CoroutineContext.Key<Computation<State>>, SuppliedTypeRegistryKey<Computation<State>>()
    
    public val state: State
}

public interface ObservableComputation<out State, out Action> : Computation<State> {
    public fun subscribe(handler: (previousState: State, action: Action, nextState: State) -> Unit): DisposableHandle
}

public interface ControllableComputation<out State, in Action> : Computation<State> {
    public fun applyAction(action: Action)
    public fun compareAndApplyAction(expectedState: @UnsafeVariance State, action: Action): Boolean
}

public inline fun <State, Action> ControllableComputation<State, Action>.applyActionBy(block: (State) -> Action) {
    while (true) {
        val state = state
        val action = block(state)
        if (compareAndApplyAction(state, action)) break
    }
}

public interface ChildComputation<out State, Action> : ControllableComputation<State, Action>, ObservableComputation<State, Action>

public interface ParentComputation<State, Action> : Computation<State> {
    public fun attachChild(child: ChildComputation<State, Action>): DisposableHandle
}

public interface ComputationScope<State, Action> {
    public val coroutineContext: CoroutineContext?
    public val parentComputation: ParentComputation<State, Action>
}

public interface FinalizingComputationState {
    public val isFinal: Boolean
}

public suspend fun ObservableComputation<FinalizingComputationState, *>.join() {
    suspendCoroutineUninterceptedOrReturn { continuation ->
        val continuation = continuation.intercepted()
        val _ = subscribe { _, _, nextState -> if (nextState.isFinal) continuation.resume(Unit) }
        COROUTINE_SUSPENDED
    }
}

public interface CompletableComputation :
    ChildComputation<CompletableComputation.State, CompletableComputation.Action>,
    ParentComputation<CompletableComputation.State, CompletableComputation.Action> {
    public enum class State : FinalizingComputationState {
        New {
            override val isFinal: Boolean get() = false
        },
        Finishing {
            override val isFinal: Boolean get() = false
        },
        Finished {
            override val isFinal: Boolean get() = true
        },
        ;
    }
    public enum class Action { Finish, }
}

internal class CompletableComputationImpl : CompletableComputation {
    override fun applyAction(action: CompletableComputation.Action) {
        TODO("Not yet implemented")
    }
    
    override fun compareAndApplyAction(
        expectedState: CompletableComputation.State,
        action: CompletableComputation.Action,
    ): Boolean {
        TODO("Not yet implemented")
    }
    
    override val state: CompletableComputation.State
        get() = TODO("Not yet implemented")
    
    override fun subscribe(handler: (previousState: CompletableComputation.State, action: CompletableComputation.Action, nextState: CompletableComputation.State) -> Unit): DisposableHandle {
        TODO("Not yet implemented")
    }
    
    override fun attachChild(child: ChildComputation<CompletableComputation.State, CompletableComputation.Action>): DisposableHandle {
        TODO("Not yet implemented")
    }
    
}

public fun ComputationScope<CompletableComputation.State, CompletableComputation.Action>.launchCompletableComputation(
    block: suspend ComputationScope<CompletableComputation.State, CompletableComputation.Action>.() -> Unit,
): ObservableComputation<CompletableComputation.State, CompletableComputation.Action> {
    CompletableComputationImpl()
    TODO()
}

public interface CompletableCancellableComputation :
    ChildComputation<CompletableComputation.State, CompletableComputation.Action>,
    ParentComputation<CompletableComputation.State, CompletableComputation.Action> {
    public enum class State { New, Finishing, Finished, Cancelling, Cancelled, }
    public enum class Action { Finish, Cancel, }
}