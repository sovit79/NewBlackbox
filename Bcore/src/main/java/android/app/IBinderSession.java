package android.app;

/**
 * Placeholder for the framework's hidden android.app.IBinderSession interface,
 * introduced in Android 16. Compiling against this lets the app class
 * ServiceConnectionDelegate declare the exact new abstract method
 * android.app.IServiceConnection.connected(ComponentName, IBinder,
 * IBinderSession, boolean) — which the real (boot-classpath) framework
 * interface defines — so the framework stub can dispatch to it instead of
 * throwing AbstractMethodError.
 *
 * The app's copy is shadowed by the framework class at runtime, so this
 * declaration only needs the right type name, not a real implementation.
 */
public interface IBinderSession {
}
