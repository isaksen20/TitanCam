package net.sourceforge.opencamera;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.os.Build;
import android.util.Log;

import java.util.Arrays;

/** Reports the Camera2 interfaces that Android exposes to this app. */
public final class CameraDiagnostics {
    private CameraDiagnostics() {}

    public static void logDebug(Context context, String message) {
        if( (context.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0 )
            Log.d("TitanCam", message);
    }

    static void appendInventory(Context context, StringBuilder report) {
        CameraManager manager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
        if( manager == null ) {
            report.append("\nCamera service unavailable");
            return;
        }
        try {
            String[] ids = manager.getCameraIdList();
            if( ids.length == 0 )
                report.append("\nNo public camera IDs");
            for( String id : ids ) {
                report.append("\nID ").append(id);
                try {
                    CameraCharacteristics camera = manager.getCameraCharacteristics(id);
                    report.append(", facing ").append(facing(camera.get(CameraCharacteristics.LENS_FACING)));
                    report.append(", hardware level ").append(camera.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL));
                    if( Build.VERSION.SDK_INT >= Build.VERSION_CODES.P )
                        report.append(", physical IDs ").append(camera.getPhysicalCameraIds());
                    report.append(", focal lengths (mm) ").append(Arrays.toString(camera.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)));
                    report.append(", AF modes ").append(Arrays.toString(camera.get(CameraCharacteristics.CONTROL_AF_AVAILABLE_MODES)));
                    report.append(", AF regions ").append(camera.get(CameraCharacteristics.CONTROL_MAX_REGIONS_AF));
                    report.append(", minimum focus distance (inverse meters if calibrated) ")
                            .append(camera.get(CameraCharacteristics.LENS_INFO_MINIMUM_FOCUS_DISTANCE));
                    report.append(", focus calibration ").append(camera.get(CameraCharacteristics.LENS_INFO_FOCUS_DISTANCE_CALIBRATION));
                    report.append(", OIS modes ").append(Arrays.toString(camera.get(CameraCharacteristics.LENS_INFO_AVAILABLE_OPTICAL_STABILIZATION)));
                    report.append(", exposure range (ns) ").append(camera.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE));
                    report.append(", ISO range ").append(camera.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE));
                    report.append(", capabilities ").append(Arrays.toString(camera.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)));
                    if( Build.VERSION.SDK_INT >= Build.VERSION_CODES.R )
                        report.append(", zoom range ").append(camera.get(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE));
                    if( Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA )
                        report.append(", AE priorities ").append(Arrays.toString(camera.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_PRIORITY_MODES)));
                }
                catch( CameraAccessException | IllegalArgumentException | SecurityException e ) {
                    report.append(": ").append(e.getClass().getSimpleName());
                }
            }
        }
        catch( CameraAccessException | SecurityException e ) {
            report.append("\n").append(e.getClass().getSimpleName());
        }
    }

    private static String facing(Integer facing) {
        if( facing == null )
            return "unknown";
        switch( facing ) {
            case CameraCharacteristics.LENS_FACING_BACK: return "back";
            case CameraCharacteristics.LENS_FACING_FRONT: return "front";
            case CameraCharacteristics.LENS_FACING_EXTERNAL: return "external";
            default: return "unknown";
        }
    }
}
