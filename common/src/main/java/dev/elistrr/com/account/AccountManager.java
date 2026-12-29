package dev.elistrr.com.account;

import dev.elistrr.com.ComDebug;
import dev.elistrr.com.module.runtime.Mc;
import dev.elistrr.com.module.runtime.NickHiderState;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public final class AccountManager {
    public enum Login {
        CLOSED,
        LOADING,
        CODE,
        FAILED
    }

    private interface Job {
        void run() throws Exception;
    }

    private static final Mc.F SESSION = Mc.f("ave.ae", "bao.S");
    private static final Mc.F PROFILE_PROPERTIES = Mc.f("ave.P", "bao.J");
    private static final Mc.M CLEAR = Mc.m("com.google.common.collect.ForwardingMultimap.clear", "com.google.common.collect.ForwardingMultimap.clear");
    private static final ExecutorService STORE = worker("Com Accounts");
    private static final ExecutorService SIGN_IN = worker("Com Sign-in");
    private static final ExecutorService HEADS = worker("Com Heads");
    private static final Set<String> HEADS_TRIED = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    private static volatile List<Account> accounts = Collections.emptyList();
    private static volatile Account pending = null;
    private static volatile String switching = "";
    private static volatile String failedAccount = "";
    private static volatile String message = "";
    private static volatile Login login = Login.CLOSED;
    private static volatile MicrosoftLogin.Code code = null;
    private static volatile long codeEnds = 0L;
    private static volatile int loginId = 0;

    private AccountManager() {
    }

    public static List<Account> getAccounts() {
        return accounts;
    }

    public static boolean isActive(Account account) {
        return account.uuid.replace("-", "").equals(System.getProperty("com.account.uuid", "").replace("-", ""));
    }

    public static boolean isSwitching() {
        return !switching.isEmpty();
    }

    public static boolean isSwitching(Account account) {
        return switching.equals(account.uuid);
    }

    public static String getError(Account account) {
        return failedAccount.equals(account.uuid) ? message : "";
    }

    public static boolean needsLogin(Account account) {
        return getError(account).equals(MicrosoftLogin.SIGN_IN_AGAIN);
    }

    public static Login getLogin() {
        return login;
    }

    public static String getMessage() {
        return message;
    }

    public static String getUserCode() {
        MicrosoftLogin.Code c = code;
        return c == null ? "" : c.user;
    }

    public static String getLoginPage() {
        MicrosoftLogin.Code c = code;
        return c == null ? "" : c.page + "?otc=" + c.user;
    }

    public static int getSecondsLeft() {
        return (int) Math.max(0L, (codeEnds - System.currentTimeMillis()) / 1000L);
    }

    public static String headPath(Account account) {
        return AccountStore.headFile(account.uuid).getPath();
    }

    public static void reload() {
        failedAccount = "";
        run(STORE, "loading accounts", new Job() {
            @Override
            public void run() throws Exception {
                show(AccountStore.load());
            }
        });
    }

    public static void use(final Account account) {
        if (isSwitching() || isActive(account)) {
            return;
        }
        failedAccount = "";
        switching = account.uuid;
        run(STORE, "switching", new Job() {
            @Override
            public void run() {
                try {
                    AccountStore store = AccountStore.load();
                    int index = store.indexOf(account.uuid);
                    if (index < 0) {
                        show(store);
                        return;
                    }
                    finish(new MicrosoftLogin().refresh(store.accounts.get(index)));
                } catch (MicrosoftLogin.Failure ex) {
                    fail(account, ex.getMessage());
                } catch (IOException ex) {
                    fail(account, "No connection.");
                } catch (RuntimeException ex) {
                    fail(account, "Switching failed.");
                } finally {
                    switching = "";
                }
            }
        });
    }

    public static void remove(final Account account) {
        if (isSwitching() || isActive(account)) {
            return;
        }
        run(STORE, "removing", new Job() {
            @Override
            public void run() throws Exception {
                AccountStore store = AccountStore.load();
                store.remove(account.uuid);
                store.save();
                show(store);
            }
        });
    }

    public static void startLogin() {
        final int id = ++loginId;
        code = null;
        login = Login.LOADING;
        run(SIGN_IN, "sign-in", new Job() {
            @Override
            public void run() throws Exception {
                try {
                    signIn(id);
                } catch (MicrosoftLogin.Failure ex) {
                    failLogin(id, ex.getMessage());
                } catch (IOException ex) {
                    failLogin(id, "No connection.");
                } catch (RuntimeException ex) {
                    failLogin(id, "Sign-in failed.");
                }
            }
        });
    }

    public static void cancelLogin() {
        loginId++;
        login = Login.CLOSED;
        code = null;
    }

    public static boolean applyPending() {
        Account next = pending;
        if (next == null) {
            return false;
        }
        pending = null;
        Object mc = Mc.instance();
        Object session = Mc.create("avm", "bbs", new Object[]{String.class, String.class, String.class, String.class}, next.username, next.uuid, next.accessToken, "msa");
        if (mc == null || session == null) {
            return false;
        }
        SESSION.set(mc, session);
        if (Mc.V18) {
            CLEAR.call(PROFILE_PROPERTIES.get(mc));
        }
        NickHiderState.setLocalPlayerName(next.username);
        System.setProperty("com.account.name", next.username);
        System.setProperty("com.account.uuid", next.uuid);
        System.setProperty("com.avatar.path", headPath(next));
        ComDebug.log("account switched");
        return true;
    }

    private static void signIn(int id) throws Exception {
        MicrosoftLogin microsoft = new MicrosoftLogin();
        MicrosoftLogin.Code c = microsoft.requestCode();
        if (id != loginId) {
            return;
        }
        codeEnds = System.currentTimeMillis() + c.seconds * 1000L;
        code = c;
        login = Login.CODE;
        while (System.currentTimeMillis() < codeEnds) {
            for (int i = 0; i < c.interval * 10; i++) {
                Thread.sleep(100L);
                if (id != loginId) {
                    return;
                }
            }
            Account account;
            try {
                account = microsoft.poll(c);
            } catch (IOException ex) {
                continue;
            }
            if (id != loginId) {
                return;
            }
            if (account != null) {
                finishOnStore(id, account);
                return;
            }
        }
        failLogin(id, "The code expired.");
    }

    private static void finishOnStore(final int id, final Account account) {
        run(STORE, "saving", new Job() {
            @Override
            public void run() {
                try {
                    finish(account);
                    if (id == loginId) {
                        login = Login.CLOSED;
                    }
                } catch (IOException ex) {
                    failLogin(id, "The account could not be saved.");
                }
            }
        });
    }

    private static void finish(Account account) throws IOException {
        AccountStore store = AccountStore.load();
        store.select(account);
        store.save();
        show(store);
        pending = account;
    }

    private static void fail(Account account, String text) {
        message = text;
        failedAccount = account.uuid;
    }

    private static void failLogin(int id, String text) {
        if (id == loginId) {
            message = text;
            login = Login.FAILED;
        }
    }

    private static void show(AccountStore store) {
        accounts = Collections.unmodifiableList(new ArrayList<Account>(store.accounts));
        for (final Account account : store.accounts) {
            if (AccountStore.headFile(account.uuid).isFile() || !HEADS_TRIED.add(account.uuid)) {
                continue;
            }
            run(HEADS, "head", new Job() {
                @Override
                public void run() throws Exception {
                    MicrosoftLogin.downloadHead(account.uuid);
                }
            });
        }
    }

    private static void run(ExecutorService worker, final String what, final Job job) {
        worker.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    job.run();
                } catch (Throwable ex) {
                    ComDebug.log("accounts: " + what + " failed: " + ex.getClass().getSimpleName());
                }
            }
        });
    }

    private static ExecutorService worker(final String name) {
        return Executors.newSingleThreadExecutor(new ThreadFactory() {
            @Override
            public Thread newThread(Runnable job) {
                Thread thread = new Thread(job, name);
                thread.setDaemon(true);
                return thread;
            }
        });
    }
}