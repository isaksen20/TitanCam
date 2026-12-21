package net.sourceforge.opencamera.ui;

import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import net.sourceforge.opencamera.MainActivity;
import net.sourceforge.opencamera.R;
import net.sourceforge.opencamera.preview.Preview;

import java.text.NumberFormat;

final class ViewfinderControls {
    private static final float MAX_PRESET = 10.0f;

    private final MainActivity activity;
    private final View zoomPanel;
    private final TextView zoomReadout;
    private final Button one;
    private final Button two;
    private final Button ten;
    private final SeekBar zoomSlider;
    private final ImageButton framing;
    private final NumberFormat zoomFormat = NumberFormat.getNumberInstance();

    ViewfinderControls(MainActivity activity) {
        this.activity = activity;
        zoomPanel = activity.findViewById(R.id.titancam_zoom_panel);
        zoomReadout = activity.findViewById(R.id.titancam_zoom_readout);
        one = activity.findViewById(R.id.titancam_zoom_one);
        two = activity.findViewById(R.id.titancam_zoom_two);
        ten = activity.findViewById(R.id.titancam_zoom_ten);
        zoomSlider = activity.findViewById(R.id.titancam_zoom_slider);
        framing = activity.findViewById(R.id.titancam_framing);
        zoomFormat.setMaximumFractionDigits(1);
        one.setOnClickListener(view -> setZoom(1.0f));
        two.setOnClickListener(view -> setZoom(2.0f));
        ten.setOnClickListener(view -> setZoom(MAX_PRESET));
        zoomSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if( fromUser )
                    setZoom((200 + progress) / 100f);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        framing.setOnClickListener(view -> activity.toggleViewfinderFraming());
    }

    private void setZoom(float ratio) {
        Preview preview = activity.getPreview();
        if( preview == null || preview.getCameraController() == null || !preview.supportsZoom() )
            return;
        preview.zoomTo(preview.getZoomIndexForRatio(ratio), false, false);
    }

    void layout(boolean portrait, int bottomInset) {
        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) zoomPanel.getLayoutParams();
        params.addRule(RelativeLayout.CENTER_HORIZONTAL);
        params.addRule(RelativeLayout.ABOVE, portrait ? R.id.take_photo : 0);
        params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, portrait ? 0 : RelativeLayout.TRUE);
        params.bottomMargin = Math.round(6 * activity.getResources().getDisplayMetrics().density)
                + (portrait ? 0 : bottomInset);
        zoomPanel.setLayoutParams(params);
    }

    void setVisible(boolean showZoom, boolean showFraming) {
        Preview preview = activity.getPreview();
        boolean available = preview != null && preview.getCameraController() != null;
        zoomPanel.setVisibility(showZoom && available && preview.supportsZoom() ? View.VISIBLE : View.GONE);
        framing.setVisibility(showFraming ? View.VISIBLE : View.GONE);
        updateZoom();
        updateFraming();
    }

    void updateFraming() {
        Preview preview = activity.getPreview();
        if( preview == null )
            return;
        boolean fills = preview.fillsViewfinder();
        framing.setImageResource(fills ? R.drawable.titancam_fill : R.drawable.titancam_fit);
        framing.setContentDescription(activity.getString(fills
                ? R.string.titancam_show_whole_frame : R.string.titancam_show_fullscreen));
    }

    void updateZoom() {
        Preview preview = activity.getPreview();
        if( preview == null || preview.getCameraController() == null || !preview.supportsZoom() )
            return;
        float ratio = preview.getZoomRatio();
        float max = preview.getMaxZoomRatio();
        two.setEnabled(max >= 2.0f);
        ten.setEnabled(max >= MAX_PRESET);
        zoomSlider.setEnabled(max > 2.0f);
        zoomSlider.setMax(Math.max(0, Math.round(Math.min(max, MAX_PRESET) * 100f) - 200));
        zoomSlider.setProgress(Math.max(0, Math.round(ratio * 100f) - 200));
        one.setSelected(Math.abs(ratio - 1.0f) < 0.05f);
        two.setSelected(Math.abs(ratio - 2.0f) < 0.05f);
        ten.setSelected(Math.abs(ratio - MAX_PRESET) < 0.05f);

        // Camera2 logical devices can choose a physical lens in response to the zoom ratio.
        // A single exposed camera can only provide a crop, including on the Titan 2 Elite.
        boolean digital = !preview.hasPhysicalCameras();
        two.setContentDescription(activity.getString(digital
                ? R.string.titancam_zoom_digital_accessibility : R.string.titancam_zoom_value, "2"));
        ten.setContentDescription(activity.getString(digital
                ? R.string.titancam_zoom_digital_accessibility : R.string.titancam_zoom_value, "10"));
        zoomReadout.setText(activity.getString(digital && ratio > 1.05f
                ? R.string.titancam_zoom_digital : R.string.titancam_zoom_value, zoomFormat.format(ratio)));
        zoomReadout.setVisibility(Math.abs(ratio - 1f) > 0.05f ? View.VISIBLE : View.INVISIBLE);
    }
}
