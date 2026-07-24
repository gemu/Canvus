package com.resellhub.messaging;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Defers a JMS send until the enclosing DB transaction commits, so the listener - which may run
 * on another thread milliseconds later - never queries a row the transaction hasn't made visible
 * yet. Runs immediately if there's no active transaction (e.g. called from a test).
 */
final class TransactionSync {

	private TransactionSync() {
	}

	static void runAfterCommit(Runnable action) {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
				@Override
				public void afterCommit() {
					action.run();
				}
			});
		} else {
			action.run();
		}
	}
}
