package com.enginertugrul.implant_tracker.ui.util;

import io.github.palexdev.materialfx.controls.MFXCheckbox;


/**
 *<p>Utility operations for mapping {@link MFXCheckbox} selection states to a tri-state {@link Boolean} value.
 * Encodes the MaterialFX workaround that treats {@code indeterminate} as a visual and logical
 * substitute for the {@code false} state when custom icons are needed for both {@code true} and
 * {@code false}.
 *
 * @implNote The mapping is intentionally asymmetric to support the UI workaround described in
 * the class comment and is not a general-purpose checkbox conversion.
 *
 * @see MFXCheckbox
 * @see com.enginertugrul.implant_tracker.controller.interactive.InsertionController
 */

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
