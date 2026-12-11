package net.kdt.pojavlaunch.prefs.screens;

import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.preference.ListPreference;
import androidx.preference.SwitchPreference;
import androidx.preference.SwitchPreferenceCompat;

import net.kdt.pojavlaunch.R;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.prefs.CustomSeekBarPreference;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.prefs.A50StarterPreset;
import static net.kdt.pojavlaunch.Architecture.is32BitsDevice;

/**
 * Fragment for any settings video related
 */
public class LauncherPreferenceVideoFragment extends LauncherPreferenceFragment {
    @Override
    public void onCreatePreferences(Bundle b, String str) {
        addPreferencesFromResource(R.xml.pref_video);
        int resolution = (int) (LauncherPreferences.PREF_SCALE_FACTOR * 100);

        //Disable notch checking behavior on android 8.1 and below.
        requirePreference("ignoreNotch").setVisible(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && LauncherPreferences.PREF_NOTCH_SIZE > 0);

        CustomSeekBarPreference resolutionSeekbar = requirePreference("resolutionRatio",
                CustomSeekBarPreference.class);
        resolutionSeekbar.setSuffix(" %");

        // #724 bug fix
        if (resolution < 25) {
            resolutionSeekbar.setValue(100);
        } else {
            resolutionSeekbar.setValue(resolution);
        }

        // Sustained performance is only available since Nougat
        SwitchPreference sustainedPerfSwitch = requirePreference("sustainedPerformance",
                SwitchPreference.class);
        sustainedPerfSwitch.setVisible(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N);
        sustainedPerfSwitch.setChecked(LauncherPreferences.PREF_SUSTAINED_PERFORMANCE);

        requirePreference("alternate_surface", SwitchPreferenceCompat.class).setChecked(LauncherPreferences.PREF_USE_ALTERNATE_SURFACE);
        requirePreference("force_vsync", SwitchPreferenceCompat.class).setChecked(LauncherPreferences.PREF_FORCE_VSYNC);

        requirePreference("a50_apply_starter_preset").setOnPreferenceClickListener(preference -> {
            int heap = A50StarterPreset.heapMiB(is32BitsDevice(), Tools.getTotalDeviceMemory(requireContext()));
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.a50_preset_title)
                    .setMessage(getString(R.string.a50_preset_confirm, heap))
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.a50_apply, (dialog, which) -> {
                        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
                        SharedPreferences.Editor editor = prefs.edit();
                        // Snapshot only once; repeated Apply must not destroy the original values.
                        if (!prefs.getBoolean("a50_preset_has_backup", false)) {
                            editor.putBoolean("a50_preset_had_allocation", prefs.contains("allocation"));
                            editor.putBoolean("a50_preset_had_resolution", prefs.contains("resolutionRatio"));
                            editor.putInt("a50_preset_old_allocation", LauncherPreferences.PREF_RAM_ALLOCATION);
                            editor.putInt("a50_preset_old_resolution", (int) (LauncherPreferences.PREF_SCALE_FACTOR * 100));
                            editor.putBoolean("a50_preset_has_backup", true);
                        }
                        editor.putInt("allocation", heap)
                                .putInt("resolutionRatio", A50StarterPreset.RESOLUTION_PERCENT).apply();
                        refreshPresetValues(resolutionSeekbar);
                    }).show();
            return true;
        });
        requirePreference("a50_restore_starter_preset").setOnPreferenceClickListener(preference -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.a50_preset_restore)
                    .setMessage(R.string.a50_preset_restore_confirm)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(R.string.a50_restore, (dialog, which) -> {
                        SharedPreferences prefs = LauncherPreferences.DEFAULT_PREF;
                        if (!prefs.getBoolean("a50_preset_has_backup", false)) return;
                        SharedPreferences.Editor editor = prefs.edit();
                        if (prefs.getBoolean("a50_preset_had_allocation", false))
                            editor.putInt("allocation", prefs.getInt("a50_preset_old_allocation", 936));
                        else editor.remove("allocation");
                        if (prefs.getBoolean("a50_preset_had_resolution", false))
                            editor.putInt("resolutionRatio", prefs.getInt("a50_preset_old_resolution", 100));
                        else editor.remove("resolutionRatio");
                        editor.remove("a50_preset_has_backup").remove("a50_preset_had_allocation")
                                .remove("a50_preset_had_resolution").remove("a50_preset_old_allocation")
                                .remove("a50_preset_old_resolution").apply();
                        refreshPresetValues(resolutionSeekbar);
                    }).show();
            return true;
        });
        computeVisibility();
    }

    private void refreshPresetValues(CustomSeekBarPreference resolutionSeekbar) {
        LauncherPreferences.loadPreferences(requireContext());
        resolutionSeekbar.setValue((int) (LauncherPreferences.PREF_SCALE_FACTOR * 100));
        computeVisibility();
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences p, String s) {
        super.onSharedPreferenceChanged(p, s);
        computeVisibility();
    }

    private void computeVisibility(){
        requirePreference("a50_restore_starter_preset").setVisible(
                LauncherPreferences.DEFAULT_PREF.getBoolean("a50_preset_has_backup", false));
        requirePreference("force_vsync", SwitchPreferenceCompat.class)
                .setVisible(LauncherPreferences.PREF_USE_ALTERNATE_SURFACE);
    }
}
