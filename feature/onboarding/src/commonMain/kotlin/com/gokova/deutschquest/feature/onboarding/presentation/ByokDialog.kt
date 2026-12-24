package com.gokova.deutschquest.feature.onboarding.presentation

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.gokova.deutschquest.feature.onboarding.generated.resources.Res
import com.gokova.deutschquest.feature.onboarding.generated.resources.byok_add_key
import com.gokova.deutschquest.feature.onboarding.generated.resources.byok_description
import com.gokova.deutschquest.feature.onboarding.generated.resources.byok_got_it
import com.gokova.deutschquest.feature.onboarding.generated.resources.byok_not_now
import com.gokova.deutschquest.feature.onboarding.generated.resources.byok_title
import org.jetbrains.compose.resources.stringResource

internal const val BYOK_ADD_KEY_TAG = "byok_add_key"
internal const val BYOK_NOT_NOW_TAG = "byok_not_now"
internal const val BYOK_GOT_IT_TAG = "byok_got_it"

/**
 * Explains bring-your-own-key. Reached from Skip on the onboarding key step, the (?) on any
 * key field, or tapping an exercise tile with no key stored (E01-REQ-21/22/23).
 *
 * [onDismissRequest] fires for an outside tap or back press and must only ever close the
 * dialog, with no other side effect, no matter which entry point opened it. [onAddKey] and
 * [onNotNow] are the two action buttons; when both are null (the (?) help case, where the user
 * is already on the key field and neither action applies), the dialog is information-only and
 * shows a single neutral button instead, which also just calls [onDismissRequest]. "Add key"
 * closes the dialog and leaves the caller to show the key field (modal depth stays one level).
 */
@Composable
fun ByokDialog(
    onDismissRequest: () -> Unit,
    onAddKey: (() -> Unit)? = null,
    onNotNow: (() -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(Res.string.byok_title)) },
        text = { Text(stringResource(Res.string.byok_description)) },
        confirmButton = {
            if (onAddKey != null) {
                TextButton(onClick = onAddKey, modifier = Modifier.testTag(BYOK_ADD_KEY_TAG)) {
                    Text(stringResource(Res.string.byok_add_key))
                }
            } else {
                TextButton(
                    onClick = onDismissRequest,
                    modifier = Modifier.testTag(BYOK_GOT_IT_TAG),
                ) {
                    Text(stringResource(Res.string.byok_got_it))
                }
            }
        },
        dismissButton =
            onNotNow?.let { notNow ->
                {
                    TextButton(onClick = notNow, modifier = Modifier.testTag(BYOK_NOT_NOW_TAG)) {
                        Text(stringResource(Res.string.byok_not_now))
                    }
                }
            },
    )
}
