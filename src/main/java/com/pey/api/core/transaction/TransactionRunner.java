package com.pey.api.core.transaction;

import java.util.function.Supplier;

public interface TransactionRunner {
    <T> T run(Supplier<T> action);
}
