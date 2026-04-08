package com.avalansheee.patient_reminder_logger.util;

import io.github.palexdev.materialfx.controls.MFXCheckbox;

public class CheckBoxUtil {



//          WORKAROUND CONTEXT:
//       The MaterialFX library does not currently support assigning a custom font icon
//       to the default "unselected" state of an MFXCheckbox. To achieve desired UX & UI
//       (showing distinct icons for both true and false), repurpose the checkbox states as follows:

    public static Boolean getCheckBoxStatus(MFXCheckbox checkbox) {
        if (checkbox.isSelected()) {
            return true;
        } else if (checkbox.isIndeterminate()) {
            return false;
        } else {
            return null;
        }

    }
}
