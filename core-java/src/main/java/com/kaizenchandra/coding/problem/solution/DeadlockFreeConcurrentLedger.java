package com.kaizenchandra.coding.problem.solution;

import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;

public class DeadlockFreeConcurrentLedger {
    private static final class Account {

        private final ReentrantLock lock =
                new ReentrantLock();

        private long balance;

        private Account(long balance) {
            this.balance = balance;
        }
    }

    private final Account[] accounts;

    public DeadlockFreeConcurrentLedger(long... initialBalances) {
        Objects.requireNonNull(initialBalances);

        if (initialBalances.length == 0) {
            throw new IllegalArgumentException(
                    "At least one account is required");
        }

        accounts = new Account[initialBalances.length];

        for (int i = 0; i < initialBalances.length; i++) {

            if (initialBalances[i] < 0) {
                throw new IllegalArgumentException(
                        "Negative initial balance");
            }

            accounts[i] = new Account(initialBalances[i]);
        }
    }

    public boolean transfer(
            int fromId,
            int toId,
            long amount) throws InterruptedException {

        validateAccount(fromId);
        validateAccount(toId);

        if (fromId == toId) {
            throw new IllegalArgumentException(
                    "Source and destination must differ");
        }

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be positive");
        }

        Account from = accounts[fromId];
        Account to = accounts[toId];

        Account first =
                accounts[Math.min(fromId, toId)];

        Account second =
                accounts[Math.max(fromId, toId)];

        first.lock.lockInterruptibly();

        try {
            second.lock.lockInterruptibly();

            try {
                if (from.balance < amount) {
                    return false;
                }
                // Validate both results before modifying state.
                long newCredit = Math.addExact(
                        to.balance, amount);

                long newDebit = Math.subtractExact(
                        from.balance, amount);

                from.balance = newDebit;
                to.balance = newCredit;

                return true;

            } finally {
                second.lock.unlock();
            }

        } finally {
            first.lock.unlock();
        }
    }

    public long balance(int accountId)
            throws InterruptedException {

        validateAccount(accountId);

        Account account = accounts[accountId];

        account.lock.lockInterruptibly();

        try {
            return account.balance;
        } finally {
            account.lock.unlock();
        }
    }

    public long[] snapshot() throws InterruptedException {

        int acquired = 0;

        try {
            // Same global lock order as transfer().
            for (Account account : accounts) {
                account.lock.lockInterruptibly();
                acquired++;
            }

            long[] result = new long[accounts.length];

            for (int i = 0; i < accounts.length; i++) {
                result[i] = accounts[i].balance;
            }

            return result;

        } finally {
            for (int i = acquired - 1; i >= 0; i--) {
                accounts[i].lock.unlock();
            }
        }
    }


    private void validateAccount(int accountId) {
        if (accountId < 0 || accountId >= accounts.length) {
            throw new IllegalArgumentException(
                    "Invalid account: " + accountId);
        }
    }
}
