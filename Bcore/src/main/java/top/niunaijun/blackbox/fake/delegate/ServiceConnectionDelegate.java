package top.niunaijun.blackbox.fake.delegate;

import android.app.IBinderSession;
import android.app.IServiceConnection;
import android.content.ComponentName;
import android.content.Intent;
import android.os.IBinder;
import android.os.RemoteException;

import java.util.HashMap;
import java.util.Map;

import black.android.app.BRIServiceConnectionO;
import top.niunaijun.blackbox.utils.compat.BuildCompat;


public class ServiceConnectionDelegate extends IServiceConnection.Stub {
    private static final Map<IBinder, ServiceConnectionDelegate> sServiceConnectDelegate = new HashMap<>();
    private final IServiceConnection mConn;
    private final ComponentName mComponentName;

    private ServiceConnectionDelegate(IServiceConnection mConn, ComponentName targetComponent) {
        this.mConn = mConn;
        this.mComponentName = targetComponent;
    }

    public static ServiceConnectionDelegate getDelegate(IBinder iBinder) {
        return sServiceConnectDelegate.get(iBinder);
    }

    public static IServiceConnection createProxy(IServiceConnection base, Intent intent) {
        final IBinder iBinder = base.asBinder();
        ServiceConnectionDelegate delegate = sServiceConnectDelegate.get(iBinder);
        if (delegate == null) {
            try {
                iBinder.linkToDeath(new IBinder.DeathRecipient() {
                    @Override
                    public void binderDied() {
                        sServiceConnectDelegate.remove(iBinder);
                        iBinder.unlinkToDeath(this, 0);
                    }
                }, 0);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
            delegate = new ServiceConnectionDelegate(base, intent.getComponent());
            sServiceConnectDelegate.put(iBinder, delegate);
        }
        return delegate;
    }

    @Override
    public void connected(ComponentName name, IBinder service) throws RemoteException {
        connected(name, service, false);
    }

    /**
     * Android 16+ framework callback (android.app.IBinderSession was added to
     * IServiceConnection.connected). Without this override the framework stub
     * aborts the whole virtual process with AbstractMethodError as soon as any
     * bindService() inside the sandbox resolves. The wrapped connection is the
     * framework's own ServiceConnectionHolder, so on Android 16+ it declares the
     * same 4-arg method; we forward via a cached reflective handle and fall back
     * to the legacy dead-flag path on older platforms.
     */
    public void connected(ComponentName name, IBinder service, IBinderSession callerSession, boolean doNotReEnqueue) throws RemoteException {
        ComponentName target = mComponentName != null ? mComponentName : name;
        try {
            java.lang.reflect.Method m = sConnected4;
            if (m == null) {
                for (java.lang.reflect.Method cand : mConn.getClass().getMethods()) {
                    Class<?>[] p = cand.getParameterTypes();
                    if ("connected".equals(cand.getName()) && p.length == 4
                            && p[0] == ComponentName.class && p[1] == IBinder.class
                            && p[2] == IBinderSession.class && p[3] == boolean.class) {
                        cand.setAccessible(true);
                        sConnected4 = cand;
                        m = cand;
                        break;
                    }
                }
            }
            if (m != null) {
                m.invoke(mConn, target, service, callerSession, doNotReEnqueue);
                return;
            }
        } catch (java.lang.reflect.InvocationTargetException ite) {
            Throwable c = ite.getCause();
            if (c instanceof RemoteException) throw (RemoteException) c;
            if (c instanceof RuntimeException) throw (RuntimeException) c;
        } catch (Throwable ignored) {
        }
        connected(name, service, service == null);
    }

    private static volatile java.lang.reflect.Method sConnected4;

    public void connected(ComponentName name, IBinder service, boolean dead) throws RemoteException {
        if (BuildCompat.isOreo()) {
            BRIServiceConnectionO.get(mConn).connected(mComponentName, service, dead);
        } else {
            mConn.connected(name, service);
        }
    }
}
