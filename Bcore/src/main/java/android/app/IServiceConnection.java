package android.app;

import android.content.ComponentName;
import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

/**
 * Hand-written replacement for the old Bcore/src/main/aidl/android/app/IServiceConnection.aidl.
 *
 * AIDL does not allow method overloads, and Android 16+ changed the framework
 * interface to dispatch connected(ComponentName, IBinder, IBinderSession, boolean).
 * Declaring both signatures on this Java interface lets ServiceConnectionDelegate
 * provide a real override of the new method, so the framework's own stub resolves
 * the callback on our delegate instead of aborting the process with
 * AbstractMethodError (JNI FatalError during binder transaction).
 *
 * At runtime the boot-classpath framework version of this interface is used
 * (android.* classes cannot be shadowed by app code), which is exactly what we
 * want: method resolution matches the real IServiceConnection descriptors.
 */
public interface IServiceConnection extends IInterface {

    /** Legacy (pre-Android 16) signature, kept for older devices and proxies. */
    void connected(ComponentName name, IBinder service) throws RemoteException;

    /** Android 16+ framework signature (adds IBinderSession + doNotReEnqueue). */
    void connected(ComponentName name, IBinder service, IBinderSession callerSession, boolean doNotReEnqueue) throws RemoteException;

    abstract class Stub extends Binder implements IServiceConnection {

        public Stub() {
            this.attachInterface(this, DESCRIPTOR);
        }

        public static IServiceConnection asInterface(IBinder obj) {
            if (obj == null) {
                return null;
            }
            IInterface iin = obj.queryLocalInterface(DESCRIPTOR);
            if (iin instanceof IServiceConnection) {
                return (IServiceConnection) iin;
            }
            return null;
        }

        @Override
        public IBinder asBinder() {
            return this;
        }
    }

    String DESCRIPTOR = "android.app.IServiceConnection";
}
