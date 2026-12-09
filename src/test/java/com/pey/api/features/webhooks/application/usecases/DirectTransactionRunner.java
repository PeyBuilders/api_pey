package com.pey.api.features.webhooks.application.usecases;

import com.pey.api.core.transaction.TransactionRunner;

import java.util.function.Supplier;

class DirectTransactionRunner implements TransactionRunner {

    @Override
    public <T> T run(Supplier<T> action) {
        return action.get();
    }
}
